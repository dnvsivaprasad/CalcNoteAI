# CalcNote AI - Implementation Guide

## Quick Start for Developers

### Understanding the Architecture

The project has been refactored to support structured output with individual customizable components instead of plain text responses.

## File Modifications Overview

### 1. ResponseModel.kt ✅
**Location**: `/composeApp/src/commonMain/kotlin/org/calcnoteai/project/ResponseModel.kt`

**What Changed**:
- Added `CalculationResponse` data class
- Added `InputHighlight`, `Variable`, `ResultItem` data classes
- All models are serializable for JSON parsing

**Key Classes**:
```kotlin
// Main response container
CalculationResponse {
    input: String
    highlights: List<InputHighlight>
    formula: String
    variables: List<Variable>
    results: List<ResultItem>
    explanation: String
}

// Component models
InputHighlight { label, value, type }
Variable { name, value, unit, icon }
ResultItem { label, value, unit, icon }
```

### 2. AiRepository.kt ✅
**Location**: `/composeApp/src/commonMain/kotlin/com/app/calcnoteai/AiRepository.kt`

**What Changed**:
- Updated `getAiResponse()` return type from `String` to `CalculationResponse`
- Enhanced OpenAI prompt to request structured JSON output
- Added JSON parsing functions:
  - `parseHighlights()`
  - `parseVariables()`
  - `parseResults()`

**Key Method**:
```kotlin
suspend fun getAiResponse(prompt: String): CalculationResponse
```

**OpenAI Integration**:
- Model: `gpt-4o-mini`
- System role guides AI to return JSON
- User role passes the calculation query
- Response is parsed from JSON string to CalculationResponse object

### 3. AiViewModel.kt ✅
**Location**: `/composeApp/src/commonMain/kotlin/org/calcnoteai/project/AiViewModel.kt`

**What Changed**:
- `_result` StateFlow type changed from `String` to `CalculationResponse`
- Method signature remains the same: `generateResponse(prompt: String)`

**State Management**:
```kotlin
private val _result = MutableStateFlow<CalculationResponse>(CalculationResponse())
val result: StateFlow<CalculationResponse> = _result
```

### 4. HomeScreen.kt ✅
**Location**: `/composeApp/src/commonMain/kotlin/com/app/calcnoteai/HomeScreen.kt`

**What Changed**:
- Updated to consume `CalculationResponse` instead of `String`
- Modified `CalculationBubble()` to display structured components
- Updated state checks from `result.isEmpty()` to `result.explanation.isEmpty()`

**New Composables**:
- `CalculationBubble()`: Displays structured calculation with:
  - Formula section
  - Variables section
  - Results section
  - Explanation section (with typing animation)

### 5. AiPromptScreen.kt ✅
**Location**: `/composeApp/src/commonMain/kotlin/com/app/calcnoteai/AiPromptScreen.kt`

**What Changed**:
- Completely redesigned to show individual component cards
- Each section has its own card with styling
- Uses emoji icons for visual distinction

**New Composables**:
- `InputHighlightsCard()`: Shows key input values
- `FormulaCard()`: Displays mathematical formula
- `VariablesCard()`: Lists all variables with icons
- `ResultsCard()`: Shows final results
- `ExplanationCard()`: Detailed explanation with animation

## How to Use These Components

### In HomeScreen (Chat View)
```kotlin
val result by viewModel.result.collectAsState()

// Display AI response
if (result.explanation.isNotEmpty()) {
    CalculationBubble(result)  // Displays all structured data
}
```

### In AiPromptScreen (Card View)
```kotlin
// Display individual components
InputHighlightsCard(result.highlights)
FormulaCard(result.formula)
VariablesCard(result.variables)
ResultsCard(result.results)
ExplanationCard(result.explanation)
```

### Creating Custom Displays
```kotlin
@Composable
fun CustomCalculationDisplay(response: CalculationResponse) {
    // Access individual components
    Text("Formula: ${response.formula}")
    response.variables.forEach { variable ->
        Text("${variable.name}: ${variable.value} ${variable.unit}")
    }
    response.results.forEach { result ->
        Text("${result.label}: ${result.value} ${result.unit}")
    }
}
```

## Data Flow Diagram

```
┌──────────────────┐
│   User Input     │
└────────┬─────────┘
         │
         ▼
┌──────────────────────────────┐
│  HomeScreen / AiPromptScreen │
│  (calls viewModel.generate)  │
└────────┬─────────────────────┘
         │
         ▼
┌──────────────────────┐
│    AiViewModel       │
│ (collectAsState)     │
└────────┬─────────────┘
         │
         ▼
┌──────────────────────────────┐
│    AiRepository              │
│ (getAiResponse)              │
└────────┬─────────────────────┘
         │
         ▼
┌──────────────────────────────┐
│    OpenAI API (gpt-4o-mini)  │
│    (Structured JSON request) │
└────────┬─────────────────────┘
         │
         ▼
┌──────────────────────────────┐
│  JSON Response               │
│  (Contains all components)   │
└────────┬─────────────────────┘
         │
         ▼
┌──────────────────────────────┐
│  Parse JSON                  │
│  (parseHighlights, etc.)     │
└────────┬─────────────────────┘
         │
         ▼
┌──────────────────────────────┐
│ CalculationResponse Object   │
└────────┬─────────────────────┘
         │
         ▼
┌──────────────────────────────┐
│  Update StateFlow            │
│  Trigger Recomposition       │
└────────┬─────────────────────┘
         │
         ▼
┌──────────────────────────────┐
│  UI Renders Components       │
│  - InputHighlightsCard       │
│  - FormulaCard               │
│  - VariablesCard             │
│  - ResultsCard               │
│  - ExplanationCard           │
└──────────────────────────────┘
```

## Key Concepts

### 1. Structured Response
Instead of:
```
"Simple Interest is calculated using SI = (P × R × T) / 100. 
With Principal of ₹1,00,000, Rate of 5%, and Time of 1 year, 
the interest is ₹5,000. Total amount is ₹1,05,000."
```

Now we get:
```kotlin
CalculationResponse(
    formula = "SI = (P × R × T) / 100",
    variables = [Principal, Rate, Time],
    results = [InterestEarned, Total],
    explanation = "Step-by-step breakdown..."
)
```

### 2. Type Safety
- No string manipulation needed
- Compile-time type checking
- Easy to validate and test

### 3. Customization
Each component can be:
- Displayed independently
- Styled differently
- Arranged in custom layouts
- Animated individually

### 4. Error Handling
- Graceful degradation if parsing fails
- Empty lists/strings for missing components
- Error messages displayed to user

## Testing the Changes

### Test Case 1: Simple Interest
```
Input: "I invested 1 lakh in a bank with a 5% interest rate for 1 year"
Expected:
- Formula: SI = (P × R × T) / 100
- Variables: P=100000, R=5, T=1
- Results: SI=5000, Total=105000
```

### Test Case 2: Compound Interest
```
Input: "Calculate compound interest on ₹50,000 at 8% for 2 years"
Expected:
- Formula: A = P(1 + R/100)^T
- Variables: P=50000, R=8, T=2
- Results: CI=8320, A=58320
```

### Test Case 3: Error Handling
```
Input: "Invalid query with no numbers"
Expected:
- Error message displayed
- Graceful failure without app crash
```

## Customization Examples

### Example 1: Dark Mode
```kotlin
val cardColor = if (isDarkMode) 
    Color.DarkGray else Color.White
val textColor = if (isDarkMode) 
    Color.White else Color.Black
```

### Example 2: Custom Icons
```kotlin
val icon = when (variable.icon) {
    "chart" -> Icons.Filled.BarChart
    "percent" -> Icons.Filled.Percent
    "calendar" -> Icons.Filled.DateRange
    else -> Icons.Filled.Info
}
```

### Example 3: Different Layout
```kotlin
@Composable
fun MinimalCalculationDisplay(response: CalculationResponse) {
    Column {
        Text(response.formula, style = Typography.headlineSmall)
        Text(response.results.first().value, style = Typography.titleLarge)
    }
}
```

## Debugging Tips

### Check Response Structure
```kotlin
Log.d("CalculationResponse", "Formula: ${response.formula}")
Log.d("Variables", "Count: ${response.variables.size}")
Log.d("Results", "Count: ${response.results.size}")
```

### Verify JSON Parsing
```kotlin
try {
    val json = Json.parseToJsonElement(content).jsonObject
    Log.d("JSON", "Parsed successfully: ${json.keys}")
} catch (e: Exception) {
    Log.e("JSONError", "Failed: ${e.message}")
}
```

### Monitor StateFlow Updates
```kotlin
viewModel.result.collect { response ->
    Log.d("Result", "Updated: ${response.explanation.length} chars")
}
```

## Performance Optimization

1. **Lazy Loading**: Use `LazyColumn` for large histories
2. **State Optimization**: Only recompose changed components
3. **Animation Tuning**: Adjust delay values for performance
4. **Memory Management**: Clear old data from state when appropriate

## Future Enhancements

1. **Caching**: Store parsed responses for common queries
2. **Offline Support**: Fallback responses when offline
3. **Multi-step Calculations**: Support sequential calculations
4. **Export Options**: Save/export results as PDF/image
5. **Advanced Charts**: Visualize calculation progression
6. **Voice Input**: Speech-to-text for queries
7. **Multi-language**: Support different languages in responses

## Troubleshooting

### Issue: Blank Results
**Solution**: Check if `result.explanation` is empty; increase API timeout

### Issue: JSON Parse Error
**Solution**: Verify OpenAI response format; check system prompt

### Issue: Styling Issues
**Solution**: Clear compose build cache; rebuild project

### Issue: Animation Jerky
**Solution**: Reduce delay duration; check device performance

---

## Summary of Benefits

✅ Individual component customization
✅ Type-safe data structures
✅ Better error handling
✅ Improved user experience
✅ Scalable architecture
✅ Easy to test and debug
✅ Future-proof design

**Last Updated**: March 14, 2026
**Version**: 1.0

