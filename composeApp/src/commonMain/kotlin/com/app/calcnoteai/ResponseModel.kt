package org.calcnoteai.project

import kotlinx.serialization.Serializable

@Serializable
data class AiRequest(
    val prompt: String
)

@Serializable
data class AiResponse(
    val output: String
)

@Serializable
data class OpenAIRequest(
    val model: String,
    val messages: List<Message>
)

@Serializable
data class Message(
    val role: String,
    val content: String
)

@Serializable
data class OpenAIResponse(
    val choices: List<Choice>
)

@Serializable
data class Choice(
    val message: Message
)

// New structured response models
@Serializable
data class CalculationResponse(
    val input: String = "",
    val highlights: List<InputHighlight> = emptyList(),
    val formula: String = "",
    val variables: List<Variable> = emptyList(),
    val results: List<ResultItem> = emptyList(),
    val explanation: String = ""
)

@Serializable
data class InputHighlight(
    val label: String = "",
    val value: String = "",
    val type: String = "" // "amount", "rate", "time", etc.
)

@Serializable
data class Variable(
    val name: String = "",
    val value: String = "",
    val unit: String = "",
    val icon: String = "" // "chart", "percent", "calendar", etc.
)

@Serializable
data class ResultItem(
    val label: String = "",
    val value: String = "",
    val unit: String = "",
    val icon: String = "" // "chart", "arrow", etc.
)

