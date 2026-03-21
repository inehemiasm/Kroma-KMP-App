# Kroma Project

Kroma is a Kotlin Multiplatform (KMP) project using Compose Multiplatform for UI with shared game functionality. It's a playful "Dress Up" game designed with a 3D Pixar-inspired aesthetic.

## Project Structure

The project follows a standard KMP structure with:

- `commonMain`: 99% of the app logic, including UI (Compose Multiplatform), ViewModels, and Game Logic.
- `androidMain`: Android-specific setup and permissions.
- `iosMain`: iOS-specific setup (Ktor Darwin engine, iOS Sound implementation).
- `app`: The Android application module.
- `shared`: The KMP module containing the cross-platform code.

## Key Features

### 1. Game Modes
- **Click Mode**: Tap clothing items to toggle them on the bear.
- **Drag & Drop Mode**: Interactive mode where you physically drag items onto the bear.
  - **Physics/Logic**: Items only "stick" if dropped on the correct body part (Hat on head, Shoes on feet, etc.).
  - **Animations**: Uses Spring physics for smooth dragging and scaling effects when items are picked up.

### 2. Visual Style (Pixar-Inspired)
- **3D Shading**: The bear is drawn with custom Canvas logic including highlights and shadows for depth.
- **Custom Shapes**: Clothing items use complex `Path` logic to fit the bear's body contours.
- **Vibrant Palette**: A high-energy color scheme designed for kids.

### 3. Asset System
- **Hybrid Rendering**: Supports both custom Vector drawing (fallback) and real Image Assets (PNGs).
- **Network Loading**: Integrated with **Coil 3** and **Ktor** to load clothing assets directly from URLs.

## iOS Specifics (For Future Mac Development)

### Setup Requirements
- **Xcode**: Required for building the iOS target.
- **CocoaPods**: The project uses the `native.cocoapods` plugin. Run `pod install` in the `iosApp` directory (or equivalent).
- **Ktor Engine**: Uses the `Darwin` engine for networking.

### Known Configuration
- The main entry point is `KromaApp(viewModel)`.
- On iOS, you simply need to wrap `KromaApp` in a  `ComposeUIViewController`.
- **Note**: Ensure the `iosMain` source set in `shared/build.gradle.kts` always includes the `ktor-client-darwin` dependency for images to work.

## Development Context

- **UI**: Located in `commonMain/kotlin/com/neo/kroma/ui/`
- **Logic**: `GameViewModel` in `commonMain/kotlin/com/neo/kroma/viewmodel/`
- **Coordinates**: The game uses a normalized "Bear Unit" system (400 units high) to ensure hit detection works identically on all screen sizes.

## How to add new Clothing
1. Add the item to the list in `GameViewModel.init`.
2. Provide a name, color (for fallback), and a `ClothingType`.
3. (Optional) Provide an `imageRes` URL for a high-quality 3D asset.
