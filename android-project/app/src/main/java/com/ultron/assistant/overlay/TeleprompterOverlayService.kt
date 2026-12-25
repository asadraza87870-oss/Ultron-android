package com.ultron.assistant.overlay

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

// Pure black/white floating scrolling Reel teleprompter & live dual-language subtitle strip.
class TeleprompterOverlayService : Service() {
    companion object {
        const val EXTRA_SCRIPT = "script_text"
        const val EXTRA_SPEED = "scroll_speed"
        const val EXTRA_SUBTITLE_MODE = "subtitle_mode"
    }

    private var windowManager: WindowManager? = null
    private var container: LinearLayout? = null
    private var scrollView: ScrollView? = null
    private var textView: TextView? = null
    private val handler = Handler(Looper.getMainLooper())
    private var scrollSpeedPx = 2
    private var scrolling = false

    private val scrollRunnable = object : Runnable {
        override fun run() {
            if (!scrolling) return
            scrollView?.smoothScrollBy(0, scrollSpeedPx)
            handler.postDelayed(this, 40L)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        val script = intent?.getStringExtra(EXTRA_SCRIPT).orEmpty()
        val speed = intent?.getFloatExtra(EXTRA_SPEED, 1.0f) ?: 1.0f
        val subtitleOnly = intent?.getBooleanExtra(EXTRA_SUBTITLE_MODE, false) ?: false
        scrollSpeedPx = (speed * 2.2f).toInt().coerceIn(1, 8)

        if (container == null) {
            createOverlay(subtitleOnly)
        }
        textView?.text = script.ifBlank { "ready boss. dictate your reel script." }
        scrolling = !subtitleOnly
        handler.removeCallbacks(scrollRunnable)
        if (scrolling) handler.post(scrollRunnable)
        return START_NOT_STICKY
    }

    private fun createOverlay(subtitleOnly: Boolean) {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            if (subtitleOnly) 120 else 360,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            PixelFormat.OPAQUE
        ).apply {
            gravity = if (subtitleOnly) Gravity.BOTTOM else Gravity.TOP
            y = 96
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(32, 24, 32, 24)
        }

        val header = TextView(this).apply {
            text = if (subtitleOnly) "ultron subtitle" else "ultron teleprompter  ·  tap to close"
            setTextColor(Color.parseColor("#808080"))
            textSize = 10f
            typeface = Typeface.MONOSPACE
            letterSpacing = 0.2f
            setOnClickListener { stopSelf() }
        }

        val tv = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = if (subtitleOnly) 14f else 18f
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            setLineSpacing(6f, 1.25f)
        }

        val sv = ScrollView(this).apply { addView(tv) }
        root.addView(header)
        root.addView(sv)

        windowManager?.addView(root, params)
        container = root
        scrollView = sv
        textView = tv
    }

    override fun onDestroy() {
        scrolling = false
        handler.removeCallbacksAndMessages(null)
        container?.let { runCatching { windowManager?.removeView(it) } }
        container = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
