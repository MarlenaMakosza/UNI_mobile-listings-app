# UNI Mobile Listings App

Android app for browsing and managing sale listings — university project built with Kotlin, Jetpack Compose and Retrofit.

> Last updated: June 2025

## Tech stack

| Technology | Role |
|---|---|
| Kotlin | Language |
| Jetpack Compose | UI |
| Retrofit + OkHttp | REST API client |
| ViewModel + StateFlow | MVVM architecture |
| Coroutines | Async operations |

## Features

- Browse sale listings fetched from REST API
- Add new listing
- Edit existing listing
- Delete listing
- Landscape and portrait layout support

## Requirements

- Android Studio
- Android SDK (min API level defined in `build.gradle.kts`)
- Internet access (app fetches data from a remote API)

## Quick start

1. Clone the repo
2. Open in Android Studio
3. Run on emulator or physical device

## Project structure

```
app/src/main/java/com/example/proj3/
  MainActivity.kt     # UI — all composable screens
  MainViewModel.kt    # MVVM ViewModel, holds state
  ApiService.kt       # Retrofit interface (GET/POST/PUT/DELETE)
  RetrofitClient.kt   # Retrofit + OkHttp setup
  Sale.kt             # Sale data model
```
