package com.shub39.grit.shared.ui.task

actual suspend fun scanTasksFromImage(
    baseUrl: String,
    apiKey: String,
    model: String,
    imageBytes: ByteArray,
): Result<List<String>> = Result.failure(UnsupportedOperationException("Camera scan is Android-only"))
