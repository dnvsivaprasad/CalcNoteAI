package com.app.calcnoteai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import calcnoteai.composeapp.generated.resources.Res
import calcnoteai.composeapp.generated.resources.ic_send
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.calcnoteai.project.AiViewModel
import org.jetbrains.compose.resources.painterResource

@Composable
fun HomeScreen(viewModel: AiViewModel) {
    var prompt by remember { mutableStateOf(TextFieldValue("I invested 1 lakh in a bank with a 5% interest rate for 1 year term, how much will it grow?")) }
    var userMessage by remember { mutableStateOf("") }
    val result by viewModel.result.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Auto-scroll to bottom when new messages arrive
    LaunchedEffect(userMessage, result, isLoading) {
        if (userMessage.isNotEmpty() || result.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(Int.MAX_VALUE)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Chat history area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (userMessage.isEmpty() && result.isEmpty() && !isLoading) {
                // Empty state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Welcome to CalcNote AI",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Ask me anything about calculations",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // User message
                    if (userMessage.isNotEmpty()) {
                        item {
                            ChatBubble(
                                text = userMessage,
                                isUserMessage = true
                            )
                        }
                    }

                    // AI response
                    if (result.isNotEmpty()) {
                        item {
                            ChatBubble(
                                text = result,
                                isUserMessage = false
                            )
                        }
                    }

                    // Loading indicator
                    if (isLoading) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                LoadingIndicator()
                            }
                        }
                    }
                }
            }
        }

        // Input area with prompt field
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp),
                    placeholder = { Text("Ask something...") },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    maxLines = 1
                )

                IconButton(
                    onClick = {
                        if (prompt.text.isNotEmpty() && !isLoading) {
                            userMessage = prompt.text
                            viewModel.generateResponse(prompt.text)
                            prompt = TextFieldValue("")
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .padding(4.dp)
                        .background(
                            color = if (isLoading || prompt.text.isEmpty())
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else
                                MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    enabled = !isLoading && prompt.text.isNotEmpty()
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_send),
                        contentDescription = "Send",
                        tint = if (isLoading || prompt.text.isEmpty())
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f)
                        else
                            MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubble(text: String, isUserMessage: Boolean) {
    val bubbleColor = if (isUserMessage) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }

    val textColor = if (isUserMessage) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isUserMessage) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(if (isUserMessage) 0.85f else 0.85f)
                .padding(4.dp),
            shape = RoundedCornerShape(
                topStart = 12.dp,
                topEnd = 12.dp,
                bottomStart = if (isUserMessage) 12.dp else 0.dp,
                bottomEnd = if (isUserMessage) 0.dp else 12.dp
            ),
            colors = CardDefaults.cardColors(containerColor = bubbleColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            var displayedText by remember(text) { mutableStateOf("") }
            var animated by remember(text) { mutableStateOf(false) }

            LaunchedEffect(text) {
                if (!animated) {
                    displayedText = ""
                    for (char in text) {
                        displayedText += char
                        delay(10)
                    }
                    animated = true
                } else {
                    displayedText = text
                }
            }

            Text(
                text = displayedText,
                modifier = Modifier.padding(12.dp),
                color = textColor,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun LoadingIndicator() {
    Row(
        modifier = Modifier
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            var animate by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                animate = true
            }

            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(
                            alpha = if (animate) (index * 0.3f) else 0.3f
                        ),
                        shape = RoundedCornerShape(4.dp)
                    )
            )
        }
    }
}
