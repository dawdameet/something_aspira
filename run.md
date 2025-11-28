# How to Run the Auto OCR Project

This project consists of two main parts:
1.  A Python Flask server that performs the OCR.
2.  An Android application that captures an image and sends it to the server.

Follow these steps to run the complete application.

## 1. Set up and Run the Python Server

The server is responsible for processing the images sent from the Android app.

### Prerequisites
*   Python 3.x installed.
*   `pip` (Python package installer).

### Installation
1.  Open a terminal in the project root directory (`/home/meet/College/CodeAI/aspira/Auto_OCR/`).
2.  Install the required Python packages by running:
    ```bash
    pip install -r requirements.txt
    ```

### Running the Server
1.  In the same terminal, start the Flask server:
    ```bash
    python server.py
    ```
2.  The server will start on `http://0.0.0.0:5000`. You should see output indicating that the server is running and listening for connections. Keep this terminal window open.

## 2. Set up and Run the Android App

The Android app needs to be configured to communicate with the Python server.

### Prerequisites
*   Android Studio installed.
*   An Android device or emulator.

### Configuration
1.  **Find your computer's IP address.** The Android app needs to know the IP address of the computer running the Python server.
    *   **On Linux:** Open a new terminal and run `ip addr` or `ifconfig`. Find the `inet` address for your active network connection (e.g., `eth0` or `wlan0`). It will likely be in the format `192.168.x.x`.
    *   **On Windows:** Open Command Prompt and run `ipconfig`. Find the `IPv4 Address` for your active network connection.

2.  **Update the API URL in the Android app.**
    *   Open the Android project in Android Studio.
    *   Navigate to the file `app/src/main/java/com/example/autoocr/MainActivity.kt`.
    *   Find the following line:
        ```kotlin
        private val API_URL = "http://10.0.2.2:5000/ocr"
        ```
    *   Replace `10.0.2.2` with the IP address you found in the previous step. For example, if your IP is `192.168.1.10`, the line should be:
        ```kotlin
        private val API_URL = "http://192.168.1.10:5000/ocr"
        ```
    *   **Note:** If you are using an Android emulator, you can keep the IP address as `10.0.2.2`, which is a special alias for the host machine's loopback address.

### Running the App
1.  Connect your Android device to your computer or start an Android emulator.
2.  Build and run the app from Android Studio. (The build process has already been verified and is successful).
3.  Once the app is running, you can choose between "Local OCR" and "Cloud OCR". Select "Cloud OCR" to test the connection to your Python server.
4.  Take a picture or select one from the gallery. The app will send the image to the server, and the result, including the confidence score, will be displayed on the screen.