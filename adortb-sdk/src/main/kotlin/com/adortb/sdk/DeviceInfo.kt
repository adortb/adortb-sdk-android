package com.adortb.sdk

import android.content.Context
import android.os.Build
import android.provider.Settings
import android.util.DisplayMetrics

data class DeviceInfo(
    val userAgent: String,
    val make: String,
    val model: String,
    val os: String,
    val osVersion: String,
    val screenWidth: Int,
    val screenHeight: Int
) {
    companion object {
        fun collect(context: Context): DeviceInfo {
            val metrics = context.resources.displayMetrics
            return DeviceInfo(
                userAgent = buildUserAgent(),
                make = Build.MANUFACTURER,
                model = Build.MODEL,
                os = "Android",
                osVersion = Build.VERSION.RELEASE,
                screenWidth = metrics.widthPixels,
                screenHeight = metrics.heightPixels
            )
        }

        private fun buildUserAgent(): String {
            return "Mozilla/5.0 (Linux; Android ${Build.VERSION.RELEASE}; ${Build.MODEL}) " +
                    "AppleWebKit/537.36 (KHTML, like Gecko) " +
                    "Chrome/120.0.0.0 Mobile Safari/537.36"
        }

        fun getAndroidId(context: Context): String? {
            return try {
                Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
                    ?.takeIf { it.isNotBlank() && it != "9774d56d682e549c" }
            } catch (_: Exception) {
                null
            }
        }
    }
}
