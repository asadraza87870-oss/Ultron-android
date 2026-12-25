package com.ultron.assistant.vision

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.os.HandlerThread
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.ByteArrayOutputStream

// Dual-layer Screen Vision engine capturing 768px max-edge 65% JPEG frames for Gemini Live.
class ScreenVisionEngine(
    private val context: Context,
    private val onFrameReady: (String) -> Unit
) {
    private val projectionManager =
        context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var bgThread: HandlerThread? = null
    private var bgHandler: Handler? = null

    private val _isActive = MutableStateFlow(false)
    val isActive: StateFlow<Boolean> = _isActive

    @Volatile
    private var lastFrameSentMs = 0L

    @Volatile
    var latestBitmap: Bitmap? = null
        private set

    fun createPermissionIntent(): Intent = projectionManager.createScreenCaptureIntent()

    @SuppressLint("WrongConstant")
    fun startProjection(resultCode: Int, data: Intent, widthPx: Int, heightPx: Int, densityDpi: Int) {
        stop()
        val projection = projectionManager.getMediaProjection(resultCode, data) ?: return
        mediaProjection = projection
        projection.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() = stop()
        }, null)

        val thread = HandlerThread("UltronScreenVision").also { it.start() }
        val handler = Handler(thread.looper)
        bgThread = thread
        bgHandler = handler

        val scaled = computeScaledDimensions(widthPx, heightPx, maxEdge = 768)
        val reader = ImageReader.newInstance(scaled.first, scaled.second, PixelFormat.RGBA_8888, 2)
        imageReader = reader

        reader.setOnImageAvailableListener({ ir ->
            val now = System.currentTimeMillis()
            val image = ir.acquireLatestImage() ?: return@setOnImageAvailableListener
            try {
                if (now - lastFrameSentMs < 1200L) return@setOnImageAvailableListener
                val plane = image.planes[0]
                val pixelStride = plane.pixelStride
                val rowStride = plane.rowStride
                val rowPadding = rowStride - pixelStride * image.width
                val bitmap = Bitmap.createBitmap(
                    image.width + rowPadding / pixelStride,
                    image.height,
                    Bitmap.Config.ARGB_8888
                )
                bitmap.copyPixelsFromBuffer(plane.buffer)
                val cropped = Bitmap.createBitmap(bitmap, 0, 0, image.width, image.height)
                if (cropped != bitmap) bitmap.recycle()
                latestBitmap = cropped
                val b64 = encodeJpeg65(cropped)
                lastFrameSentMs = now
                onFrameReady(b64)
            } finally {
                image.close()
            }
        }, handler)

        virtualDisplay = projection.createVirtualDisplay(
            "UltronVisionDisplay",
            scaled.first,
            scaled.second,
            densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface,
            null,
            handler
        )
        _isActive.value = true
    }

    fun captureOnDemandBase64(): String? {
        val bmp = latestBitmap ?: return null
        return encodeJpeg65(bmp)
    }

    fun stop() {
        _isActive.value = false
        runCatching { virtualDisplay?.release() }
        virtualDisplay = null
        runCatching { imageReader?.close() }
        imageReader = null
        runCatching { mediaProjection?.stop() }
        mediaProjection = null
        runCatching { bgThread?.quitSafely() }
        bgThread = null
        bgHandler = null
    }

    private fun computeScaledDimensions(w: Int, h: Int, maxEdge: Int): Pair<Int, Int> {
        val maxSide = maxOf(w, h).coerceAtLeast(1)
        if (maxSide <= maxEdge) return w.coerceAtLeast(1) to h.coerceAtLeast(1)
        val scale = maxEdge.toFloat() / maxSide
        return (w * scale).toInt().coerceAtLeast(1) to (h * scale).toInt().coerceAtLeast(1)
    }

    private fun encodeJpeg65(bitmap: Bitmap): String {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 65, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }
}
