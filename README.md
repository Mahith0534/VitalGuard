# WearOS Health Monitoring App

A standalone Wear OS app built with Kotlin and Jetpack Compose for continuous health monitoring. The project is designed to track multiple wearable health metrics such as heart rate, blood pressure, SpO2, and body temperature, run an ML model to detect risk conditions, and alert an emergency contact during critical events.

## Features

- Live monitoring for key wearable health metrics
- Heart rate tracking
- Blood pressure tracking for systolic and diastolic values
- SpO2 monitoring
- Body temperature monitoring
- 30-second guided measurement flow with countdown timer
- ECG-style animated UI built with Jetpack Compose
- ML-based health risk detection pipeline
- Emergency alert flow for notifying a trusted contact in critical situations
- Standalone watch app configuration
- Firebase integration for connected app services and future cloud features

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- Android Wear libraries
- Gradle Kotlin DSL
- Firebase

## Requirements

- Android Studio with Wear OS support
- A Wear OS device or emulator
- Minimum SDK 26
- JDK 17

## Project Structure

```text
app/
  src/main/
    java/com/example/wearosv3/
    res/
```

## Setup

1. Open the project in Android Studio.
2. Let Gradle sync the project dependencies.
3. Add your Firebase config file at `app/google-services.json` if you want Firebase features enabled.
4. Connect a Wear OS device or start a Wear OS emulator.

## Run

On Windows:

```powershell
.\gradlew.bat installDebug
```

On macOS or Linux:

```bash
./gradlew installDebug
```

You can also run the app directly from Android Studio on a Wear OS target.

## Health Metrics

The app is intended to monitor:

- Heart Rate
- Blood Pressure (Systolic/Diastolic)
- SpO2 Level
- Body Temperature

## Permissions

The app requests permissions needed for:

- Heart rate sensor access
- Health-related foreground execution
- Foreground service and health-related execution
- Wake lock usage while measuring
- Internet access for Firebase-related features

## How It Works

1. Tap `Start` on the watch.
2. The app begins a guided measurement session and reads available wearable health data.
3. Metrics such as heart rate, blood pressure, SpO2, and temperature are collected and processed.
4. An ML model evaluates the readings to identify dangerous or abnormal conditions.
5. If a high-risk condition is detected, the app can alert a preconfigured emergency contact.
6. The app presents the measured values and summary results on the watch.

## Notes

- This project is currently configured as a standalone Wear OS application.
- Firebase is initialized in the app for connected services and future integrations.
- Sensor availability depends on the capabilities of the target Wear OS device.
- For real-device testing, make sure the watch supports the required health sensors and the app has the necessary runtime permissions.
