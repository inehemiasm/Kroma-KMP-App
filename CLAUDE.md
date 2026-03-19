# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Kroma is a Kotlin Multiplatform (KMP) interactive dress-up game. It uses Compose Multiplatform for a shared UI and standard KMP structure.

## Key Components

### Shared Components
1. **GameScreen** - Main interactive screen using a `Canvas` for the bear and clothing layers.
2. **ClothingItem** - Data model for apparel (Shirt, Hat, Shoes, etc.) with associated colors.
3. **GameViewModel** - Manages `GameState`, handling screen navigation, game modes (Click/Drag), and clothing selection.
4. **SoundManager** - Interface for platform-specific audio feedback.

### Interaction Model
- **Click Mode**: Tapping items in the shelf toggles them on/off the bear.
- **Drag Mode**: Items in the shelf require a **long-press** to pick up, allowing the list to scroll normally. Dragging onto the bear equips the item.

### Drawing Logic
- **drawBear**: Custom `DrawScope` function that renders the character.
- **drawClothing**: Unified rendering for both the bear and selection previews. Uses an `isPreview` flag to center offset items (like hats or shoes) within bounding boxes.

## Development Setup

### Common Commands
- `./gradlew build` - Build the project
- `./gradlew assembleDebug` - Build debug APK
- `./gradlew :app:installDebug` - Install to connected Android device

## Architecture
- **Pattern**: MVVM with `StateFlow` for reactive UI updates.
- **Location**: Core logic resides in `commonMain`. Platform-specific sound/UI entry points in `androidMain` and `iosMain`.
