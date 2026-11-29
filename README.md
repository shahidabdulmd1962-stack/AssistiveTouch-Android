# AssistiveTouch Android

An iOS-inspired floating assistive button for Android.

## Features

- Floating assistive button
- Double-tap gesture
- Draggable floating button
- Automatic startup after reboot
- Android Accessibility Service
- Lightweight Java application
- No root required

## Requirements

- Android 8.0 or higher
- Overlay permission
- Accessibility Service permission

## Installation

1. Download AssistiveTouch.apk from GitHub Releases.
2. Install the APK.
3. Open AssistiveTouch.
4. Grant Overlay Permission.
5. Enable AssistiveTouch Accessibility Service.
6. Tap Start AssistiveTouch.

## Usage

Double-tap the floating button to trigger
the two-finger upward swipe gesture.

## Build

Requires JDK 17 and Gradle 8.9.

Run:

    gradle assembleDebug

APK location:

    app/build/outputs/apk/debug/app-debug.apk

## GitHub Release

Push a version tag:

    git tag v1.0.0
    git push origin v1.0.0

GitHub Actions automatically builds and
publishes the APK.

## License

MIT License
