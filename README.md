# adortb Android SDK

adortb 广告平台的 Android Kotlin SDK，支持 Banner 和 Native 广告，最低兼容 Android 5.0 (API 21)。

## SDK 架构定位

```
┌──────────────────────────────────────────────┐
│              你的 Android App                 │
│  ┌──────────────┐    ┌──────────────────┐    │
│  │ BannerAdView │    │    NativeAd      │    │
│  └──────┬───────┘    └────────┬─────────┘    │
│         └────────────┬────────┘              │
│               AdortbSDK (SDK)                │
└──────────────────────┼───────────────────────┘
                       │
          ┌────────────┴────────────┐
          ▼                        ▼
  ADX Bid Server             Event Server
  POST /v1/bid               POST /v1/event
```

## 集成方式

### 方式一：本地 AAR

将 `adortb-sdk-release.aar` 放入 `libs/` 目录，然后在 `build.gradle.kts` 添加：

```kotlin
dependencies {
    implementation(files("libs/adortb-sdk-release.aar"))
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
}
```

### 方式二：Maven（规划中）

```kotlin
dependencies {
    implementation("com.adortb:adortb-sdk-android:1.0.0")
}
```

## 快速开始

### 1. 初始化 SDK

在 `Application.onCreate()` 中：

```kotlin
import com.adortb.sdk.AdortbSDK
import com.adortb.sdk.AdortbConfig

AdortbSDK.init(this, AdortbConfig(
    publisherId = "pub_123",
    serverUrl = "http://your-adx-server:8080",
    eventUrl = "http://your-event-server:8083"
))
```

### 2. 请求 Banner 广告

```kotlin
import com.adortb.sdk.*

val banner = BannerAdView(context).apply {
    slotId = "slot_xxx"
    size = AdSize.BANNER_320_50
    setListener(object : AdListener {
        override fun onLoaded() { /* 展示成功 */ }
        override fun onFailed(err: AdError) { /* 处理失败 */ }
        override fun onClick() { /* 用户点击 */ }
    })
}
parentLayout.addView(banner)
banner.load()
```

### 3. 请求 Native 广告

```kotlin
AdortbSDK.loadNativeAd("slot_yyy") { result ->
    result.onSuccess { nativeAd ->
        // 使用 nativeAd.title / imageUrl / clickUrl 自定义渲染
        nativeAd.recordImpression()
    }
    result.onFailure { err ->
        Log.e("Adortb", "Native 失败: ${err.message}")
    }
}
```

## 配置参数

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `publisherId` | String | 必填 | 媒体方 ID |
| `serverUrl` | String | 必填 | ADX Bid 服务地址 |
| `eventUrl` | String | serverUrl 同主机:8083 | 事件上报地址 |
| `timeout` | Long | 3000 | 请求超时（毫秒） |
| `debug` | Boolean | false | 调试日志 |

## 广告尺寸

| 枚举值 | 宽 × 高 |
|--------|---------|
| `AdSize.BANNER_320_50` | 320 × 50 |
| `AdSize.BANNER_300_250` | 300 × 250 |
| `AdSize.BANNER_728_90` | 728 × 90 |

## 系统要求

- Android 5.0+ (API 21+)
- Kotlin 1.9+
- compileSdk 34

## 权限

SDK 自动声明以下权限（AndroidManifest 合并）：

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

## 架构文档

详见 [docs/architecture.md](docs/architecture.md)
