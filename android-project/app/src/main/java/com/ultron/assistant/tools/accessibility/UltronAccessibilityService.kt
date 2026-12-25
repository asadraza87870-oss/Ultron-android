package com.ultron.assistant.tools.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.ultron.assistant.tools.SafetyGuard

data class ScreenNodeSnapshot(
    val packageName: String,
    val nodes: List<UiNodeInfo>
)

data class UiNodeInfo(
    val index: Int,
    val text: String,
    val contentDesc: String,
    val className: String,
    val viewId: String,
    val clickable: Boolean,
    val editable: Boolean,
    val isPassword: Boolean,
    val bounds: Rect
)

class UltronAccessibilityService : AccessibilityService() {
    companion object {
        @Volatile
        var instance: UltronAccessibilityService? = null
            private set

        @Volatile
        var lastForegroundPackage: String = ""
            private set

        var onAppChangedListener: ((String) -> Unit)? = null
        var onMacroEventListener: ((String, Int, Int, String?) -> Unit)? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString().orEmpty()
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && pkg.isNotBlank()) {
            if (pkg != lastForegroundPackage) {
                lastForegroundPackage = pkg
                onAppChangedListener?.invoke(pkg)
            }
        }
        if (event?.eventType == AccessibilityEvent.TYPE_VIEW_CLICKED) {
            val rect = Rect()
            event.source?.getBoundsInScreen(rect)
            onMacroEventListener?.invoke("tap", rect.centerX(), rect.centerY(), event.text.joinToString(" "))
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    fun readScreenSnapshot(): ScreenNodeSnapshot {
        val root = rootInActiveWindow ?: return ScreenNodeSnapshot(lastForegroundPackage, emptyList())
        val pkg = root.packageName?.toString().orEmpty().ifBlank { lastForegroundPackage }
        if (SafetyGuard.isBlockedApp(pkg)) {
            return ScreenNodeSnapshot(pkg, emptyList())
        }
        val list = mutableListOf<UiNodeInfo>()
        collectNodes(root, list, maxNodes = 160)
        return ScreenNodeSnapshot(pkg, list)
    }

    fun dispatchTap(x: Float, y: Float): Boolean {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 60))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    fun dispatchSwipe(startX: Float, startY: Float, endX: Float, endY: Float, durationMs: Long = 320L): Boolean {
        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    fun tapByText(label: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val pkg = root.packageName?.toString().orEmpty()
        if (SafetyGuard.isBlockedApp(pkg)) return false
        val target = findNodeByText(root, label.lowercase()) ?: return false
        if (target.isClickable) {
            return target.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }
        val rect = Rect()
        target.getBoundsInScreen(rect)
        return dispatchTap(rect.exactCenterX(), rect.exactCenterY())
    }

    fun typeText(text: String, targetFieldLabel: String? = null, submit: Boolean = false): String {
        val root = rootInActiveWindow ?: return "no_active_window"
        val pkg = root.packageName?.toString().orEmpty()
        if (SafetyGuard.isBlockedApp(pkg)) return "blocked_app"
        if (SafetyGuard.containsSensitiveText(text)) return "blocked_text"

        val inputNode = if (!targetFieldLabel.isNullOrBlank()) {
            findEditableByHint(root, targetFieldLabel.lowercase())
        } else {
            root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: findFirstEditable(root)
        } ?: return "no_input_field"

        if (inputNode.isPassword) return "blocked_text"

        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        val ok = inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        if (!ok) return "set_text_failed"
        if (submit) {
            inputNode.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.id)
        }
        return "ok"
    }

    fun scrollDirection(direction: String, amount: Int = 1): Boolean {
        val dm = resources.displayMetrics
        val cx = dm.widthPixels / 2f
        val cy = dm.heightPixels / 2f
        val dist = (dm.heightPixels * 0.28f) * amount.coerceIn(1, 3)
        return when (direction.lowercase()) {
            "down" -> dispatchSwipe(cx, cy + dist / 2, cx, cy - dist / 2)
            "up" -> dispatchSwipe(cx, cy - dist / 2, cx, cy + dist / 2)
            "left" -> dispatchSwipe(dm.widthPixels * 0.8f, cy, dm.widthPixels * 0.2f, cy)
            "right" -> dispatchSwipe(dm.widthPixels * 0.2f, cy, dm.widthPixels * 0.8f, cy)
            else -> false
        }
    }

    fun performNavKey(key: String): Boolean {
        val action = when (key.uppercase()) {
            "BACK" -> GLOBAL_ACTION_BACK
            "HOME" -> GLOBAL_ACTION_HOME
            "RECENTS" -> GLOBAL_ACTION_RECENTS
            "NOTIFICATIONS" -> GLOBAL_ACTION_NOTIFICATIONS
            "QUICK_SETTINGS" -> GLOBAL_ACTION_QUICK_SETTINGS
            "SPLIT_SCREEN" -> GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN
            "LOCK_SCREEN" -> GLOBAL_ACTION_LOCK_SCREEN
            else -> return false
        }
        return performGlobalAction(action)
    }

    private fun collectNodes(node: AccessibilityNodeInfo?, out: MutableList<UiNodeInfo>, maxNodes: Int) {
        if (node == null || out.size >= maxNodes) return
        val rect = Rect()
        node.getBoundsInScreen(rect)
        val text = node.text?.toString().orEmpty()
        val desc = node.contentDescription?.toString().orEmpty()
        if (text.isNotBlank() || desc.isNotBlank() || node.isClickable || node.isEditable) {
            out.add(
                UiNodeInfo(
                    index = out.size,
                    text = text,
                    contentDesc = desc,
                    className = node.className?.toString().orEmpty(),
                    viewId = node.viewIdResourceName.orEmpty(),
                    clickable = node.isClickable,
                    editable = node.isEditable,
                    isPassword = node.isPassword,
                    bounds = rect
                )
            )
        }
        for (i in 0 until node.childCount) {
            collectNodes(node.getChild(i), out, maxNodes)
        }
    }

    private fun findNodeByText(node: AccessibilityNodeInfo?, query: String): AccessibilityNodeInfo? {
        if (node == null) return null
        val t = node.text?.toString()?.lowercase().orEmpty()
        val d = node.contentDescription?.toString()?.lowercase().orEmpty()
        if (t.contains(query) || d.contains(query)) return node
        for (i in 0 until node.childCount) {
            findNodeByText(node.getChild(i), query)?.let { return it }
        }
        return null
    }

    private fun findEditableByHint(node: AccessibilityNodeInfo?, hint: String): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.isEditable) {
            val combined = "${node.hintText.orEmpty()} ${node.contentDescription.orEmpty()} ${node.text.orEmpty()}".lowercase()
            if (combined.contains(hint)) return node
        }
        for (i in 0 until node.childCount) {
            findEditableByHint(node.getChild(i), hint)?.let { return it }
        }
        return null
    }

    private fun findFirstEditable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.isEditable) return node
        for (i in 0 until node.childCount) {
            findFirstEditable(node.getChild(i))?.let { return it }
        }
        return null
    }
}
