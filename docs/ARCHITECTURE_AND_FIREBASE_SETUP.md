# QueueLess College – Architecture & Storage Guide

## 1. Architecture Summary (Phases 1–2)
- **Pattern:** Single-Activity (`MainActivity`) + Jetpack Navigation (`nav_graph.xml` & `nav_student_tabs.xml`) + MVVM (`ViewModel` + `StateFlow`) + Repository Pattern (`AuthRepository`, `StudentHubRepository`).
- **UI Layer:** Native Kotlin + XML + ViewBinding + Material Design 3 (`Theme.QueueLessCollege` light & dark) + ZXing QR generation (`QrCodeGenerator`).
- **Local Persistence Engine:** Room SQLite (`QueueLessDatabase`) with `UserEntity`, `ActivityItemEntity`, and `NotificationEntity`, pre-seeded via `LocalDataSeeder` for offline-ready live demonstrations.

## 2. Seeded Local Accounts
- **Student:** `student@college.edu` / `student123`
- **Staff:** `staff@college.edu` / `staff123`
- **Admin:** `admin@college.edu` / `admin123`
- New Student registrations via the Register screen are stored permanently in Room SQLite with SHA-256 salted password hashes (`PasswordHasher`).

## 3. Optional Future Firebase Cloud Upgrade
1. Download `google-services.json` from Firebase Console for package `com.queueless.college` and save it at `app/google-services.json`.
2. `ServiceLocator` automatically activates `FirebaseAuthRepository` whenever `FirebaseApp` initializes.
