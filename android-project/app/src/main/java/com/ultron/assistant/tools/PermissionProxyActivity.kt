package com.ultron.assistant.tools

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle

// Lightweight translucent proxy activity to request MediaProjection consent cleanly.
class PermissionProxyActivity : Activity() {
    companion object {
        const val REQUEST_PROJECTION = 4099
        var onProjectionResult: ((Int, Intent?) -> Unit)? = null
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mgr = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        startActivityForResult(mgr.createScreenCaptureIntent(), REQUEST_PROJECTION)
    }

    @Deprecated("Handled via Activity result callback for translucent proxy")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_PROJECTION) {
            onProjectionResult?.invoke(resultCode, data)
        }
        finish()
    }
}
