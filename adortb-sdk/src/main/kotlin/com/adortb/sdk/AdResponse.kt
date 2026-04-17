package com.adortb.sdk

import com.google.gson.annotations.SerializedName

data class NativeAdData(
    val title: String? = null,
    val description: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("click_url") val clickUrl: String? = null,
    @SerializedName("sponsored_by") val sponsoredBy: String? = null
)

data class BidResponseBid(
    val id: String,
    val impid: String,
    val price: Double,
    val adm: String? = null,
    val nurl: String? = null,
    val w: Int? = null,
    val h: Int? = null,
    val native: NativeAdData? = null
)

data class BidResponseSeatBid(
    val bid: List<BidResponseBid>
)

data class BidResponse(
    val id: String,
    val seatbid: List<BidResponseSeatBid>? = null,
    val cur: String? = null
)

sealed class AdError : Exception() {
    object NotInitialized : AdError() {
        override val message = "SDK not initialized. Call AdortbSDK.init() first."
    }
    object NoBid : AdError() {
        override val message = "No bid received for this slot."
    }
    data class NetworkError(val cause: Throwable) : AdError() {
        override val message = "Network error: ${cause.message}"
    }
    object InvalidResponse : AdError() {
        override val message = "Invalid response from server."
    }
}

interface AdListener {
    fun onLoaded()
    fun onFailed(err: AdError)
    fun onClick()
}
