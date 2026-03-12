package com.app.calcnoteai
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.calcnoteai.project.Constants
import org.calcnoteai.project.Message
import org.calcnoteai.project.OpenAIRequest
import org.calcnoteai.project.OpenAIResponse

class AiRepository {

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun getAiResponse(prompt: String): String {
        return try {

            val response: OpenAIResponse = client.post(
                "https://api.openai.com/v1/chat/completions"
            ) {
                contentType(ContentType.Application.Json)

                header("Authorization", "Bearer ${Constants.KEY}")

                setBody(
                    OpenAIRequest(
                        model = "gpt-4o-mini",
                        messages = listOf(
                            Message(
                                "system",
                                """
    You are a math tutor.
    
    Follow this exact format:
    
    1. Explain concept briefly.
    2. Show formula in plain readable math format.
       Do NOT use LaTeX like \[ \] or \text{}.
       Write formulas like:
       Total Amount = Principal + (Principal × Rate × Time)
    3. Show step-by-step calculation.
    4. Show final answer clearly.
    
    Keep formatting clean for mobile app display.
    """
                            ),
                            Message("user", prompt)
                        )
                    )
                )
            }.body()

            response.choices.firstOrNull()?.message?.content ?: "No response"

        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }
}