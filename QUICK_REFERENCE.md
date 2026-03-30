# CalcNote AI - Quick Reference Guide

## 📋 Files at a Glance

```
📁 composeApp/src/commonMain/kotlin/
├── 📁 com/app/calcnoteai/
│   ├── ✅ ResponseModel.kt          → Data models (CalculationResponse, etc.)
│   ├── ✅ AiRepository.kt           → API calls & JSON parsing
│   ├── ✅ AiViewModel.kt            → State management
│   ├── ✅ HomeScreen.kt             → Chat-style UI display
│   ├── ✅ AiPromptScreen.kt         → Card-style UI display
│   └── ── [Other files unchanged]
│
└── 📁 org/calcnoteai/project/
    └── ✅ ResponseModel.kt          → Models are in this package

📄 Documentation Files Created:
├── REFACTORING_SUMMARY.md           → Complete change overview
├── COMPONENT_STRUCTURE.md           → Technical structure guide
├── IMPLEMENTATION_GUIDE.md          → Developer how-to guide
└── QUICK_REFERENCE.md              → This file
```

## 🔑 Key Classes & Functions

### ResponseModel.kt
```kotlin
data class CalculationResponse {
    val input: String
    val highlights: List<InputHighlight>
    val formula: String
    val variables: List<Variable>
    val results: List<ResultItem>
    val explanation: String
}

data class InputHighlight(label, value, type)
data class Variable(name, value, unit, icon)
data class ResultItem(label, value, unit, icon)
```

### AiRepository.kt
```kotlin
suspend fun getAiResponse(prompt: String): CalculationResponse
private fun parseHighlights(json): List<InputHighlight>
private fun parseVariables(json): List<Variable>
private fun parseResults(json): List<ResultItem>
```

### AiViewModel.kt
```kotlin
val result: StateFlow<CalculationResponse>
fun generateResponse(prompt: String)
```

### HomeScreen.kt
```kotlin
@Composable
fun HomeScreen(viewModel: AiViewModel)

@Composable
fun CalculationBubble(calculationResponse: CalculationResponse)
```

### AiPromptScreen.kt
```kotlin
@Composable
fun InputHighlightsCard(highlights: List<InputHighlight>)
@Composable
fun FormulaCard(formula: String)
@Composable
fun VariablesCard(variables: List<Variable>)
@Composable
fun ResultsCard(results: List<ResultItem>)
@Composable
fun ExplanationCard(explanation: String)
```

## 📊 Response Example

### Input
```
"I invested 1 lakh in a bank with a 5% interest rate for 1 year term, how much will it grow?"
```

### Parsed Response
```kotlin
CalculationResponse(
    input = "I invested 1 lakh in a bank with a 5% interest rate for 1 year term, how much will it grow?",
    
    highlights = listOf(
        InputHighlight("Amount/Principal", "1 lakh", "amount"),
        InputHighlight("Rate", "5%", "rate"),
        InputHighlight("Time", "1 year", "time")
    ),
    
    formula = "SI = (P × R × T) / 100",
    
    variables = listOf(
        Variable("Principal", "1,00,000", "₹", "chart"),
        Variable("Rate", "5", "%", "percent"),
        Variable("Time", "1", "year", "calendar")
    ),
    
    results = listOf(
        ResultItem("Interest Earned", "5,000", "₹", "chart"),
        ResultItem("Total After 1 Year", "1,05,000", "₹", "arrow")
    ),
    
    explanation = "Simple Interest is calculated using the formula SI = (P × R × T) / 100..."
)
```

## 🎨 UI Component Mapping

| Component | File | Display Type | Use Case |
|-----------|------|--------------|----------|
| InputHighlightsCard | AiPromptScreen | Card with badges | Show key inputs |
| FormulaCard | AiPromptScreen | Code block card | Display formula |
| VariablesCard | AiPromptScreen | List with icons | Show variables |
| ResultsCard | AiPromptScreen | Results table | Display results |
| ExplanationCard | AiPromptScreen | Text with animation | Step-by-step |
| CalculationBubble | HomeScreen | Structured bubble | Chat interface |
| ChatBubble | HomeScreen | Simple message | User input |

## 🔄 Data Flow Simplified

```
User Query
    ↓
viewModel.generateResponse(prompt)
    ↓
repository.getAiResponse(prompt)
    ↓
OpenAI API → JSON
    ↓
JSON Parsing
    ↓
CalculationResponse
    ↓
StateFlow Update
    ↓
UI Recomposition
```

## 💡 Common Tasks

### Display All Components (HomeScreen)
```kotlin
val result by viewModel.result.collectAsState()
if (result.explanation.isNotEmpty()) {
    CalculationBubble(result)  // All components in one bubble
}
```

### Display Individual Components (AiPromptScreen)
```kotlin
InputHighlightsCard(result.highlights)
FormulaCard(result.formula)
VariablesCard(result.variables)
ResultsCard(result.results)
ExplanationCard(result.explanation)
```

### Access Specific Data
```kotlin
// Get formula
val formula = result.formula

// Get first variable
val principal = result.variables.firstOrNull()

// Get all result values
val resultValues = result.results.map { it.value }

// Check if parsed successfully
val isValid = result.explanation.isNotEmpty()
```

### Add Custom Display
```kotlin
@Composable
fun MyCustomView(response: CalculationResponse) {
    Column {
        Text(response.formula)
        response.variables.forEach { v ->
            Text("${v.name}: ${v.value}")
        }
    }
}
```

## 🎨 Color Reference

| Purpose | Hex | Usage |
|---------|-----|-------|
| Primary | #2196F3 | Input, icons |
| Success | #4CAF50 | Formula |
| Warning | #F57C00 | Variables |
| Info | #1976D2 | Explanation |
| Accent | #00897B | Results |
| Light | #E3F2FD | Highlights |
| Subtle | #F3E5F5 | Icon backgrounds |

## 🎯 Icon Reference

| Icon | Type | Usage |
|------|------|-------|
| ✏️ | Edit | Input section |
| 🧮 | Calculator | Formula section |
| ✨ | Sparkle | Variables header |
| 📊 | Chart | Principal/Results |
| % | Percent | Rate variable |
| 📅 | Calendar | Time variable |
| 📊 | Chart | Results |
| ℹ️ | Info | Explanation |

## ⚙️ Configuration

### Animation Speed
```kotlin
// In HomeScreen ChatBubble
delay(10) // milliseconds per character

// In ExplanationCard
delay(5) // milliseconds per character
```

### API Settings
```kotlin
// In AiRepository
val model = "gpt-4o-mini"
val apiUrl = "https://api.openai.com/v1/chat/completions"
```

### Theme Colors
```kotlin
// In composables
Color(0xFF2196F3) // Hex color format
MaterialTheme.colorScheme.primary
MaterialTheme.colorScheme.onSurface
```

## 🐛 Quick Debugging

### Check Response Structure
```kotlin
Log.d("Response", "Formula: ${response.formula}")
Log.d("Response", "Variables: ${response.variables.size}")
Log.d("Response", "Results: ${response.results.size}")
```

### Verify StateFlow Updates
```kotlin
viewModel.result.collect {
    Log.d("StateFlow", "Updated: ${it.explanation.length} chars")
}
```

### Test Parsing
```kotlin
try {
    val response = repository.getAiResponse("test")
    Log.d("Parsing", "Success: ${response.formula}")
} catch (e: Exception) {
    Log.e("Parsing", "Error: ${e.message}")
}
```

## ✅ Checklist for Implementation

- [ ] Reviewed ResponseModel.kt changes
- [ ] Understood AiRepository parsing logic
- [ ] Updated ViewModel in your code
- [ ] Modified UI components
- [ ] Tested with sample input
- [ ] Customized colors/icons
- [ ] Tested error handling
- [ ] Built successfully
- [ ] Ready for production

## 🚀 Next Steps

1. **Build Project**: `./gradlew build`
2. **Test App**: Run on emulator/device
3. **Customize**: Modify colors, icons, animations
4. **Deploy**: Build release APK/IPA
5. **Monitor**: Check API usage and errors

## 📞 Troubleshooting

| Issue | Solution |
|-------|----------|
| Empty results | Check result.explanation is not empty |
| JSON parse error | Verify OpenAI response format |
| No animation | Check delay value and composition |
| Colors not showing | Clear build cache; rebuild |
| Slow performance | Reduce animation delays |

## 📚 Related Documents

- **REFACTORING_SUMMARY.md** - Detailed change log
- **COMPONENT_STRUCTURE.md** - Technical specifications
- **IMPLEMENTATION_GUIDE.md** - Full developer guide

## 🎓 Learn More

To understand the complete implementation:
1. Start with REFACTORING_SUMMARY.md
2. Review COMPONENT_STRUCTURE.md for models
3. Study IMPLEMENTATION_GUIDE.md for details
4. Examine actual code in the files

---

**Quick Reference Version**: 1.0
**Last Updated**: March 14, 2026
**Status**: Complete & Ready to Use ✅

