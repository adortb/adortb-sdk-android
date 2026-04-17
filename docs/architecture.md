# adortb Android SDK 架构文档

## SDK 内部架构

```
┌─────────────────────────────────────────────────────────────────┐
│                         App 层                                   │
│  ┌────────────┐  ┌──────────────────┐  ┌────────────────────┐  │
│  │ BannerAd   │  │    NativeAd      │  │  Custom View       │  │
│  │ View       │  │  (App 自定义渲染) │  │                    │  │
│  └─────┬──────┘  └────────┬─────────┘  └────────────────────┘  │
└────────┼─────────────────┼────────────────────────────────────── ┘
         │                 │
         ▼                 ▼
┌─────────────────────────────────────────────────────────────────┐
│                    AdortbSDK (单例)                              │
│  init() / loadNativeAd() / requestBid()                        │
└────────────────────────┬────────────────────────────────────────┘
                         │
          ┌──────────────┼──────────────┐
          ▼              ▼              ▼
   ┌─────────────┐ ┌──────────────┐ ┌──────────────────┐
   │  HttpClient │ │EventReporter │ │  PrivacyCompat   │
   │  (OkHttp)   │ │ (事件上报)   │ │  (GAID/GDPR)    │
   └──────┬──────┘ └──────┬───────┘ └──────────────────┘
          │               │
          ▼               ▼
   ┌─────────────┐ ┌──────────────────┐
   │  OkHttp     │ │ SharedPreferences│
   │  Client     │ │ (重试队列)       │
   └──────┬──────┘ └──────────────────┘
          │
   ┌──────┼────────────────┐
   ▼                       ▼
ADX Server             Event Server
POST /v1/bid           POST /v1/event
:8080                  :8083
```

## 广告请求时序图

```
App                  AdortbSDK        HttpClient        ADX Server
 │                       │                │                 │
 │  AdortbSDK.init()     │                │                 │
 │──────────────────────>│                │                 │
 │                       │                │                 │
 │  BannerAdView.load()  │                │                 │
 │──────────────────────>│                │                 │
 │                       │ requestBid()   │                 │
 │                       │──────────────>│                 │
 │                       │               │  POST /v1/bid   │
 │                       │               │────────────────>│
 │                       │               │                 │
 │                       │               │  BidResponse    │
 │                       │               │<────────────────│
 │                       │<──────────────│                 │
 │  render Banner        │               │                 │
 │<──────────────────────│               │                 │
 │                       │               │                 │
 │  [ImpressionTracker 50% 可见 1s]      │                 │
 │──────────────────────>│ reportEvent(viewable)           │
```

## 事件上报流程图

```
用户操作/系统检测
      │
      ▼
EventReporter.report(type, slotId, deviceId)
      │
      ├──► 写入 SharedPreferences 队列（最多 100 条）
      │
      ├──► 后台线程 HttpClient.upload()
      │         │
      │         ├── 成功: 从 SharedPreferences 移除
      │         └── 失败: 保留，下次启动 replayPendingEvents()
      │
      └──► App 下次启动时 replayPendingEvents()

EventPayload JSON:
{
  "type": "impression|click|viewable",
  "slot_id": "slot_xxx",
  "timestamp": 1700000000000,
  "app_bundle": "com.example.app",
  "device_id": "GAID 或 AndroidID"
}
```

## 设备 ID 获取策略

```
resolveDeviceId()
      │
      ├── 尝试 GAID（Google Advertising ID）
      │       │
      │       ├── isLimitAdTracking=true → null
      │       └── 成功 → 使用 GAID
      │
      ├── 降级 AndroidID（Settings.Secure.ANDROID_ID）
      │       │
      │       └── 过滤已知无效值 "9774d56d682e549c"
      │
      └── 最终降级 → null（dnt=1）
```
