package com.adortb.sdk

data class AdortbConfig(
    val publisherId: String,
    val serverUrl: String,
    val eventUrl: String = deriveEventUrl(serverUrl),
    val timeout: Long = 3000L,
    val debug: Boolean = false
) {
    companion object {
        private fun deriveEventUrl(serverUrl: String): String {
            return try {
                val uri = java.net.URI(serverUrl)
                java.net.URI(uri.scheme, uri.userInfo, uri.host, 8083, "", null, null).toString()
            } catch (e: Exception) {
                serverUrl
            }
        }
    }
}
