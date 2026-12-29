package com.example.tvremote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class WifiRemoteController(
    private val defaultPort: Int = 8080,
    private val timeoutMs: Int = 4000
) {

    suspend fun sendHttpCommand(
        hostOrIp: String,
        endpoint: String,
        method: String = "POST"
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanHost = hostOrIp.trim()
                .removePrefix("http://")
                .removePrefix("https://")
                .trimEnd('/')

            if (cleanHost.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("Invalid IP or host"))
            }

            val normalizedEndpoint = if (endpoint.startsWith("/")) endpoint else "/$endpoint"
            val targetUrl = if (cleanHost.contains(":")) {
                "http://$cleanHost$normalizedEndpoint"
            } else {
                "http://$cleanHost:$defaultPort$normalizedEndpoint"
            }

            val connection = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                doInput = true
                if (method == "POST" || method == "PUT") {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }
            }

            try {
                val responseCode = connection.responseCode
                if (responseCode in 200..299) {
                    Result.success("HTTP $responseCode")
                } else {
                    Result.failure(RuntimeException("HTTP $responseCode"))
                }
            } finally {
                connection.disconnect()
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
