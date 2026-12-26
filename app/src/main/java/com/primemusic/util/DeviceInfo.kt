package com.primemusic.util

import android.content.Context
import android.os.Build

object DeviceInfo {

    fun getVersionName(context: Context): String {
        return try {
            context.packageManager
                .getPackageInfo(context.packageName, 0)
                .versionName ?: "unknown"
        } catch (e: Exception) {
            "unknown"
        }
    }

    fun getVersionCode(context: Context): Long {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
        } catch (e: Exception) {
            0L
        }
    }

    fun buildFeedbackBody(context: Context): String {
        val versionName = getVersionName(context)
        val versionCode = getVersionCode(context)
        return buildString {
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("App: v$versionName ($versionCode)")
            appendLine()
            appendLine("---")
            appendLine()
            appendLine("(Please describe your feedback below)")
        }
    }
}
