package com.shub39.grit.shared.ui.setting

expect suspend fun testAiConnection(baseUrl: String, apiKey: String, model: String): Result<String>
