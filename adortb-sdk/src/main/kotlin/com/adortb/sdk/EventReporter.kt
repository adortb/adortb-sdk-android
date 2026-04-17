package com.adortb.sdk

import android.content.Context
import android.content.SharedPreferences
import com.adortb.sdk.net.HttpClient
import com.google.gson.Gson
import java.util.concurrent.Executors

enum class EventType(val value: String) {
    IMPRESSION("impression"),
    CLICK("click"),
    VIEWABLE("viewable")
}

data class EventPayload(
    val type: String,
    val slot_id: String,
    val timestamp: Long,
    val app_bundle: String,
    val device_id: String?
)

class EventReporter(
    private val context: Context,
    private val eventBaseUrl: String,
    timeoutMs: Long = 3000L
) {
    private val httpClient = HttpClient(timeoutMs)
    private val gson = Gson()
    private val executor = Executors.newSingleThreadExecutor()
    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("adortb_event_queue", Context.MODE_PRIVATE)
    }

    init {
        replayPendingEvents()
    }

    fun report(type: EventType, slotId: String, deviceId: String?) {
        val payload = EventPayload(
            type = type.value,
            slot_id = slotId,
            timestamp = System.currentTimeMillis(),
            app_bundle = context.packageName,
            device_id = deviceId
        )
        sendEvent(payload)
    }

    private fun sendEvent(payload: EventPayload) {
        executor.execute {
            val json = gson.toJson(payload)
            val url = "$eventBaseUrl/v1/event"
            enqueueToStore(json)
            httpClient.upload(url, json)
            dequeueFromStore(json)
        }
    }

    private fun replayPendingEvents() {
        executor.execute {
            val all = prefs.all.toMap()
            all.values.filterIsInstance<String>().forEach { json ->
                try {
                    httpClient.upload("$eventBaseUrl/v1/event", json)
                    dequeueFromStore(json)
                } catch (_: Exception) {}
            }
        }
    }

    private fun enqueueToStore(json: String) {
        val key = "evt_${System.nanoTime()}"
        val all = prefs.all
        if (all.size >= 100) {
            val oldest = all.keys.minOrNull() ?: return
            prefs.edit().remove(oldest).apply()
        }
        prefs.edit().putString(key, json).apply()
    }

    private fun dequeueFromStore(json: String) {
        val key = prefs.all.entries.firstOrNull { it.value == json }?.key ?: return
        prefs.edit().remove(key).apply()
    }
}
