package com.app.calcnoteai

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.calcnoteai.project.AiViewModel
import kotlin.text.iterator

@Composable
fun AiPromptScreen(viewModel: AiViewModel) {

    var prompt by remember { mutableStateOf("I invested 1 lakh in a bank with a 5% interest rate for 1 year term, how much will it grow?") }
    val result by viewModel.result.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()


    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        TextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text("Enter your prompt") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (isLoading.not())
                    viewModel.generateResponse(prompt)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                Text("Generating...")
            } else {
                Text("Generate")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (result.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                TypingText(result, Modifier.padding(16.dp))
            }
        }
    }
}

@Composable
fun TypingText(fullText: String,modifier: Modifier) {

    var visibleText by remember { mutableStateOf("") }

    LaunchedEffect(fullText) {
        visibleText = ""
        for (char in fullText) {
            visibleText += char
            delay(10)
        }
    }

    Text(text = visibleText, modifier = modifier)
}