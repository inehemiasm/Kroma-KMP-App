# Kroma Implementation Notes

## Visual Enhancements Implementation Plan

This document tracks implementation of visual enhancements based on reference screenshots.

---

## Feature 1: Lottie Animations (POP! effects, confetti, celebration)

**Status**: ✅ IN PROGRESS

**Purpose**: Add animated visual feedback for game events
- **POP!** effect when clothing is equipped
- **Confetti** on level completion
- **Star animations** for success states

### Files Created:
- ✅ `commonMain/kotlin/com/neo/kroma/ui/components/PopUpAnimation.kt` - POP! animation component
- ✅ `commonMain/kotlin/com/neo/kroma/ui/components/LevelCompleteOverlay.kt` - Level complete with confetti

### Dependencies:
```kotlin
// shared/build.gradle.kts
implementation("com.airbnb.android:lottie-compose:6.4.0")
```
**Status**: ✅ Added to `gradle/libs.versions.toml` and `shared/build.gradle.kts`

---

## Feature 2: Masked Drawing (Constrained Coloring)

**Purpose**: Allow coloring only within outlined regions (like the second panel in reference)

### Approach:
1. Create a bear outline path that serves as a clipping mask
2. Implement brush-based drawing that respects the mask
3. Add color selection UI

### Files to create:
- `commonMain/kotlin/com/neo/kroma/ui/ColoringMask.kt` - Mask path generation
- `commonMain/kotlin/com/neo/kroma/ui/BrushDrawingCanvas.kt` - Masked drawing implementation
- Update `GameScreen.kt` - Integrate coloring mode

### Key techniques:
- Use `drawScope.drawPath()` with clipping region
- Track "colored regions" as a state map
- Brush interaction that only colors within mask bounds

---

## Feature 3: Level Complete Overlay

**Status**: ✅ BASIC IMPLEMENTATION

**Purpose**: Show completion state with stars, confetti, and progress

### Files Created:
- ✅ `commonMain/kotlin/com/neo/kroma/ui/components/LevelCompleteOverlay.kt`

### UI Elements:
- ✅ Animated stars appearing one by one
- ✅ "Level Complete!" text with bounce animation
- ✅ Progress mini-map placeholder
- ✅ Gold coin counter
- ✅ "Done" button with spring animation

---

## Feature 4: Enhanced UI Elements

### Files to create:
- `commonMain/kotlin/com/neo/kroma/ui/components/GoldCounter.kt` - Animated gold display
- `commonMain/kotlin/com/neo/kroma/ui/components/ToolIconButtons.kt` - Better tool icons
- `commonMain/kotlin/com/neo/kroma/ui/GameHeader.kt` - Updated header with gold counter

---

## Implementation Order:

- [x] 1. Setup Lottie dependency – DONE
- [x] 2. EquippedPopup (POP! effect) – DONE
- [x] 3. LevelCompleteOverlay – DONE (basic)
- [ ] 4. Integrate animations into GameScreen
- [ ] 5. Masked Drawing implementation
- [ ] 6. Gold counter & tool icons
- [ ] 7. Test and refine

---

## Next Steps:

1. **Update Task #1 status** - Add Lottie dependency and create basic animation support (DONE)
2. **Create Task #2** - Integrate animations into GameScreen
3. **Create Task #3** - Implement Masked Drawing
4. **Create Task #4** - Add Gold counter and UI polish

---

## Reference Images:
- Location: `C:\Users\nehem\Downloads\Gemini_Generated_Image_sdniyesdniyesdni.png`
- Key visual cues from image:
  - Panel 1: Main canvas with bear outline, clothing shelf, color palette
  - Panel 2: Coloring in action with masked drawing effect
  - Panel 3: Equipped items with POP! animations
  - Panel 4: Level complete with stars, confetti, progress

---

## Code Integration Notes:

### PopUpAnimation Usage:
```kotlin
// In GameScreen when clothing is equipped
PopUpAnimation(
    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
    onComplete = { /* cleanup */ }
)
```

### LevelCompleteOverlay Usage:
```kotlin
// Show when level completion conditions are met
LevelCompleteOverlay(
    onComplete = { viewModel.completeLevel() }
)
```

### GameHeader Updates:
- Add gold counter showing current coins
- Display level progress
- Enhanced tool icon buttons with Material Icons
