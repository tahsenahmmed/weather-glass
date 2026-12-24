# Weather Glass

A native Android weather experience built with **Kotlin**, **Jetpack Compose**, and an adaptive Liquid Glass-inspired visual system.

## Current milestone
- Native Compose application scaffold
- Adaptive Android dynamic color support
- Layered translucent surfaces, fine highlights, and soft depth
- Responsive weather dashboard foundation
- GitHub Actions Android build workflow

## Stack
- Kotlin 2.0.21
- Jetpack Compose + Material 3
- Android Gradle Plugin 8.9.2
- Minimum Android: API 26

## Build
Open the project in Android Studio and sync Gradle, then run the `app` configuration.

The GitHub Actions workflow also builds the debug APK on pushes and pull requests to `main`.

## Design direction
Weather Glass treats glass as a functional surface for key information and controls—not as a blur applied to every element. The first pass establishes translucent layered cards, subtle edge lighting, adaptive color, and a weather-led backdrop. Exact component-level matching to the linked Figma file will be refined when its layer data is accessible.
