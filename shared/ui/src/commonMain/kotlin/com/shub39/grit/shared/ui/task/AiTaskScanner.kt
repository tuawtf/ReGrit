package com.shub39.grit.shared.ui.task

expect suspend fun scanTasksFromImage(
    baseUrl: String,
    apiKey: String,
    model: String,
    imageBytes: ByteArray,
): Result<List<String>>
