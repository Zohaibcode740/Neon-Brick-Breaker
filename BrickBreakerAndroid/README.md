# Neon Brick Breaker — Android project

A portrait, offline arcade brick-breaker game built with Kotlin and Android Canvas.

## Features
- Neon gradient graphics, glow effects and animated star/grid background
- Touch-and-drag paddle controls
- Score, lives and 8 levels
- Stronger two-hit bricks in later levels
- No internet permission; works offline

## Build an APK in Android Studio
1. Install Android Studio and Android SDK Platform 35.
2. Open this `BrickBreakerAndroid` folder in Android Studio.
3. Allow Gradle sync to finish.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Build automatically on GitHub
The included GitHub Actions workflow builds the debug APK whenever you push this project to GitHub. Download `app-debug.apk` from the workflow run's **Artifacts** section.

This archive contains the Android source project, not a prebuilt APK.
