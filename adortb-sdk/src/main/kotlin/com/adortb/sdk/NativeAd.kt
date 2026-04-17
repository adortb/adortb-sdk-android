package com.adortb.sdk

import java.net.URL

class NativeAd internal constructor(
    val slotId: String,
    val title: String?,
    val description: String?,
    val imageUrl: String?,
    val clickUrl: String?,
    val sponsoredBy: String?,
    private val nurl: String?,
    private val reporter: EventReporter,
    private val deviceId: String?
) {
    private var impressionFired = false
    private var clickFired = false

    fun recordImpression() {
        if (impressionFired) return
        impressionFired = true
        reporter.report(EventType.IMPRESSION, slotId, deviceId)
        fireNurl()
    }

    fun recordClick() {
        if (clickFired) return
        clickFired = true
        reporter.report(EventType.CLICK, slotId, deviceId)
    }

    fun recordViewable() {
        reporter.report(EventType.VIEWABLE, slotId, deviceId)
    }

    private fun fireNurl() {
        val nurlStr = nurl ?: return
        Thread {
            try {
                URL(nurlStr).openStream().close()
            } catch (_: Exception) {}
        }.start()
    }
}
