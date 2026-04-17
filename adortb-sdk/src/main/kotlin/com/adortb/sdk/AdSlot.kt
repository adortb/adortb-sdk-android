package com.adortb.sdk

enum class AdSize(val width: Int, val height: Int) {
    BANNER_320_50(320, 50),
    BANNER_300_250(300, 250),
    BANNER_728_90(728, 90);
}

enum class AdType {
    BANNER,
    NATIVE
}

data class AdSlot(
    val slotId: String,
    val adType: AdType,
    val size: AdSize
)
