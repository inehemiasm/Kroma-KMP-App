# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Kroma is a Kotlin Multiplatform (KMP) interactive dress-up game using Compose Multiplatform. It features a playful "Dress Up" game with a 3D Pixar-inspired aesthetic.

## Project Structure

- `commonMain`: Shared game logic, UI (Compose Multiplatform), ViewModels
- `androidMain`: Android-specific setup, permissions, sound implementation
- `iosMain`: iOS-specific setup, Ktor Darwin engine, iOS Sound implementation
- `app`: Android application module
- `shared`: KMP module containing cross-platform code

## Key Components

### Shared Components
1. **GameScreen** (`commonMain/kotlin/com/neo/kroma/ui/GameScreen.kt`)
   - Main interactive screen using `Canvas` for bear and clothing layers
   - Contains `drawBear()` and `drawClothing()` functions

2. **GameViewModel** (`commonMain/kotlin/com/neo/kroma/viewmodel/GameViewModel.kt`)
   - Manages `GameState` with `StateFlow`
   - Handles screen navigation, game modes, clothing selection
   - Key methods:
     - `toggleClothingItem()` - Click mode: toggles items on/off
     - `dropClothingItem()` - Drag mode: validates drop location
     - `initializeClothingItems()` - Sets up clothing list

3. **ClothingItem/ClothingType** (`commonMain/kotlin/com/neo/kroma/ui/ClothingItem.kt`)
   - `ClothingType` enum: SHIRT, JACKET, PANTS, HAT, SHOES
   - `ClothingItem` data class: id, name, color (Int), type

4. **SoundManager** - Interface for platform-specific audio feedback

### UI Flow
- **StartScreen**: Initial screen with mode selection (Click/Drag)
- **GameScreen**: Main dress-up gameplay

## Game Modes

| Mode | Behavior |
|------|----------|
| **Click Mode** | Tap clothing items in shelf to toggle them on/off the bear |
| **Drag Mode** | Long-press to pick up, drag onto bear. Uses spring animations for scale/position |

### Drag Mode Details
- **Long-press required**: Allows shelf to scroll normally without dragging
- **Snap physics**: Spring animation for drag scale (1.0 → 1.2x)
- **Drop validation**: Items only "stick" when dropped on correct body part:
  - HAT: `normalizedY < -20f`
  - SHIRT/JACKET: `normalizedY in -40f..100f`
  - PANTS: `normalizedY in 60f..160f`
  - SHOES: `normalizedY > 120f`

## Drawing System

### Bear Rendering (`drawBear`)
- Uses `DrawScope` with custom shapes
- **Coordinates**: Normalized "Bear Unit" system (400 units high) for consistent rendering across screen sizes
- **Visual elements**:
  - Ears, body, head, arms, feet using ovals and circles
  - Face highlights for 3D effect
  - Eye catchlights for depth

### Clothing Rendering (`drawClothing`)
- **Parameters**: `type`, `color`, `centerX`, `centerY`, `scale`, `isPreview`
- **Preview centering**: When `isPreview=true`, offsets items to center within bounding box:
  - HAT: `centerY + 100f * scale`
  - SHOES: `centerY - 140f * scale`
  - PANTS: `centerY - 100f * scale`
- Uses `Path` with custom contours for each clothing type
- Stroke outlines in black for definition

## State Management

### GameState
```kotlin
data class GameState(
    val currentScreen: Screen = Screen.START,
    val gameMode: GameMode = GameMode.CLICK,
    val selectedTool: Tool = Tool.BRUSH,
    val selectedColor: Int = 0xFF000000.toInt(),
    val clothingItems: List<ClothingItem> = emptyList(),
    val selectedClothingItems: Map<ClothingType, Int> = emptyMap()
)
```

### Enums
- **Screen**: START, GAME
- **GameMode**: CLICK, DRAG
- **Tool**: BRUSH, ERASER

## Development Setup

### Common Commands
- `./gradlew build` - Build the project
- `./gradlew assembleDebug` - Build debug APK
- `./gradlew :app:installDebug` - Install to connected Android device

### File Locations
- **UI**: `commonMain/kotlin/com/neo/kroma/ui/`
- **ViewModel**: `commonMain/kotlin/com/neo/kroma/viewmodel/`
- **Sound**: `commonMain/kotlin/com/neo/kroma/sound/`

## Adding New Clothing Items

1. Add item in `GameViewModel.init`:
   ```kotlin
   ClothingItem("id", "Name", 0xFFHEX.toInt(), ClothingType.TYPE)
   ```
2. Choose appropriate `ClothingType` (SHIRT, JACKET, PANTS, HAT, SHOES)
3. Ensure color is valid ARGB integer

## Known Configuration
- Coordinates use normalized system (400 bear units high)
- Drag overlays render at 1.2x scale with spring animation
- Preview mode scales down items to 0.45-0.5x
