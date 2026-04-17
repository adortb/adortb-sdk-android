# adortb-sdk-android — AI 开发入口

## 项目概述

adortb Android Kotlin SDK，为 Android 21+ 应用提供 Banner 广告和 Native 广告接入能力。

## 快速入手

```bash
./gradlew :adortb-sdk:build      # 编译
./gradlew :adortb-sdk:test       # 跑单元测试
```

## 核心文件

| 文件 | 职责 |
|------|------|
| `AdortbSDK.kt` | 单例入口，init / loadNativeAd |
| `BannerAdView.kt` | FrameLayout 子类，加载渲染 Banner |
| `NativeAd.kt` | Native 广告数据对象 |
| `EventReporter.kt` | 事件上报 + SharedPreferences 重试队列 |
| `ImpressionTracker.kt` | ViewTreeObserver 50% 可见 1s 触发 |
| `DeviceInfo.kt` | 设备信息采集 |
| `PrivacyCompat.kt` | GAID/GDPR 处理 |
| `net/HttpClient.kt` | OkHttp 封装 |

## 渐进式任务

- **新广告类型**: 扩展 `AdSlot` + 新建 `InterstitialAdActivity`
- **WorkManager 批量上报**: 替换 `EventReporter` 中 SharedPreferences 为 Room + WorkManager
- **OAID 支持**: 在 `PrivacyCompat.kt` 中加入 MSA SDK 调用
- **测试扩展**: 在 `AdortbSDKTest.kt` 补充 Robolectric 测试

## 端点

- Bid: `POST {serverUrl}/v1/bid`
- Event: `POST {eventUrl}/v1/event`
