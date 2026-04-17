package com.adortb.sdk

import android.content.Context
import com.adortb.sdk.net.HttpClient
import com.google.gson.Gson
import java.util.UUID

class AdortbSDK private constructor(
    private val context: Context,
    private val config: AdortbConfig
) {
    internal val httpClient = HttpClient(config.timeout)
    internal val reporter = EventReporter(context, config.eventUrl, config.timeout)
    internal val privacy = PrivacyCompat(context)
    internal var deviceId: String? = null

    private val gson = Gson()

    init {
        privacy.resolveDeviceId { id -> deviceId = id }
    }

    internal fun requestBid(slot: AdSlot, callback: (Result<BidResponse>) -> Unit) {
        val device = DeviceInfo.collect(context)
        val imp = BidRequestImp(
            id = slot.slotId,
            banner = if (slot.adType == AdType.BANNER)
                BidRequestImp.BannerObject(slot.size.width, slot.size.height) else null,
            native = if (slot.adType == AdType.NATIVE)
                BidRequestImp.NativeObject() else null
        )

        val bidRequest = BidRequest(
            id = UUID.randomUUID().toString(),
            imp = listOf(imp),
            app = BidRequestApp(
                bundle = context.packageName,
                name = context.applicationInfo.loadLabel(context.packageManager).toString(),
                publisher = BidRequestPublisher(config.publisherId)
            ),
            device = BidRequestDevice(
                ua = device.userAgent,
                make = device.make,
                model = device.model,
                os = device.os,
                osv = device.osVersion,
                w = device.screenWidth,
                h = device.screenHeight,
                ifa = deviceId,
                dnt = privacy.dnt
            )
        )

        val url = "${config.serverUrl}/v1/bid"
        httpClient.post(
            url = url,
            body = bidRequest,
            responseType = BidResponse::class.java,
            onSuccess = { response -> callback(Result.success(response)) },
            onError = { err -> callback(Result.failure(AdError.NetworkError(err))) }
        )
    }

    companion object {
        @Volatile
        internal var instance: AdortbSDK? = null

        @JvmStatic
        fun init(context: Context, config: AdortbConfig) {
            if (instance == null) {
                synchronized(this) {
                    if (instance == null) {
                        instance = AdortbSDK(context.applicationContext, config)
                    }
                }
            }
        }

        @JvmStatic
        fun loadNativeAd(slotId: String, callback: (Result<NativeAd>) -> Unit) {
            val sdk = instance ?: run {
                callback(Result.failure(AdError.NotInitialized))
                return
            }

            val slot = AdSlot(slotId, AdType.NATIVE, AdSize.BANNER_300_250)
            sdk.requestBid(slot) { result ->
                result.fold(
                    onSuccess = { response ->
                        val bid = response.seatbid?.firstOrNull()?.bid?.firstOrNull()
                        val nativeData = bid?.native
                        if (nativeData == null) {
                            callback(Result.failure(AdError.NoBid))
                        } else {
                            val nativeAd = NativeAd(
                                slotId = slotId,
                                title = nativeData.title,
                                description = nativeData.description,
                                imageUrl = nativeData.imageUrl,
                                clickUrl = nativeData.clickUrl,
                                sponsoredBy = nativeData.sponsoredBy,
                                nurl = bid.nurl,
                                reporter = sdk.reporter,
                                deviceId = sdk.deviceId
                            )
                            callback(Result.success(nativeAd))
                        }
                    },
                    onFailure = { err ->
                        callback(Result.failure(
                            if (err is AdError) err else AdError.NetworkError(err)
                        ))
                    }
                )
            }
        }

        @JvmStatic
        val sdkVersion: String get() = "1.0.0"
    }
}
