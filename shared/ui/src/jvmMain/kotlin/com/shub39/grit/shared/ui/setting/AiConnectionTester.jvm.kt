package com.shub39.grit.shared.ui.setting

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual suspend fun testAiConnection(
    baseUrl: String,
    apiKey: String,
    model: String,
): Result<String> =
    withContext(Dispatchers.IO) {
        runCatching {
            val trimmedUrl = baseUrl.trim().trimEnd('/')
            require(trimmedUrl.startsWith("http://") || trimmedUrl.startsWith("https://")) {
                "Invalid Base URL"
            }

            val endpoint = URL("$trimmedUrl/models")
            val connection =
                (endpoint.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                    if (apiKey.isNotBlank()) {
                        setRequestProperty("Authorization", "Bearer ${apiKey.trim()}")
                    }
                    setRequestProperty("Accept", "application/json")
                }

            try {
                val code = connection.responseCode
                if (code in 200..299) {
                    "HTTP $code OK"
                } else {
                    val errorBody =
                        connection.errorStream?.bufferedReader()?.use { it.readText() }?.take(120)
                            ?: connection.responseMessage
                            ?: "Error"
                    throw IllegalStateException("HTTP $code: $errorBody")
                }
            } finally {
                connection.disconnect()
            }
        }
    }
