package com.app.calcnoteai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.calcnoteai.project.AiViewModel
import org.calcnoteai.project.InputHighlight
import org.calcnoteai.project.ResultItem
import org.calcnoteai.project.Variable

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
            label = { Text("Enter your calculation query") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (!isLoading) {
                    viewModel.generateResponse(prompt)
                }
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

        // Display structured results
        if (result.explanation.isNotEmpty() && !isLoading) {
            // Input highlights card
            if (result.highlights.isNotEmpty()) {
                InputHighlightsCard(result.highlights)
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Formula card
            if (result.formula.isNotEmpty()) {
                FormulaCard(result.formula)
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Variables card
            if (result.variables.isNotEmpty()) {
                VariablesCard(result.variables)
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Results card
            if (result.results.isNotEmpty()) {
                ResultsCard(result.results)
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Explanation card
            if (result.explanation.isNotEmpty()) {
                ExplanationCard(result.explanation)
            }
        } else if (isLoading) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Text("Generating your calculation...", modifier = Modifier.padding(16.dp))
            }
        }
    }
}

@Composable
fun InputHighlightsCard(highlights: List<InputHighlight>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("✏️", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Input", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            highlights.forEach { highlight ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(highlight.label + ":", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        highlight.value,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .background(
                                Color(0xFFE3F2FD),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(4.dp, 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FormulaCard(formula: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🧮", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Formula", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(formula, fontSize = 14.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
        }
    }
}

@Composable
fun VariablesCard(variables: List<Variable>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("✨", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Variables", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            variables.forEach { variable ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icon placeholder - using emoji
                    Text(
                        when (variable.icon) {
                            "percent" -> "%"
                            "calendar" -> "📅"
                            else -> "📊"
                        },
                        fontSize = 24.sp,
                        modifier = Modifier
                            .background(
                                Color(0xFFF3E5F5),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp)
                            .width(40.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(variable.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                    
                    Text(variable.value, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(variable.unit, fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun ResultsCard(results: List<ResultItem>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📊", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Result", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            results.forEach { result ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(result.label, fontSize = 12.sp, color = Color.Gray)
                        Text(result.value, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Text(result.unit, fontSize = 14.sp, color = Color.Gray)
                }
                if (result != results.last()) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun ExplanationCard(explanation: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("ℹ️", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Explanation", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            var visibleText by remember { mutableStateOf("") }
            LaunchedEffect(explanation) {
                visibleText = ""
                for (char in explanation) {
                    visibleText += char
                    delay(10)
                }
            }
            
            Text(visibleText, fontSize = 13.sp)
        }
    }
}