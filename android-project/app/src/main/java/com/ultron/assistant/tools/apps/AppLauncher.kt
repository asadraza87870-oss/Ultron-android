package com.ultron.assistant.tools.apps

import android.content.Context
import android.content.Intent
import android.net.Uri

class AppLauncher(private val context: Context) {
    private val knownPackages = mapOf(
        "instagram" to "com.instagram.android",
        "whatsapp" to "com.whatsapp",
        "whatsapp business" to "com.whatsapp.w4b",
        "youtube" to "com.google.android.youtube",
        "chrome" to "com.android.chrome",
        "maps" to "com.google.android.apps.maps",
        "google maps" to "com.google.android.apps.maps"
    )

    fun launchByName(nameOrPackage: String): String {
        val key = nameOrPackage.lowercase().trim()
        val mapped = knownPackages[key]
        if (mapped != null) return launchPackage(mapped)

        val directIntent = context.packageManager.getLaunchIntentForPackage(nameOrPackage)
        if (directIntent != null) {
            directIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(directIntent)
            return "Opened $nameOrPackage."
        }

        val pm = context.packageManager
        val launchIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val match = pm.queryIntentActivities(launchIntent, 0).firstOrNull { info ->
            info.loadLabel(pm).toString().lowercase().contains(key)
        } ?: return "App '$nameOrPackage' not found."

        return launchPackage(match.activityInfo.packageName)
    }

    fun launchPackage(pkg: String): String {
        val intent = context.packageManager.getLaunchIntentForPackage(pkg)
            ?: return "Package '$pkg' is not installed."
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return "Launched $pkg."
    }

    fun openUrl(url: String): String {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return "Opened $url."
    }

    fun openYouTubeSearch(query: String): String {
        val encoded = Uri.encode(query)
        return openUrl("https://www.youtube.com/results?search_query=$encoded")
    }

    fun openChrome(url: String): String {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            setPackage("com.android.chrome")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            "Opened Chrome: $url"
        }.getOrElse {
            openUrl(url)
        }
    }
}
