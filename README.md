# Matru-Sneh Health · ಮಾತೃ-ಸ್ನೇಹ ಆರೋಗ್ಯ

> A rural-first, offline-capable maternal healthcare assistant designed for pregnant women with limited digital literacy and intermittent internet access.

Built with **Kotlin + Jetpack Compose** and tested on a **Google Pixel 7 (API 36.1 — Android 16)**.

---

## 📋 Table of Contents

1. [About the Project](#about-the-project)
2. [Screenshots](#screenshots)
3. [Features](#features)
4. [Tech Stack](#tech-stack)
5. [Architecture](#architecture)
6. [Project Structure](#project-structure)
7. [Setup & Running](#setup--running)
8. [Design Philosophy](#design-philosophy)

---

## About the Project

**Matru-Sneh Health** (ಮಾತೃ-ಸ್ನೇಹ) — meaning *"Mother's Affection"* — is an Android application built specifically for rural pregnant women in Karnataka. It solves three core problems faced in underserved areas:

- **No reliable internet** → Fully offline using Room database; zero network calls.
- **Low digital literacy** → Every label is bilingual (English + ಕನ್ನಡ) with large touch targets.
- **No doctor nearby** → Built-in danger sign detection, ASHA worker contact, and WorkManager-powered reminders that fire even after reboot.

The app walks a mother through her entire pregnancy journey: from creating a simple PIN-secured account → setting up her health profile → tracking baby kicks, nutrition, growth milestones, check-up schedules, and emergency danger signs — all stored locally on-device.

---

## Screenshots

> All screenshots captured on a **Google Pixel 7 · API 36.1 (Android 16)**

### User Flow

| Step | Screen | Description |
|------|--------|-------------|
| 1 | Register | PIN-secured account creation with Kannada labels |
| 2 | Edit Profile | Health profile with LMP date, ASHA contact |
| 3 | Home | Dashboard with pregnancy week, hydration, and all service tiles |
| 4 | Baby Growth | Week-by-week visual size comparison with care tips |
| 5 | Kick Counter | Large single-tap button with debounce protection |
| 6 | Daily Nutrition | Local superfood checklist (Ragi, Greens, Pulses, etc.) |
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
  <em>Create Account &nbsp;·&nbsp; Edit Profile &nbsp;·&nbsp; Home Dashboard &nbsp;·&nbsp; Baby Growth</em>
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
  <em>Kick Counter &nbsp;·&nbsp; Daily Nutrition &nbsp;·&nbsp; Danger Signs / Emergency</em>
</p>

---

## Features

### 🔐 Auth & Profile
- **PIN-secured accounts** — Simple 4-digit PIN with a username; no email or phone number required.
- **Bilingual profile setup** — Fields for name, age, weight, height, ASHA/Doctor phone number, and Last Menstrual Period (LMP) date.
- LMP date is used to auto-calculate the current **pregnancy week** displayed on the home screen.

### 🏠 Home Dashboard
- Displays current **pregnancy week** (calculated from LMP) and upcoming check-up status.
- **Hydration Tracker** — Tracks glasses of water per day (target: 8 glasses) with a quick `+` button.
- Six service tiles with icons and Kannada translations for easy navigation.

### 👶 Baby Growth Tracker
- Week-by-week comparison using relatable size references (e.g., *"Your baby is the size of a Blueberry"*).
- Includes **Mother Care Tips** per week with both English and Kannada guidance.

### 🖐️ Kick Counter
- Large, single-tap button — designed for ease of use with one hand.
- Built-in **2-second debounce** to prevent accidental double-taps.
- Saves today's kick count to Room; resets on "New Day" action.

### 🥗 Daily Nutrition Checklist
- Tracks 6 local superfoods daily: **Ragi (ರಾಗಿ)**, **Greens (ಸೊಪ್ಪು)**, **Pulses (ಕಾಳುಗಳು)**, **Milk (ಹಾಲು)**, **Fruits (ಹಣ್ಣುಗಳು)**, **Eggs (ಮೊಟ್ಟೆ)**.
- Each item shows its nutritional benefit (Iron, Vitamins, Protein, Calcium, Energy).
- Progress is persisted locally via a `NutritionLog` entity in Room.

### 🗓️ Check-ups & Vaccinations
- Schedule upcoming check-up appointments.
- **WorkManager** schedules local notification reminders that survive app closure and device reboot.

### ⚠️ Danger Signs Alert
- Checklist of 5 critical emergency symptoms (high swelling, heavy bleeding, severe headache, fever, reduced baby movement) — each with a Kannada translation.
- If any symptom is selected, a high-contrast **red EMERGENCY banner** appears immediately.
- One-tap **"Call Emergency Contact"** button dials the ASHA/Doctor number saved in the profile.

### 📊 Reports
- Overview of today's kick count and scheduled check-up events.

---

## Tech Stack

| Category | Library / Tool | Version |
|---|---|---|
| Language | Kotlin | 1.9.x |
| UI Framework | Jetpack Compose (Material 3) | BOM 2023.10.01 |
| Architecture | MVVM | — |
| Local Database | Room | 2.6.1 |
| Background Work | WorkManager | 2.9.0 |
| Navigation | Navigation Compose | 2.7.6 |
| DI (manual) | Custom `Application` + `ViewModelFactory` | — |
| Build | Gradle KTS + KSP | compileSdk 34 |
| Min SDK | Android 7.0 (API 24) | — |
| Target SDK | Android 14 (API 34) | — |
| Tested On | **Google Pixel 7 · API 36.1 (Android 16)** | — |

---

## Architecture

The app follows **MVVM (Model–View–ViewModel)** with a single-activity, multi-screen Compose Navigation setup.

```
UI Layer (Compose Screens)
        │  observes StateFlow
        ▼
ViewModel Layer (HealthViewModel)
        │  calls suspend functions
        ▼
Repository Layer (HealthRepository)
        │  queries / inserts
        ▼
Data Layer (Room DAOs + Entities)
        │
        ▼
SQLite (on-device, offline)
```

### Data Flow

1. **User action** (e.g., tap "Baby Kicked!") → triggers `ViewModel.addKick()`
2. **ViewModel** launches a coroutine on `viewModelScope`, calls `repository.insertKick()`
3. **Repository** delegates to the appropriate **DAO**
4. **Room** writes to the local SQLite database
5. **StateFlow** in the ViewModel emits the updated state
6. **Compose** recomposes the affected UI automatically

---

## Project Structure

```
MatruSnehHealth_code/
├── app/
│   └── src/main/
│       ├── java/com/matrusneh/health/
│       │   ├── MainActivity.kt              # Single activity, hosts NavHost
│       │   ├── MatruSnehApplication.kt      # Custom Application class, wires DB + ViewModel factory
│       │   ├── data/
│       │   │   ├── Database.kt              # Room DB: Entities (User, KickEvent, NutritionLog, CheckupEvent), DAOs, HealthRepository
│       │   │   └── SessionManager.kt        # SharedPreferences wrapper for logged-in user session
│       │   ├── ui/
│       │   │   ├── navigation/
│       │   │   │   └── NavGraph.kt          # Centralized Compose Navigation graph
│       │   │   ├── screens/
│       │   │   │   ├── AuthScreens.kt       # Login + Register screens
│       │   │   │   ├── ProfileScreens.kt    # Edit Profile screen
│       │   │   │   ├── Screens.kt           # Home, KickCounter, BabyGrowth, Nutrition, Checkups, DangerSigns, Reports
│       │   │   │   └── ContractionTimerScreen.kt
│       │   │   └── theme/
│       │   │       └── Theme.kt             # Material 3 colour scheme, typography, dark/light theme
│       │   ├── viewmodel/
│       │   │   └── HealthViewModel.kt       # Single ViewModel; exposes StateFlow for all UI state
│       │   └── worker/
│       │       └── ReminderWorker.kt        # WorkManager Worker for local check-up notifications
│       ├── AndroidManifest.xml
│       └── res/
│           ├── drawable/ic_launcher_heart.xml
│           └── values/ (colors, strings, themes)
├── assets/                                  # App screenshots (app1–app8.jpg)
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

---

## Setup & Running

### Prerequisites
- Android Studio **Hedgehog (2023.1.1)** or later
- JDK 17
- A **Google Pixel 7** device or the **Pixel 7 API 36.1** emulator (recommended for exact parity with tested screenshots)

### Steps

```bash
# 1. Clone the repository
git clone https://github.com/<your-username>/MatruSnehHealth.git

# 2. Open Android Studio → File → Open → select the cloned folder

# 3. Wait for Gradle sync to complete
#    (downloads Compose BOM, Room, WorkManager, Navigation dependencies)

# 4. Connect your Pixel 7 via USB (enable USB Debugging)
#    OR create a Pixel 7 emulator with API 36.1 in AVD Manager

# 5. Hit the green ▶ Run button
```

> **Note:** No API keys, secrets, or network configuration needed. The app is entirely offline.

---

## Design Philosophy

| Principle | Implementation |
|---|---|
| **Offline First** | All data lives in Room (SQLite). Zero network calls. Works without a SIM card. |
| **Bilingual UX** | Every screen title, label, and button has an English primary + ಕನ್ನಡ secondary label. |
| **Large Touch Targets** | All interactive buttons are oversized (e.g., Kick Counter is a full-width circle) to accommodate users unfamiliar with touchscreens. |
| **High-Contrast Emergency UI** | The Danger Signs screen uses a bold red banner to ensure visibility even in bright sunlight or for users with low vision. |
| **Privacy by Design** | Only a username + PIN is required. No email, no phone number, no cloud sync — data never leaves the device. |
| **Reboot-safe Reminders** | `ReminderWorker` uses `WorkManager` with `BOOT_COMPLETED` handling, ensuring check-up alarms survive device restarts. |

---

<p align="center">Made with ❤️ for rural mothers of Karnataka</p>
