package com.mohid.obd2dash.ai

abstract class GeminiClient {
    sealed interface Result {
        data class Success(val text: String) : Result
        data class Failure(val message: String) : Result
    }

    abstract suspend fun generate(
        apiKey: String,
        model: String,
        systemPrompt: String,
        userPrompt: String,
        json: Boolean = false,
    ): Result
}
