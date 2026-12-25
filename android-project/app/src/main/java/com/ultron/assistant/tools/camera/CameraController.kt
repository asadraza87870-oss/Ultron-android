package com.ultron.assistant.tools.camera

import android.content.Context
import android.content.Intent
import android.provider.MediaStore

class CameraController(private val context: Context) {
    fun launch(action: String): String {
        val intentAction = when (action.lowercase()) {
            "video", "reel" -> MediaStore.ACTION_VIDEO_CAPTURE
            else -> MediaStore.ACTION_IMAGE_CAPTURE
        }
        val intent = Intent(intentAction).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (action.lowercase() == "selfie") {
                putExtra("android.intent.extras.CAMERA_FACING", 1)
            }
        }
        return runCatching {
            context.startActivity(intent)
            "Camera launched ($action)."
        }.getOrElse { "Camera unavailable: ${it.message}" }
    }
}
