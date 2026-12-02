# Quizora — Native Android Application (Kotlin + Jetpack Compose)

**Quizora** is a native Android application built with **Kotlin**, **Jetpack Compose (Material Design 3)**, **Retrofit + Kotlin Coroutines**, **Room Persistence Library**, and **MVVM Architecture**. It serves as the mobile client for the **Quizora FastAPI Backend** (`C:\Nattcode\QUIZORA`).

## Key Features

### Authentication & Role-Based Portals
- Animated Splash & Welcome screens, Sign In, and Sign Up integrated with FastAPI OAuth2/JWT authentication.
- Automatic role-based routing for **Students** (`student`) and **Teachers / Admins** (`teacher`, `admin`).

### Student Portal
- **Home Dashboard**: Live student KPI card (Quizzes Completed, Average Score %, animated Daily Streak), subject icons across 9 categories, teacher attribution & date, and pending uncompleted quizzes.
- **Browse Quizzes**: Instant search, horizontal category chip filters (`All`, `Math`, `Science`, `General`, `English`, `Python`, `Java`, `Kotlin`, `Ethics`), and pending quiz list.
- **Quiz Participation & Single-Attempt Lock**: Quiz detail preview with description, timed multiple-choice quiz taking screen with isolated countdown timer, automatic grading scorecard & answer breakdown (`ResultScreen`), and one-attempt enforcement.
- **History & Profile**: Completed quiz history with instant Room/memory caching, full result breakdown replay, Edit Profile, Change Password, Settings info dialog, Help & Support, and Logout.

### Teacher / Admin Portal
- **Teacher Dashboard**: Live KPI metrics (Total Quizzes, Total Students, Passing Rate %) and Recent Activity feed.
- **Manage Quizzes & Questions**: Search/filter (`All`, `Published`, `Draft`), create/edit/publish/delete quizzes, inspect details, and full Question + Multiple-Choice option CRUD.
- **Manage Students & Profile**: Search registered students, view detailed student performance/attempts, toggle account active status, Edit Profile, Change Password, Settings, and Help & Support.

## Tech Stack
- **Language**: Kotlin `2.2.10` (100% Jetpack Compose UI — zero XML layouts)
- **UI**: Jetpack Compose + Material Design 3 + Material Icons Extended
- **Architecture**: MVVM (`ViewModel` + `viewModelScope`) + Repository (`QuizoraRepository`) + Manual DI (`AppContainer`, `QuizoraApplication`)
- **Networking**: Retrofit `2.11.0`, Gson Converter, OkHttp `4.12.0` + Kotlin Coroutines
- **Local Persistence**: Room `2.8.5` (`@Entity`, `@Dao`, `@Database` via KSP `2.3.10`) + `SessionManager` (`SharedPreferences`)

## Project Structure

```text
app/src/main/java/com/example/quizora/
├── QuizoraApplication.kt           # Initializes AppContainer DI
├── di/AppContainer.kt              # Dependency injection container (DB, DAO, API, Repository)
├── data/
│   ├── local/
│   │   ├── SessionManager.kt       # JWT session, role, streak & completed quiz cache
│   │   └── db/                     # Room entities, QuizoraDao, QuizoraDatabase
│   ├── models/Models.kt            # Kotlin data classes for JSON request/response
│   ├── remote/                     # RetrofitClient & QuizoraApiService
│   └── repository/                 # QuizoraRepository, PublishedQuizCache, QuizAttemptSession
└── ui/
    ├── components/                 # Shared Compose cards, icons, headers & dialogs
    ├── navigation/                 # NavGraph, Screen routes, Student & Teacher BottomNavBars
    ├── screens/                    # 21 Jetpack Compose screens
    ├── theme/                      # Material 3 Color, Theme, Type
    └── viewmodel/                  # 12 MVVM ViewModels
```

## Setup & Running

### 1. Start the FastAPI Backend
Ensure the Quizora FastAPI server and MariaDB are running on port `8000`:
```powershell
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

### 2. Connect Android Device or Emulator
- **Physical device over USB** (current default `BASE_URL = "http://127.0.0.1:8000/api/v1/"` in `RetrofitClient.kt`):
  ```powershell
  adb reverse tcp:8000 tcp:8000
  ```
- **Android Emulator**: Use `"http://10.0.2.2:8000/api/v1/"`.
- **Physical device over LAN Wi-Fi**: Set `BASE_URL` to your PC's Wi-Fi IPv4 address (e.g., `"http://192.168.1.x:8000/api/v1/"`).

### 3. Build APK
```powershell
.\gradlew.bat assembleDebug
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`

## Documentation
- [Technical Documentation](docs/TECHNICAL_DOCUMENTATION.md)
- [Presentation & Defense Outline](docs/PRESENTATION_OUTLINE.md)
