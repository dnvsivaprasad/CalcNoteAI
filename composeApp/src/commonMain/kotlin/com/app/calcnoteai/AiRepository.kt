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
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.jsonArray
import org.calcnoteai.project.Constants
import org.calcnoteai.project.Message
import org.calcnoteai.project.OpenAIRequest
import org.calcnoteai.project.OpenAIResponse
import org.calcnoteai.project.CalculationResponse

class AiRepository {

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun getAiResponse(prompt: String): CalculationResponse {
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
You are a financial mathematics expert. Analyze the user's query and extract information into a structured JSON format.

Respond ONLY with valid JSON (no markdown, no code blocks) in this exact structure:
{
  "input": "The original user query",
  "highlights": [
    {"label": "Amount/Principal", "value": "1 lakh", "type": "amount"},
    {"label": "Rate", "value": "5%", "type": "rate"},
    {"label": "Time", "value": "1 year", "type": "time"}
  ],
  "formula": "SI = (P × R × T) / 100",
  "variables": [
    {"name": "Principal", "value": "1,00,000", "unit": "₹", "icon": "chart"},
    {"name": "Rate", "value": "5", "unit": "%", "icon": "percent"},
    {"name": "Time", "value": "1", "unit": "year", "icon": "calendar"}
  ],
  "results": [
    {"label": "Interest Earned", "value": "5,000", "unit": "₹", "icon": "chart"},
    {"label": "Total After 1 Year", "value": "1,05,000", "unit": "₹", "icon": "arrow"}
  ],
  "explanation": "Brief explanation of the calculation"
}

Extract and convert values as needed. Use proper formatting for Indian currency with commas.
Be precise with calculations.
"""
                            ),
                            Message("user", prompt)
                        )
                    )
                )
            }.body()

            val content = response.choices.firstOrNull()?.message?.content ?: return CalculationResponse(explanation = "No response from API")
            
            // Try to parse as structured JSON
            try {
                val json = Json.parseToJsonElement(content).jsonObject
                CalculationResponse(
                    input = json["input"]?.jsonPrimitive?.content ?: "",
                    highlights = parseHighlights(json),
                    formula = json["formula"]?.jsonPrimitive?.content ?: "",
                    variables = parseVariables(json),
                    results = parseResults(json),
                    explanation = json["explanation"]?.jsonPrimitive?.content ?: ""
                )
            } catch (e: Exception) {
                // Fallback: return error response
                CalculationResponse(explanation = "Error parsing response: ${e.message}")
            }

        } catch (e: Exception) {
            CalculationResponse(explanation = "Error: ${e.message}")
        }
    }

    private fun parseHighlights(json: kotlinx.serialization.json.JsonObject): List<org.calcnoteai.project.InputHighlight> {
        return try {
            json["highlights"]?.let { highlights ->
                highlights.jsonArray
                    .map { item ->
                        item.jsonObject.let {
                            org.calcnoteai.project.InputHighlight(
                                label = it["label"]?.jsonPrimitive?.content ?: "",
                                value = it["value"]?.jsonPrimitive?.content ?: "",
                                type = it["type"]?.jsonPrimitive?.content ?: ""
                            )
                        }
                    }
            } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseVariables(json: kotlinx.serialization.json.JsonObject): List<org.calcnoteai.project.Variable> {
        return try {
            json["variables"]?.let { variables ->
                variables.jsonArray
                    .map { item ->
                        item.jsonObject.let {
                            org.calcnoteai.project.Variable(
                                name = it["name"]?.jsonPrimitive?.content ?: "",
                                value = it["value"]?.jsonPrimitive?.content ?: "",
                                unit = it["unit"]?.jsonPrimitive?.content ?: "",
                                icon = it["icon"]?.jsonPrimitive?.content ?: ""
                            )
                        }
                    }
            } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseResults(json: kotlinx.serialization.json.JsonObject): List<org.calcnoteai.project.ResultItem> {
        return try {
            json["results"]?.let { results ->
                results.jsonArray
                    .map { item ->
                        item.jsonObject.let {
                            org.calcnoteai.project.ResultItem(
                                label = it["label"]?.jsonPrimitive?.content ?: "",
                                value = it["value"]?.jsonPrimitive?.content ?: "",
                                unit = it["unit"]?.jsonPrimitive?.content ?: "",
                                icon = it["icon"]?.jsonPrimitive?.content ?: ""
                            )
                        }
                    }
            } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }
}