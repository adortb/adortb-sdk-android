package com.adortb.sdk

import android.content.Context

class PrivacyCompat(private val context: Context) {

    private var gdprConsent: Boolean? = null
    private var cachedGaid: String? = null
    private var gaidResolved = false

    fun setGdprConsent(consent: Boolean) {
        gdprConsent = consent
    }

    val isGdprConsentGiven: Boolean get() = gdprConsent ?: true

    val dnt: Int get() = if (isGdprConsentGiven) 0 else 1

    fun resolveDeviceId(onResolved: (String?) -> Unit) {
        if (gaidResolved) {
            onResolved(cachedGaid ?: DeviceInfo.getAndroidId(context))
            return
        }

        // 优先 GAID（Google Advertising ID），降级 AndroidID
        Thread {
            val id = tryGetGaid() ?: DeviceInfo.getAndroidId(context)
            gaidResolved = true
            cachedGaid = tryGetGaid()
            onResolved(id)
        }.start()
    }

    private fun tryGetGaid(): String? {
        return try {
            val adIdClass = Class.forName("com.google.android.gms.ads.identifier.AdvertisingIdClient")
            val infoMethod = adIdClass.getMethod("getAdvertisingIdInfo", Context::class.java)
            val info = infoMethod.invoke(null, context)
            val isLimitTrackingMethod = info.javaClass.getMethod("isLimitAdTrackingEnabled")
            val isLimitTracking = isLimitTrackingMethod.invoke(info) as? Boolean ?: false
            if (isLimitTracking) return null
            val idMethod = info.javaClass.getMethod("getId")
            idMethod.invoke(info) as? String
        } catch (_: Exception) {
            null
        }
    }
}
