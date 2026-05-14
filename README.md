# Matru-Sneh Health — ಮಾತೃ-ಸ್ನೇಹ ಆರೋಗ್ಯ

A rural-first, offline-capable maternal healthcare assistant designed for pregnant women with limited digital literacy and intermittent internet access.

Built with **Kotlin and Jetpack Compose**. Tested and verified on a **Google Pixel 7 running API 36.1 (Android 16)**.

---

## Table of Contents

1. [About the Project](#about-the-project)
2. [Screenshots](#screenshots)
3. [Features](#features)
4. [Tech Stack](#tech-stack)
5. [Architecture](#architecture)
6. [Project Structure](#project-structure)
7. [Setup and Running](#setup-and-running)
8. [Design Philosophy](#design-philosophy)

---

## About the Project

**Matru-Sneh Health** (ಮಾತೃ-ಸ್ನೇಹ), meaning *"Mother's Affection"*, is an Android application built for rural pregnant women in Karnataka. It addresses three core challenges faced in underserved communities:

- **Unreliable internet connectivity** — The app is fully offline, powered by a local Room (SQLite) database with no network calls of any kind.
- **Low digital literacy** — Every label, button, and screen title is presented bilingually in English and Kannada, with large, accessible touch targets.
- **Limited access to medical professionals** — The app includes built-in danger sign detection, a saved emergency contact (ASHA/doctor), and WorkManager-powered reminders that persist across device reboots.

The application guides a mother through her complete pregnancy journey: from PIN-secured account creation and health profile setup, through daily tracking of baby kicks, nutrition, baby growth milestones, and check-up schedules, to an emergency danger signs alert system — all stored locally on the device.

---

## Screenshots

All screenshots were captured on a **Google Pixel 7 — API 36.1 (Android 16)**.

| Step | Screen | Description |
|------|--------|-------------|
| 1 | Register | PIN-secured account creation with Kannada labels |
| 2 | Edit Profile | Health profile setup including LMP date and ASHA contact |
| 3 | Home Dashboard | Pregnancy week, hydration tracker, and all service navigation tiles |
| 4 | Baby Growth | Week-by-week size comparison with bilingual care tips |
| 5 | Kick Counter | Large single-tap button with built-in debounce protection |
| 6 | Daily Nutrition | Local superfood checklist with nutritional context |
| 7 | Danger Signs | Emergency symptom checker with immediate call-to-action |

<br>

<p align="center">
  <img src="assets/app1.jpg" width="22%" alt="Create Account Screen" />
  &nbsp;
  <img src="assets/app2.jpg" width="22%" alt="Edit Profile Screen" />
  &nbsp;
  <img src="assets/app4.jpg" width="22%" alt="Home Dashboard" />
  &nbsp;
  <img src="assets/app5.jpg" width="22%" alt="Baby Growth Screen" />
</p>

<p align="center">
  <em>Create Account &nbsp;&nbsp;|&nbsp;&nbsp; Edit Profile &nbsp;&nbsp;|&nbsp;&nbsp; Home Dashboard &nbsp;&nbsp;|&nbsp;&nbsp; Baby Growth</em>
</p>

<br>

<p align="center">
  <img src="assets/app6.jpg" width="22%" alt="Kick Counter Screen" />
  &nbsp;
  <img src="assets/app7.jpg" width="22%" alt="Daily Nutrition Screen" />
  &nbsp;
  <img src="assets/app8.jpg" width="22%" alt="Danger Signs Screen" />
</p>

<p align="center">
  <em>Kick Counter &nbsp;&nbsp;|&nbsp;&nbsp; Daily Nutrition &nbsp;&nbsp;|&nbsp;&nbsp; Danger Signs</em>
</p>

---

## Features

### Authentication and Profile

- Simple PIN-secured accounts requiring only a username and a 4-digit PIN — no email address or phone number.
- Bilingual profile setup covering name, age, weight, height, ASHA/Doctor phone number, and Last Menstrual Period (LMP) date.
- The LMP date is used to auto-calculate and display the current pregnancy week on the home screen.

### Home Dashboard

- Displays the current pregnancy week derived from the saved LMP date, alongside upcoming check-up status.
- Hydration Tracker for logging daily water intake against an 8-glass daily target.
- Six service navigation tiles, each labelled in both English and Kannada.

### Baby Growth Tracker

- Week-by-week comparisons using relatable size references (for example, *"Your baby is the size of a Blueberry"*).
- Bilingual Mother Care Tips for each pregnancy week.

### Kick Counter

- Large, single-tap circular button designed for single-handed use.
- Built-in 2-second debounce to prevent accidental double-tap registrations.
- Daily kick counts are persisted to Room and can be reset for a new day.

### Daily Nutrition Checklist

- Tracks six locally relevant superfoods each day: Ragi (ರಾಗಿ), Greens (ಸೊಪ್ಪು), Pulses (ಕಾಳುಗಳು), Milk (ಹಾಲು), Fruits (ಹಣ್ಣುಗಳು), and Eggs (ಮೊಟ್ಟೆ).
- Each item is annotated with its primary nutritional benefit (Iron, Vitamins, Protein, Calcium, Energy).
- Daily progress is persisted via a `NutritionLog` entity in the Room database.

### Check-ups and Vaccinations

- Allows the user to schedule upcoming antenatal check-up appointments.
- WorkManager schedules local notification reminders that survive app closure and device reboot.

### Danger Signs Alert

- Checklist of five critical emergency symptoms — high swelling, heavy bleeding, severe headache, fever, and reduced baby movement — each translated into Kannada.
- Selecting any symptom immediately triggers a high-contrast red emergency banner.
- A one-tap Call Emergency Contact button dials the ASHA/Doctor number saved in the user profile.

### Reports

- Provides an overview of the day's recorded kick count and any scheduled check-up events.

---

## Tech Stack

| Category | Library / Tool | Version |
|---|---|---|
| Language | Kotlin | 1.9.x |
| UI Framework | Jetpack Compose (Material 3) | BOM 2023.10.01 |
| Architecture Pattern | MVVM | — |
| Local Database | Room | 2.6.1 |
| Background Work | WorkManager | 2.9.0 |
| Navigation | Navigation Compose | 2.7.6 |
| Dependency Injection | Manual (Application class + ViewModelFactory) | — |
| Build System | Gradle KTS with KSP | compileSdk 34 |
| Minimum SDK | Android 7.0 (API 24) | — |
| Target SDK | Android 14 (API 34) | — |
| Tested On | Google Pixel 7 — API 36.1 (Android 16) | — |

---

## Architecture

The application follows the **MVVM (Model–View–ViewModel)** pattern with a single-activity setup and multi-screen Compose Navigation.

```
UI Layer (Compose Screens)
        |  observes StateFlow
        v
ViewModel Layer (HealthViewModel)
        |  calls suspend functions
        v
Repository Layer (HealthRepository)
        |  queries and inserts
        v
Data Layer (Room DAOs and Entities)
        |
        v
SQLite — on-device, fully offline
```

### Data Flow

1. A user action (for example, tapping "Baby Kicked!") triggers `ViewModel.addKick()`.
2. The ViewModel launches a coroutine on `viewModelScope` and calls `repository.insertKick()`.
3. The repository delegates the operation to the appropriate DAO.
4. Room writes the record to the local SQLite database.
5. The StateFlow in the ViewModel emits the updated state.
6. Compose recomposes only the affected UI components automatically.

---

## Project Structure

```
MatruSnehHealth_code/
├── app/
│   └── src/main/
│       ├── java/com/matrusneh/health/
│       │   ├── MainActivity.kt                 # Single activity; hosts the NavHost
│       │   ├── MatruSnehApplication.kt         # Custom Application class; wires DB and ViewModel factory
│       │   ├── data/
│       │   │   ├── Database.kt                 # Room DB: Entities, DAOs, and HealthRepository
│       │   │   └── SessionManager.kt           # SharedPreferences wrapper for session management
│       │   ├── ui/
│       │   │   ├── navigation/
│       │   │   │   └── NavGraph.kt             # Centralised Compose Navigation graph
│       │   │   ├── screens/
│       │   │   │   ├── AuthScreens.kt          # Login and Register screens
│       │   │   │   ├── ProfileScreens.kt       # Edit Profile screen
│       │   │   │   ├── Screens.kt              # Home, KickCounter, BabyGrowth, Nutrition, Checkups, DangerSigns, Reports
│       │   │   │   └── ContractionTimerScreen.kt
│       │   │   └── theme/
│       │   │       └── Theme.kt                # Material 3 colour scheme, typography, and dark/light theme
│       │   ├── viewmodel/
│       │   │   └── HealthViewModel.kt          # Single ViewModel exposing StateFlow for all UI state
│       │   └── worker/
│       │       └── ReminderWorker.kt           # WorkManager Worker for local check-up notifications
│       ├── AndroidManifest.xml
│       └── res/
│           ├── drawable/ic_launcher_heart.xml
│           └── values/  (colors, strings, themes)
├── assets/                                     # App screenshots (app1 – app8.jpg)
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

---

## Setup and Running

### Prerequisites

- Android Studio **Hedgehog (2023.1.1)** or later
- JDK 17
- A Google Pixel 7 physical device or a **Pixel 7 API 36.1** AVD (recommended for exact parity with the verified screenshots)

### Steps

```bash
# 1. Clone the repository
git clone https://github.com/Minmin-r/Matru-Sneh-Healthcare.git

# 2. Open Android Studio
#    File > Open > select the cloned folder

# 3. Allow Gradle sync to complete
#    This downloads the Compose BOM, Room, WorkManager, and Navigation dependencies

# 4. Connect a Pixel 7 via USB with USB Debugging enabled
#    OR create a Pixel 7 emulator using API 36.1 in the AVD Manager

# 5. Press the Run button in Android Studio
```

No API keys, environment variables, or network configuration are required. The application is entirely self-contained and offline.

---

## Design Philosophy

| Principle | Implementation |
|---|---|
| Offline First | All data is stored in Room (SQLite). There are no network calls. The app is fully functional without a SIM card or Wi-Fi connection. |
| Bilingual Interface | Every screen title, field label, and interactive element carries both an English primary label and a Kannada secondary label. |
| Accessible Touch Targets | All interactive elements are intentionally oversized to accommodate users who are unfamiliar with touchscreen devices. |
| High-Contrast Emergency UI | The Danger Signs screen uses a bold red banner to ensure legibility in bright outdoor light and for users with reduced vision. |
| Privacy by Design | Only a username and PIN are required for registration. No cloud sync occurs and no personal data leaves the device. |
| Reboot-Safe Reminders | Check-up reminders are scheduled via WorkManager with `BOOT_COMPLETED` handling, ensuring they survive device restarts. |

---

*Built for rural mothers of Karnataka.*
