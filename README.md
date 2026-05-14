# Matru-Sneh Health (ಮಾತೃ-ಸ್ನೇಹ)

A rural maternal healthcare assistant designed for pregnant women with low digital literacy and limited internet access. 

## Features
- **Offline First**: Entirely functional without an internet connection using Room DB.
- **Bilingual Support**: Essential English terms paired with simple Kannada translations.
- **Kick Counter**: A simple tap interface with a built-in 2-second debounce to prevent double-taps.
- **Nutrition Checklist**: A daily checklist of local superfoods (Ragi, Greens, Pulses) with progress saved locally.
- **Baby Growth Tracker**: Easy-to-understand weekly visual comparisons (e.g., "size of a banana").
- **Danger Signs Alert**: A high-contrast red warning system for emergency symptoms that prompts immediate action.
- **Check-ups & Vaccinations**: WorkManager-powered reminders that trigger local notifications even after the app is closed or device rebooted.
- **Reports**: A basic overview of recorded kicks and scheduled check-ups.

## Tech Stack
- Kotlin
- Jetpack Compose (Material 3)
- MVVM Architecture
- Room Database
- WorkManager
- Navigation Component

## Setup Instructions
1. Clone or download this repository.
2. Open Android Studio.
3. Select **Open an existing Android Studio project** and point to this folder (`MatruSnehHealth`).
4. Wait for Gradle to sync (this will download necessary Jetpack Compose and Room dependencies).
5. Select an Emulator (API 24+) or connect a physical device.
6. Click the **Run** button (green play icon) in Android Studio.

## Architecture Highlights
- **`data`**: Contains the Room Database setup, Entities (`KickEvent`, `NutritionLog`, `CheckupEvent`), DAOs, and the `HealthRepository`.
- **`viewmodel`**: `HealthViewModel` acts as the single source of truth for the UI, fetching from the repository via StateFlow.
- **`worker`**: `ReminderWorker` schedules robust offline notifications.
- **`ui`**: Contains the Material 3 Theme configuration and a centralized `Screens.kt` containing all the simple, large-touch-target Compose screens.
