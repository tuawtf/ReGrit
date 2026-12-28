package com.shub39.grit.shared.ui.task

import android.util.Base64
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

private val scannerJson = Json { ignoreUnknownKeys = true }

actual suspend fun scanTasksFromImage(
    baseUrl: String,
    apiKey: String,
    model: String,
    imageBytes: ByteArray,
): Result<List<String>> =
    withContext(Dispatchers.IO) {
        runCatching {
            val trimmedUrl = baseUrl.trim().trimEnd('/')
            require(trimmedUrl.startsWith("http://") || trimmedUrl.startsWith("https://")) {
                "Invalid Base URL"
            }

            val base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
            val prompt =
                "Look at this image and focus specifically on list/bullet items marked with symbols " +
                    "such as dots (•), asterisks/stars (*, ★), dashes (-), arrows (→), checkboxes ([ ]), " +
                    "or numbering (1., 1)). Ignore page titles, dates, headers, or unrelated notes, and " +
                    "extract ONLY those bulleted/listed task items without the bullet symbols. " +
                    "Return ONLY a JSON array of short task strings in the same language as the image, " +
                    "for example [\"Task 1\", \"Task 2\"]. Do not include markdown formatting or extra text."

            val requestBody =
                buildJsonObject {
                    put("model", model.trim().ifEmpty { "gpt-4o-mini" })
                    put(
                        "messages",
                        buildJsonArray {
                            add(
                                buildJsonObject {
                                    put("role", "user")
                                    put(
                                        "content",
                                        buildJsonArray {
                                            add(
                                                buildJsonObject {
                                                    put("type", "text")
                                                    put("text", prompt)
                                                }
                                            )
                                            add(
                                                buildJsonObject {
                                                    put("type", "image_url")
                                                    put(
                                                        "image_url",
                                                        buildJsonObject {
                                                            put(
                                                                "url",
                                                                "data:image/jpeg;base64,$base64Image",
                                                            )
                                                        },
                                                    )
                                                }
                                            )
                                        },
                                    )
                                }
                            )
                        },
                    )
                }
                .toString()

            val endpoint = URL("$trimmedUrl/chat/completions")
            val connection =
                (endpoint.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 45000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Accept", "application/json")
                    if (apiKey.isNotBlank()) {
                        setRequestProperty("Authorization", "Bearer ${apiKey.trim()}")
                    }
                }

            try {
                connection.outputStream.use { it.write(requestBody.toByteArray(Charsets.UTF_8)) }

                val code = connection.responseCode
                val body =
                    if (code in 200..299) {
                        connection.inputStream.bufferedReader().use { it.readText() }
                    } else {
                        val err =
                            connection.errorStream?.bufferedReader()?.use { it.readText() }?.take(200)
                                ?: connection.responseMessage
                                ?: "Error"
                        throw IllegalStateException("HTTP $code: $err")
                    }

                parseScannedTasksResponse(body)
            } finally {
                connection.disconnect()
            }
        }
    }

private fun parseScannedTasksResponse(responseBody: String): List<String> {
    val root = scannerJson.parseToJsonElement(responseBody).jsonObject
    val content =
        root["choices"]
            ?.jsonArray
            ?.firstOrNull()
            ?.jsonObject
            ?.get("message")
            ?.jsonObject
            ?.get("content")
            ?.jsonPrimitive
            ?.content
            ?.trim()
            .orEmpty()

    if (content.isEmpty()) return emptyList()

    val cleaned =
        content
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

    val jsonArrayStart = cleaned.indexOf('[')
    val jsonArrayEnd = cleaned.lastIndexOf(']')
    if (jsonArrayStart != -1 && jsonArrayEnd > jsonArrayStart) {
        val candidate = cleaned.substring(jsonArrayStart, jsonArrayEnd + 1)
        runCatching {
            val element = scannerJson.parseToJsonElement(candidate)
            if (element is JsonArray) {
                return element
                    .mapNotNull { item ->
                        when (item) {
                            is JsonPrimitive -> item.content.trim().take(100)
                            is JsonObject -> item["title"]?.jsonPrimitive?.content?.trim()?.take(100)
                            else -> null
                        }
                    }
                    .filter { it.isNotBlank() }
            }
        }
    }

    return cleaned
        .lines()
        .map { line ->
            line.trim()
                .replace(Regex("^[-*•]\\s+"), "")
                .replace(Regex("^\\d+[.)]\\s+"), "")
                .trim()
                .take(100)
        }
        .filter { it.isNotBlank() }
}
