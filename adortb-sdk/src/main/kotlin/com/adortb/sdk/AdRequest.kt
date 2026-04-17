package com.adortb.sdk

import com.google.gson.annotations.SerializedName

data class BidRequestImp(
    val id: String,
    val banner: BannerObject? = null,
    val native: NativeObject? = null
) {
    data class BannerObject(val w: Int, val h: Int)
    data class NativeObject(val request: String = "{\"ver\":\"1.1\"}")
}

data class BidRequestApp(
    val bundle: String,
    val name: String,
    val publisher: BidRequestPublisher
)

data class BidRequestPublisher(val id: String)

data class BidRequestDevice(
    val ua: String,
    val make: String,
    val model: String,
    val os: String,
    val osv: String,
    val w: Int,
    val h: Int,
    val ifa: String?,
    val dnt: Int
)

data class BidRequest(
    val id: String,
    val imp: List<BidRequestImp>,
    val app: BidRequestApp,
    val device: BidRequestDevice
)
