# CalcNote AI - Architecture & Visual Diagrams

## 📐 System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        CalcNote AI App                      │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌──────────────────────┐      ┌──────────────────────┐    │
│  │   HomeScreen         │      │  AiPromptScreen      │    │
│  │   (Chat View)        │      │  (Card View)         │    │
│  ├──────────────────────┤      ├──────────────────────┤    │
│  │ ─ ChatBubble         │      │ ─ InputHighlightsCard│    │
│  │ ─ CalculationBubble  │      │ ─ FormulaCard        │    │
│  │ ─ LoadingIndicator   │      │ ─ VariablesCard      │    │
│  │                      │      │ ─ ResultsCard        │    │
│  │                      │      │ ─ ExplanationCard    │    │
│  └──────────┬───────────┘      └──────────┬───────────┘    │
│             │                             │                  │
│             └─────────────┬───────────────┘                  │
│                           │                                  │
│                    ┌──────▼───────┐                         │
│                    │  AiViewModel │                         │
│                    │              │                         │
│                    │  result:     │                         │
│                    │  StateFlow   │                         │
│                    └──────┬───────┘                         │
│                           │                                  │
│                    ┌──────▼──────────┐                      │
│                    │  AiRepository   │                      │
│                    │                 │                      │
│                    │ getAiResponse() │                      │
│                    │ parseHighlights │                      │
│                    │ parseVariables  │                      │
│                    │ parseResults    │                      │
│                    └──────┬──────────┘                      │
│                           │                                  │
│                  ┌────────▼────────┐                        │
│                  │  ResponseModel  │                        │
│                  │                 │                        │
│                  │ CalculationResponse                      │
│                  │ InputHighlight                           │
│                  │ Variable                                 │
│                  │ ResultItem                               │
│                  └─────────────────┘                        │
│                           │                                  │
│                           │ JSON Parsing                     │
│                           │                                  │
│                    ┌──────▼────────┐                        │
│                    │  OpenAI API   │                        │
│                    │  gpt-4o-mini  │                        │
│                    └───────────────┘                        │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

## 🔄 Response Processing Flow

```
┌──────────────────────────────────────────────────────────────────┐
│                    USER SUBMITS CALCULATION                      │
└────────────────────────┬─────────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────────┐
│  viewModel.generateResponse(prompt: String)                      │
│  - Set _isLoading = true                                         │
│  - Show "Generating..." state                                    │
└────────────────────────┬─────────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────────┐
│  repository.getAiResponse(prompt: String)                        │
│  - Create OpenAI request with structured prompt                  │
│  - Call OpenAI API with gpt-4o-mini model                        │
└────────────────────────┬─────────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────────┐
│  OPENAI API RESPONSE                                             │
│  {                                                               │
│    "choices": [{                                                 │
│      "message": {                                                │
│        "content": "{JSON_RESPONSE}"  ← Contains all components   │
│      }                                                            │
│    }]                                                             │
│  }                                                               │
└────────────────────────┬─────────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────────┐
│  JSON PARSING STAGE                                              │
│                                                                   │
│  1. Extract raw JSON string from OpenAI response                 │
│  2. Parse JSON element                                           │
│  3. Create CalculationResponse object                            │
│     ├─ input = json["input"]                                     │
│     ├─ highlights = parseHighlights(json)                        │
│     ├─ formula = json["formula"]                                 │
│     ├─ variables = parseVariables(json)                          │
│     ├─ results = parseResults(json)                              │
│     └─ explanation = json["explanation"]                         │
│                                                                   │
└────────────────────────┬─────────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────────┐
│  CalculationResponse Object Created Successfully                 │
│                                                                   │
│  CalculationResponse(                                            │
│    input = "I invested 1 lakh...",                               │
│    highlights = [3 InputHighlight objects],                      │
│    formula = "SI = (P × R × T) / 100",                           │
│    variables = [3 Variable objects],                             │
│    results = [2 ResultItem objects],                             │
│    explanation = "Step-by-step breakdown..."                     │
│  )                                                               │
│                                                                   │
└────────────────────────┬─────────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────────┐
│  Update StateFlow in ViewModel                                   │
│  _result.value = calculationResponse                             │
│  _isLoading.value = false                                        │
└────────────────────────┬─────────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────────┐
│  UI Recomposition Triggered                                      │
│                                                                   │
│  HomeScreen Path:                  AiPromptScreen Path:         │
│  ├─ ChatBubble (user input)        ├─ InputHighlightsCard       │
│  └─ CalculationBubble              ├─ FormulaCard               │
│      ├─ Formula section            ├─ VariablesCard             │
│      ├─ Variables section          ├─ ResultsCard               │
│      ├─ Results section            └─ ExplanationCard           │
│      └─ Explanation (animated)                                   │
│                                                                   │
└──────────────────────────────────────────────────────────────────┘
```

## 🏗️ Component Hierarchy

```
HomeScreen
├── Box (Chat Area)
│   └── LazyColumn
│       ├── ChatBubble (user message)
│       ├── CalculationBubble
│       │   ├── Card
│       │   └── Column
│       │       ├── Formula Section
│       │       │   ├── Text "Formula:"
│       │       │   └── Text (formula content)
│       │       ├── Variables Section
│       │       │   ├── Text "Variables:"
│       │       │   └── Column (for each variable)
│       │       │       └── Row
│       │       │           ├── Variable name
│       │       │           └── Value + unit
│       │       ├── Results Section
│       │       │   ├── Text "Results:"
│       │       │   └── Column (for each result)
│       │       │       └── Row
│       │       │           ├── Result label
│       │       │           └── Value + unit
│       │       └── Explanation Section
│       │           ├── Text "Explanation:"
│       │           └── Animated typing text
│       └── LoadingIndicator
└── Input Card
    └── Row
        ├── OutlinedTextField (user input)
        └── IconButton (send)

AiPromptScreen
├── Column (Main)
│   ├── TextField (user input)
│   ├── Button (Generate)
│   ├── InputHighlightsCard
│   │   └── Column
│   │       ├── Row (Icon + Title)
│   │       └── Highlights display
│   ├── FormulaCard
│   │   └── Column
│   │       ├── Row (Icon + Title)
│   │       └── Formula text
│   ├── VariablesCard
│   │   └── Column
│   │       ├── Row (Icon + Title)
│   │       └── Variables list
│   │           └── Variable rows
│   ├── ResultsCard
│   │   └── Column
│   │       ├── Row (Icon + Title)
│   │       └── Results list
│   │           └── Result rows
│   └── ExplanationCard
│       └── Column
│           ├── Row (Icon + Title)
│           └── Animated explanation
```

## 📊 Data Structure Visualization

```
CalculationResponse
│
├─► input (String)
│   └─ "I invested 1 lakh in a bank with a 5% interest rate..."
│
├─► highlights (List<InputHighlight>)
│   ├─► [0] InputHighlight
│   │   ├─ label = "Amount/Principal"
│   │   ├─ value = "1 lakh"
│   │   └─ type = "amount"
│   │
│   ├─► [1] InputHighlight
│   │   ├─ label = "Rate"
│   │   ├─ value = "5%"
│   │   └─ type = "rate"
│   │
│   └─► [2] InputHighlight
│       ├─ label = "Time"
│       ├─ value = "1 year"
│       └─ type = "time"
│
├─► formula (String)
│   └─ "SI = (P × R × T) / 100"
│
├─► variables (List<Variable>)
│   ├─► [0] Variable
│   │   ├─ name = "Principal"
│   │   ├─ value = "1,00,000"
│   │   ├─ unit = "₹"
│   │   └─ icon = "chart"
│   │
│   ├─► [1] Variable
│   │   ├─ name = "Rate"
│   │   ├─ value = "5"
│   │   ├─ unit = "%"
│   │   └─ icon = "percent"
│   │
│   └─► [2] Variable
│       ├─ name = "Time"
│       ├─ value = "1"
│       ├─ unit = "year"
│       └─ icon = "calendar"
│
├─► results (List<ResultItem>)
│   ├─► [0] ResultItem
│   │   ├─ label = "Interest Earned"
│   │   ├─ value = "5,000"
│   │   ├─ unit = "₹"
│   │   └─ icon = "chart"
│   │
│   └─► [1] ResultItem
│       ├─ label = "Total After 1 Year"
│       ├─ value = "1,05,000"
│       ├─ unit = "₹"
│       └─ icon = "arrow"
│
└─► explanation (String)
    └─ "Simple Interest is calculated using the formula SI = (P × R × T) / 100..."
```

## 🎨 UI Layout Grid

### HomeScreen
```
┌─────────────────────────────────┐
│  ↑↑↑ Status Bar ↑↑↑             │
├─────────────────────────────────┤
│  ↑↑↑ Top App Bar ↑↑↑             │
├─────────────────────────────────┤
│                                 │
│                                 │
│    User Message (Right)         │
│    ┌─────────────────────────┐  │
│    │ I invested 1 lakh...    │  │
│    └─────────────────────────┘  │
│                                 │
│    AI Response (Left)           │
│    ┌─────────────────────────┐  │
│    │ Formula: SI = ...       │  │
│    │ Variables: ...          │  │
│    │ Results: ...            │  │
│    │ Explanation: ...        │  │
│    └─────────────────────────┘  │
│                                 │
│                                 │
├─────────────────────────────────┤
│  ┌─────────────────────────────┐│
│  │ [Input field] [Send Button] ││
│  └─────────────────────────────┘│
├─────────────────────────────────┤
│  ↓↓↓ Bottom Navigation ↓↓↓        │
└─────────────────────────────────┘
```

### AiPromptScreen
```
┌─────────────────────────────────┐
│  ↑↑↑ Status Bar ↑↑↑             │
├─────────────────────────────────┤
│  ↑↑↑ Top App Bar ↑↑↑             │
├─────────────────────────────────┤
│                                 │
│  ┌─────────────────────────────┐│
│  │ [Input Field]               ││
│  │ [Generate Button]           ││
│  └─────────────────────────────┘│
│                                 │
│  ┌─────────────────────────────┐│
│  │ ✏️ Input                    ││
│  │ Amount: [1 lakh]            ││
│  │ Rate: [5%]                  ││
│  │ Time: [1 year]              ││
│  └─────────────────────────────┘│
│                                 │
│  ┌─────────────────────────────┐│
│  │ 🧮 Formula                  ││
│  │ SI = (P × R × T) / 100      ││
│  └─────────────────────────────┘│
│                                 │
│  ┌─────────────────────────────┐│
│  │ ✨ Variables                ││
│  │ 📊 Principal  1,00,000 ₹    ││
│  │ % Rate        5%            ││
│  │ 📅 Time       1 year        ││
│  └─────────────────────────────┘│
│                                 │
│  ┌─────────────────────────────┐│
│  │ 📊 Result                   ││
│  │ Interest Earned   5,000 ₹   ││
│  │ Total: 1,05,000 ₹           ││
│  └─────────────────────────────┘│
│                                 │
│  ┌─────────────────────────────┐│
│  │ ℹ️ Explanation              ││
│  │ Simple Interest is calc...  ││
│  └─────────────────────────────┘│
│                                 │
└─────────────────────────────────┘
```

## 🔀 State Management Flow

```
Initial State
│
├─ _result = CalculationResponse() [empty]
├─ _isLoading = false
│
▼
User clicks Generate
│
├─ _isLoading = true ──► UI shows "Generating..."
├─ Call getAiResponse()
│
▼
API Response Received
│
├─ Parse JSON
├─ Create CalculationResponse with all data
├─ _result = newCalculationResponse
├─ _isLoading = false
│
▼
StateFlow Emits Changes
│
├─ UI collects new state
├─ Recomposition triggered
│
▼
Final Display
│
├─ All components rendered
├─ Animations start (typing effect)
└─ User sees complete results
```

## 🌊 Composition Recomposition Path

```
result StateFlow Update
│
▼
HomeScreen/AiPromptScreen @Composable receives new CalculationResponse
│
├─ Recomposition triggered
│
▼
Component Logic Evaluates
│
├─ if (result.explanation.isNotEmpty()) → Show components
├─ if (isLoading) → Show loading state
├─ else → Show empty state
│
▼
Child Composables Recompose
│
├─ InputHighlightsCard
├─ FormulaCard
├─ VariablesCard
├─ ResultsCard
└─ ExplanationCard
│
▼
LaunchedEffect Triggers
│
├─ Typing animation starts
├─ Character-by-character display
└─ delay(10ms) between characters
│
▼
Final UI Rendered
│
├─ All components visible
├─ Animations running
└─ User interacts with results
```

## 📈 Performance Considerations

```
Network/API Performance
├─ OpenAI API call: ~500-2000ms
├─ JSON parsing: <10ms
└─ StateFlow update: <1ms

UI Rendering
├─ Initial composition: ~100ms
├─ Recomposition: ~50ms
└─ Typing animation: 10ms × character count

Memory Usage
├─ CalculationResponse object: ~1-2KB
├─ StateFlow state: ~2KB
├─ Chat history (LazyColumn): Scrolled off memory
└─ Total per calculation: ~5KB

Optimization Points
├─ Lazy loading of chat history
├─ Animation delay tuning
├─ JSON parsing error handling
└─ Memory cleanup on navigation
```

---

**Architecture Version**: 1.0
**Created**: March 14, 2026
**Status**: Complete ✅

