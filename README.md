# ManualOCR Project

## Overview
This is a lightweight Android application generated via a Python script. It provides OCR capabilities with two modes:
1.  **Local (Offline):** Uses Google ML Kit (fast, works without internet).
2.  **Cloud (Online):** Uses Microsoft TrOCR (`microsoft/trocr-base-printed`) via the Hugging Face Inference API.

## Features
* **Dual Engine:** Toggle between on-device efficiency and cloud-based Transformer accuracy.
* **No Android Studio:** Built purely with command-line tools.
* **API Key Input:** Enter your HF key directly in the app.

## Project Structure
* `MainActivity.kt`: Contains UI logic and both OCR implementations (Local & OkHttp Cloud call).
* `.gitignore`: Standard exclusions for Android projects.

## How to Use
1.  **Generate:** `python project.py`
2.  **Build:** `./gradlew assembleDebug`
3.  **Install:** `adb install app/build/outputs/apk/debug/app-debug.apk`
4.  **Run:**
    * Select "Local" for offline use.
    * Select "Cloud", enter your Hugging Face API Token (starts with `hf_...`), and take a picture.
