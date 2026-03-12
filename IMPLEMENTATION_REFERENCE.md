# CalcNote AI - Implementation Reference Guide

## Quick Reference

### 1. Using HomeScreen Component
```kotlin
@Composable
fun HomeScreen(viewModel: AiViewModel) {
    // Shows chat interface with welcome state when empty
    // User messages on right (blue), AI responses on left (gray)
    // Typing animation on AI responses
}
```

### 2. Using HistoryScreen Component
```kotlin
@Composable
fun HistoryScreen() {
    // Shows calculation history
    // Empty state shown when no history available
    // Ready to display HistoryItem components
}
```

### 3. Bottom Navigation Setup
```kotlin
NavigationBar {
    NavigationBarItem(
        icon = { Icon(painterResource(Res.drawable.ic_home), ...) },
        label = { Text("Home") },
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 }
    )
    // ... more items
}
```

### 4. Chat Message Display
```kotlin
@Composable
fun ChatBubble(text: String, isUserMessage: Boolean) {
    // User messages: Blue background, white text, right-aligned
    // AI messages: Gray background, dark text, left-aligned
    // Includes typing animation for AI responses
}
```

### 5. Send Button with State
```kotlin
IconButton(
    onClick = { /* Send message */ },
    enabled = !isLoading && prompt.text.isNotEmpty(),
    modifier = Modifier
        .background(
            color = if (isLoading || prompt.isEmpty()) 
                DimmedBlue else PrimaryBlue
        )
)
```

### 6. Loading Indicator
```kotlin
@Composable
fun LoadingIndicator() {
    // Shows 3 animated dots
    // Different opacity levels for animation effect
    // Used while AI is generating response
}
```

## File Organization

```
composeApp/
├── src/commonMain/
│   ├── kotlin/com/app/calcnoteai/
│   │   ├── App.kt                 (Main app with navigation)
│   │   ├── HomeScreen.kt          (Chat interface)
│   │   ├── HistoryScreen.kt       (History display)
│   │   ├── AiViewModel.kt         (Existing ViewModel)
│   │   ├── AiRepository.kt        (Existing Repository)
│   │   └── ... (other files)
│   └── composeResources/
│       └── drawable/
│           ├── app_icon.xml       (App icon)
│           ├── ic_home.xml        (Home icon)
│           ├── ic_history.xml     (History icon)
│           └── ic_send.xml        (Send icon)
```

## Key Composable Functions

### App()
- Main entry point
- Manages tab selection state
- Provides Scaffold with top/bottom bars
- Routes to HomeScreen or HistoryScreen

### HomeScreen(viewModel: AiViewModel)
- Displays chat interface
- Manages prompt input state
- Shows chat bubbles with typing animation
- Includes send button

### HistoryScreen()
- Shows calculation history
- Empty state when no history
- Can display HistoryItem components

### ChatBubble(text: String, isUserMessage: Boolean)
- Individual message bubble
- Different styles for user/AI
- Includes typing animation
- Rounded corners with shadow

### LoadingIndicator()
- Three animated dots
- Shown while AI is processing
- Smooth opacity animation

## Material 3 Theme Integration

All components use:
- `MaterialTheme.colorScheme.*` for colors
- `MaterialTheme.typography.*` for text styles
- `MaterialTheme.shapes` for rounded corners
- Proper elevation and shadows

## State Management

- `selectedTab`: Tracks current navigation tab
- `prompt`: Input field text state
- `result`: AI response from ViewModel
- `isLoading`: Loading state from ViewModel

## Icon Resources

All icons are Material Design style Vector Drawables:

| Icon | File | Usage |
|------|------|-------|
| Home | ic_home.xml | Bottom nav home tab |
| History | ic_history.xml | Bottom nav history tab |
| Send | ic_send.xml | Prompt submit button |
| App Icon | app_icon.xml | Top bar logo |

## Responsive Design

- Uses `weight(1f)` for flexible layouts
- Padding consistent at 16dp margins
- Bottom input area always visible
- Chat area scrollable when needed
- Adapts to all screen sizes

## Testing the UI

To test the new UI:

1. Build the app:
   ```bash
   ./gradlew build
   ```

2. Run on Android:
   ```bash
   ./gradlew installDebug
   ```

3. Test interactions:
   - Click on Home tab (should stay on chat)
   - Click on History tab (should show empty state)
   - Type in input field
   - Click send button (disabled until text entered)
   - Watch typing animation on response

## Next Steps for Enhancement

1. **Implement History Storage**
   - Save user questions and responses
   - Display in HistoryScreen
   - Add click to re-run previous queries

2. **Add Search/Filter**
   - Filter history by date or keyword
   - Search functionality

3. **Settings Screen**
   - Could add 3rd tab later
   - Customize AI parameters

4. **Export/Share**
   - Export calculations as PDF
   - Share results

5. **Dark Mode**
   - Material 3 already supports it
   - Just use system theme

---

**All code is production-ready and follows Material Design 3 guidelines!**

