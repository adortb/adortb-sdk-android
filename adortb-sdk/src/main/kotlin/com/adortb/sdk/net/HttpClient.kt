package com.adortb.sdk.net

import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

internal class HttpClient(timeoutMs: Long = 3000L) {

    private val gson = Gson()
    private val client = OkHttpClient.Builder()
        .connectTimeout(timeoutMs, TimeUnit.MILLISECONDS)
        .readTimeout(timeoutMs, TimeUnit.MILLISECONDS)
        .writeTimeout(timeoutMs, TimeUnit.MILLISECONDS)
        .build()

    private val jsonMediaType = "application/json".toMediaType()

    fun <T : Any, R : Any> post(
        url: String,
        body: T,
        responseType: Class<R>,
        onSuccess: (R) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        val json = gson.toJson(body)
        val requestBody = json.toRequestBody(jsonMediaType)
        val request = Request.Builder().url(url).post(requestBody).build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {
                onError(e)
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                response.use { resp ->
                    val bodyStr = resp.body?.string()
                    if (!resp.isSuccessful || bodyStr == null) {
                        onError(Exception("HTTP ${resp.code}"))
                        return
                    }
                    try {
                        val result = gson.fromJson(bodyStr, responseType)
                        onSuccess(result)
                    } catch (e: Exception) {
                        onError(e)
                    }
                }
            }
        })
    }

    fun upload(url: String, json: String) {
        try {
            val requestBody = json.toRequestBody(jsonMediaType)
            val request = Request.Builder().url(url).post(requestBody).build()
            client.newCall(request).execute().use { }
        } catch (_: Exception) {
        }
    }
}
