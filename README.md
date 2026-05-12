Pratham Chikitse is an Android-based offline first aid emergency guide application designed to provide quick and accurate first aid instructions during critical medical situations like burns, snake bites, choking, fractures, heart attacks, etc.

In emergencies, the first few minutes are very important. Many people panic and apply wrong remedies due to lack of awareness. This app solves that issue by providing step-by-step guidance, Do’s and Don’ts, and emergency contact support even without internet connectivity.

The application is developed using Kotlin and follows modern Android development standards with Jetpack Compose and Room Database.
Features Implemented
🚨 Emergency Guide Module
Emergency categories displayed as tiles (Burns, Snake Bite, Choking, etc.)
Step-by-step first aid instructions
Do’s and Don’ts section for each emergency
📞 Emergency Contact Screen
Emergency helpline numbers like 108 / 112
Option to store and access emergency contacts quickly
One-tap dial feature using Android Intents
🗄 Room Database Integration
Stores emergency guides / saved details locally
Works completely offline
Supports quick retrieval of emergency data
🏥 Hospital Finder (Offline List)
Displays a list of hospitals/emergency centers (stored locally)
Call option for hospitals
⭐ Bookmark / Save Feature
Users can bookmark important emergency guides
Saved emergencies are displayed in a separate screen
🛠 Technologies Used
Kotlin
Android Studio
Jetpack Compose
Room Database
MVVM Architecture
SQLite (via Room)
Android Intents (Calling Feature)
📂 Project Modules / Screens
Splash Screen
Home Screen (Emergency Tiles)
Emergency Guide Screen
Emergency Contact Screen
Hospital Finder Screen
Saved Emergencies Screen
🏗 Architecture Used

This project follows MVVM Architecture:

UI Layer → Jetpack Compose Screens
ViewModel Layer → Handles UI logic
Repository Layer → Manages database operations
Room Database Layer → Stores data offline
🔥 How Room Database is Used

Room Database is used to store emergency-related data locally such as:

Emergency guide information
Saved/Bookmarked emergencies
Hospital list (offline data)
Emergency contact details (if stored)

This ensures the app works fully offline.
