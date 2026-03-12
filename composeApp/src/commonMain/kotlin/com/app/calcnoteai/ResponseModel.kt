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