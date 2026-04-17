package com.adortb.sdk

import android.content.Context
import android.util.AttributeSet
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.browser.customtabs.CustomTabsIntent

class BannerAdView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    var slotId: String = ""
    var size: AdSize = AdSize.BANNER_320_50
    private var listener: AdListener? = null

    private var clickUrl: String? = null
    private var impressionTracker: ImpressionTracker? = null
    private var impressionFired = false

    fun setListener(l: AdListener) {
        listener = l
    }

    fun load() {
        val sdk = AdortbSDK.instance
        if (sdk == null) {
            listener?.onFailed(AdError.NotInitialized)
            return
        }

        val slot = AdSlot(slotId, AdType.BANNER, size)
        sdk.requestBid(slot) { result ->
            post {
                result.fold(
                    onSuccess = { response -> handleResponse(response, sdk) },
                    onFailure = { err ->
                        listener?.onFailed(
                            if (err is AdError) err else AdError.NetworkError(err)
                        )
                    }
                )
            }
        }
    }

    private fun handleResponse(response: BidResponse, sdk: AdortbSDK) {
        val bid = response.seatbid?.firstOrNull()?.bid?.firstOrNull()
        if (bid?.adm == null) {
            listener?.onFailed(AdError.NoBid)
            return
        }

        clickUrl = bid.clickUrl
        renderBanner(bid.adm, bid.w ?: size.width, bid.h ?: size.height)
        fireImpression(sdk.reporter, bid.nurl)
        setupImpressionTracker(sdk.reporter)
        listener?.onLoaded()
    }

    private fun renderBanner(markup: String, w: Int, h: Int) {
        removeAllViews()
        val webView = WebView(context).apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            }
            webViewClient = WebViewClient()
            loadDataWithBaseURL(null, markup, "text/html", "utf-8", null)
        }
        addView(webView, LayoutParams(
            dpToPx(w),
            dpToPx(h)
        ))

        setOnClickListener {
            val url = clickUrl ?: return@setOnClickListener
            try {
                val intent = CustomTabsIntent.Builder().build()
                intent.launchUrl(context, android.net.Uri.parse(url))
            } catch (_: Exception) {}
            listener?.onClick()
            AdortbSDK.instance?.reporter?.report(EventType.CLICK, slotId, AdortbSDK.instance?.deviceId)
        }
    }

    private fun fireImpression(reporter: EventReporter, nurl: String?) {
        if (impressionFired) return
        impressionFired = true
        reporter.report(EventType.IMPRESSION, slotId, AdortbSDK.instance?.deviceId)
        if (nurl != null) {
            Thread {
                try { java.net.URL(nurl).openStream().close() } catch (_: Exception) {}
            }.start()
        }
    }

    private fun setupImpressionTracker(reporter: EventReporter) {
        val tracker = ImpressionTracker(this) {
            reporter.report(EventType.VIEWABLE, slotId, AdortbSDK.instance?.deviceId)
        }
        impressionTracker = tracker
        tracker.start()
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        impressionTracker?.stop()
    }
}

private val BidResponseBid.clickUrl: String? get() = null
