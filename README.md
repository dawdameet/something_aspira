# AutoOCR Project

## Overview
This is a lightweight Android application that provides OCR capabilities with two modes:
1.  **Local (Offline):** Uses Google ML Kit (fast, works without internet).
2.  **Cloud (Online):** Uses a cloud-based OCR service.

## Features
* **Dual Engine:** Toggle between on-device efficiency and cloud-based accuracy.
* **No Android Studio:** Built purely with command-line tools.

## Project Structure
* `MainActivity.kt`: Contains UI logic and both OCR implementations (Local & OkHttp Cloud call).
* `.gitignore`: Standard exclusions for Android projects.

## How to Use
1.  **Build:** `./build.sh`
2.  **Install:** `adb install app/build/outputs/apk/debug/app-debug.apk`
3.  **Run:**
    * Select "Local" for offline use.
    * Select "Cloud" and take a picture or select one from the gallery.
