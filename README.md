CodeAlpha App Development Internship - App Suite
This repository contains native Android applications developed during the CodeAlpha App Development Internship. It features a unified dashboard containing two complete, feature-rich app projects built with Java and XML.

📱 App Highlights & Tasks
1. 🗂️ Task 1: Flashcard Quiz App
An interactive quiz app designed to help students study efficiently.

Persistent Storage: Utilizes an Android SQLite database (SQLiteOpenHelper) allowing users to permanently Add, Edit, and Delete (CRUD) custom flashcards.
3D Card Flip Animation: Features fluid 3D property animations (rotationY) to transition between the Question (front) and the Answer (back) with a "Show Answer" button.
Deck Navigation: Allows users to scroll backward and forward through card decks with "Next" and "Previous" actions.

2. 💬 Task 2: Random Quote Generator
A motivational and educational quote display app.

Randomizer Logic: Displays a random quote and author from a catalog of 30+ highly inspirational development/tech quotes on click.
Transitions: Smooth fading animations during quote swaps using Android AlphaAnimation.
Social Utilities: One-click "Copy to Clipboard" and system-wide "Share" buttons to share quotes across applications.
🛠️ Architecture & Tech Stack
Platform: Native Android (Android SDK 24 to 34)
Language: Java 8 (JDK 17 target compatibility)
UI Framework: Material Design 3 (Material3 Theme components)
Database: SQLite (built-in relational local storage)
🚀 How to Run the Project Locally
Clone the Repository:
bash

git clone https://github.com/YOUR_USERNAME/CodeAlpha_Projects.git
Open in Android Studio:
Launch Android Studio.
Click File -> Open and navigate to the cloned project folder.
Build the Project:
Wait for the Gradle sync process to download dependencies.
Make sure your JDK version in Android Studio settings is set to JDK 17.
Deploy:
Connect an Android device or start an Emulator.
Click the green Run button to install the app.
