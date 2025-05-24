# TusTimePro
Your personal study‑planning companion for students.
TusTimePro helps TUS students craft a structured study routine so they can achieve their goals without the late‑night cramming.The app offers a fully configurable timetable, task & goal tracking, smart reminders, and even a campus map – all in a modern Material 3 interface built with Jetpack Compose.

# ✨ Features

## Area

### What you get

### Study Timetable

Create and organise study sessions by module, day and time.

Goals & Tasks

Set goals (title & description), view them in a list, and mark them complete.

Smart Notifications

WorkManager schedules OS‑level reminders so you never miss a session.

Authentication

Firebase Auth (e‑mail/password) for secure sign‑in.

Cloud Sync

Goals & sessions are stored in Firebase Firestore.

Campus Map

Google Maps screen showing your current location on campus.

Material 3 UI

Clean, responsive design powered by Jetpack Compose.

# 🛠 Tech Stack

Language : Kotlin 1.9

UI       : Jetpack Compose (Material 3 BOM)

Architecture : MVVM (ViewModel + State)

Navigation : Navigation Compose

Backend    : Firebase Authentication & Cloud Firestore

Notifications : Android WorkManager + NotificationCompat

Maps       : Google Maps SDK for Android + Compose Maps

Build      : Gradle 8 with Version Catalog (libs.versions.toml)

# 📂 Project Structure

TusTimePro/
 └── app/
     └── src/
         └── main/
             ├── java/com/example/tustimepro/
             │   ├── authScreens/      # Login & Register UI + ViewModel
             │   ├── goalPage/        # SetGoalsScreen & Goal data class
             │   ├── studyPage/       # StudySessionScreen & model
             │   ├── map/             # MapScreen & location logic
             │   ├── notification/    # NotificationHelper & StudySessionWorker
             │   ├── navigation/      # NavPage (NavHost + routes)
             │   └── ui/              # Color, Theme & Typography
             └── res/                 # XML resources (strings, icons, etc.)

# 🙏 Acknowledgements

Jetpack Compose & Material 3

Firebase Auth & Firestore

Google Maps SDK for Android

