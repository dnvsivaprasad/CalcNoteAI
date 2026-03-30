# CalcNote AI - Component Structure Guide

## New Structured Response Format

### CalculationResponse Model

```kotlin
data class CalculationResponse(
    val input: String = "",                    // Original user query
    val highlights: List<InputHighlight> = [], // Key input values
    val formula: String = "",                  // Mathematical formula
    val variables: List<Variable> = [],        // Calculation variables
    val results: List<ResultItem> = [],        // Final results
    val explanation: String = ""               // Detailed explanation
)
```

### Component Models

#### InputHighlight
```kotlin
data class InputHighlight(
    val label: String = "",      // "Amount", "Rate", "Time"
    val value: String = "",      // "1 lakh", "5%", "1 year"
    val type: String = ""        // "amount", "rate", "time"
)
```

#### Variable
```kotlin
data class Variable(
    val name: String = "",       // "Principal"
    val value: String = "",      // "1,00,000"
    val unit: String = "",       // "₹"
    val icon: String = ""        // "chart", "percent", "calendar"
)
```

#### ResultItem
```kotlin
data class ResultItem(
    val label: String = "",      // "Interest Earned"
    val value: String = "",      // "5,000"
    val unit: String = "",       // "₹"
    val icon: String = ""        // "chart", "arrow"
)
```

## JSON Request Format to OpenAI

```json
{
  "model": "gpt-4o-mini",
  "messages": [
    {
      "role": "system",
      "content": "You are a financial mathematics expert. Respond ONLY with valid JSON..."
    },
    {
      "role": "user",
      "content": "I invested 1 lakh in a bank with a 5% interest rate for 1 year..."
    }
  ]
}
```

## JSON Response Format from OpenAI

```json
{
  "input": "I invested 1 lakh in a bank with a 5% interest rate for 1 year term, how much will it grow?",
  "highlights": [
    {
      "label": "Amount/Principal",
      "value": "1 lakh",
      "type": "amount"
    },
    {
      "label": "Rate",
      "value": "5%",
      "type": "rate"
    },
    {
      "label": "Time",
      "value": "1 year",
      "type": "time"
    }
  ],
  "formula": "SI = (P × R × T) / 100",
  "variables": [
    {
      "name": "Principal",
      "value": "1,00,000",
      "unit": "₹",
      "icon": "chart"
    },
    {
      "name": "Rate",
      "value": "5",
      "unit": "%",
      "icon": "percent"
    },
    {
      "name": "Time",
      "value": "1",
      "unit": "year",
      "icon": "calendar"
    }
  ],
  "results": [
    {
      "label": "Interest Earned",
      "value": "5,000",
      "unit": "₹",
      "icon": "chart"
    },
    {
      "label": "Total After 1 Year",
      "value": "1,05,000",
      "unit": "₹",
      "icon": "arrow"
    }
  ],
  "explanation": "Simple Interest is calculated using the formula SI = (P × R × T) / 100. With Principal (P) of ₹1,00,000, Rate (R) of 5% per annum, and Time (T) of 1 year, the Simple Interest earned is ₹5,000. Therefore, the total amount after 1 year becomes ₹1,05,000."
}
```

## UI Component Mapping

### HomeScreen - Chat View
```
┌─────────────────────────────┐
│ User Bubble (Right-aligned) │
│ "I invested 1 lakh..."      │
└─────────────────────────────┘

┌─────────────────────────────┐
│ AI Response (Structured)    │
├─────────────────────────────┤
│ Formula:                    │
│ SI = (P × R × T) / 100     │
├─────────────────────────────┤
│ Variables:                  │
│ Principal:  1,00,000 ₹      │
│ Rate:       5%              │
│ Time:       1 year          │
├─────────────────────────────┤
│ Results:                    │
│ Interest Earned: 5,000 ₹    │
│ Total: 1,05,000 ₹           │
├─────────────────────────────┤
│ Explanation:                │
│ Simple Interest is calc...  │
└─────────────────────────────┘
```

### AiPromptScreen - Card View
```
┌──────────────────────────────┐
│ ✏️ Input                     │
│ Amount: [1 lakh]             │
│ Rate: [5%]                   │
│ Time: [1 year]               │
└──────────────────────────────┘

┌──────────────────────────────┐
│ 🧮 Formula                   │
│ SI = (P × R × T) / 100       │
└──────────────────────────────┘

┌──────────────────────────────┐
│ ✨ Variables                 │
│ 📊 Principal    1,00,000 ₹   │
│ %  Rate         5%           │
│ 📅 Time         1 year       │
└──────────────────────────────┘

┌──────────────────────────────┐
│ 📊 Result                    │
│ Interest Earned    5,000 ₹   │
│ Total After 1 Year 1,05,000 │
└──────────────────────────────┘

┌──────────────────────────────┐
│ ℹ️ Explanation               │
│ Simple Interest is calc...   │
└──────────────────────────────┘
```

## Calculation Examples

### Example 1: Simple Interest
**Input**: "I invested 1 lakh in a bank with a 5% interest rate for 1 year term"

**Response**:
- Formula: SI = (P × R × T) / 100
- Variables: P=100000, R=5, T=1
- Results: SI=5000, Total=105000

### Example 2: Compound Interest
**Input**: "Calculate compound interest on ₹50,000 at 8% for 2 years compounded annually"

**Expected Response**:
- Formula: A = P(1 + R/100)^T
- Variables: P=50000, R=8, T=2
- Results: CI=8320, A=58320

### Example 3: EMI Calculation
**Input**: "What's the EMI for a ₹10,00,000 loan at 8% interest for 20 years?"

**Expected Response**:
- Formula: EMI = [P × R × (1+R)^N] / [(1+R)^N - 1]
- Variables: P=1000000, R=0.667%, N=240
- Results: EMI=9327.25

## Icon Mapping

| Icon Type | Value | Display |
|-----------|-------|---------|
| Chart     | 📊    | For amounts and principal |
| Percent   | %     | For rates |
| Calendar  | 📅    | For time/duration |
| Formula   | 🧮    | For mathematical formulas |
| Edit      | ✏️    | For input |
| Sparkle   | ✨    | For variables |
| Info      | ℹ️    | For explanations |
| Arrow     | →     | For results/totals |

## Color Scheme

| Element | Color | Hex Code |
|---------|-------|----------|
| Primary | Blue | #2196F3 |
| Formula | Green | #4CAF50 |
| Variables | Orange | #F57C00 |
| Results | Teal | #00897B |
| Explanation | Dark Blue | #1976D2 |
| Highlights | Light Blue | #E3F2FD |
| Icons Background | Light Purple | #F3E5F5 |

## Parsing Logic

### Step 1: Get Response from OpenAI
```
OpenAI Response (raw text containing JSON)
```

### Step 2: Parse Main JSON
```kotlin
val json = Json.parseToJsonElement(content).jsonObject
```

### Step 3: Extract Sections
```kotlin
// Extract each field
CalculationResponse(
    input = json["input"]?.jsonPrimitive?.content,
    highlights = parseHighlights(json),
    formula = json["formula"]?.jsonPrimitive?.content,
    variables = parseVariables(json),
    results = parseResults(json),
    explanation = json["explanation"]?.jsonPrimitive?.content
)
```

### Step 4: Parse Arrays
```kotlin
// For highlights, variables, and results
json["highlights"]?.jsonArray.map { item ->
    item.jsonObject.let {
        InputHighlight(
            label = it["label"]?.jsonPrimitive?.content,
            value = it["value"]?.jsonPrimitive?.content,
            type = it["type"]?.jsonPrimitive?.content
        )
    }
}
```

## Error Handling

The parsing includes robust error handling:

```kotlin
try {
    // Parsing logic
} catch (e: Exception) {
    // Returns CalculationResponse with error explanation
    CalculationResponse(explanation = "Error parsing response: ${e.message}")
}
```

If any section fails to parse:
- Returns empty list/string for that section
- Other sections continue to display
- User still sees partial results rather than complete failure

## Performance Considerations

1. **Typing Animation**: 10ms per character in HomeScreen, 5ms in explanations
2. **JSON Parsing**: Lightweight with no heavy computations
3. **State Management**: Using StateFlow for efficient updates
4. **Lazy Column**: In HomeScreen for memory efficiency with chat history
5. **Coroutine Scope**: Proper cleanup and cancellation

## Future Customization Points

1. **Icon Selection**: Can be switched from emoji to proper Material Icons
2. **Color Scheme**: Easily customizable through Color constants
3. **Animation Speed**: Adjustable in LaunchedEffect blocks
4. **Card Styling**: Modify CardDefaults for different themes
5. **Font Styling**: Customize typography in Text elements
6. **Spacing**: Adjust dp values for padding and spacing

---

**Document Version**: 1.0
**Last Updated**: March 14, 2026

