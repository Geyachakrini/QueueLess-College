# QueueLess College

**QueueLess College** is an offline-first Android application built with Kotlin, Room SQLite, Material Design 3, and ZXing QR codes to eliminate physical queues across three core campus services: **Administration & Exam Cell**, **Smart Canteen**, and **Digital Library**.

---

## Roles & Features

### 1. Student Hub
- **Digital Campus ID:** Scannable QR pass tied to the student's profile and ID.
- **Live Campus Pulse:** Real-time overview of active queues, canteen prep load, and open counters.
- **Schedule-Aware Recommendations:** Adapts pickup/booking suggestions based on whether the student is free or has a class in 10 or 30 minutes.
- **Administration & Exam Cell:** Browse 6 campus services with required document checklists, book live queue tokens, and track token status (`WAITING`, `CALLED`, `SKIPPED`, `COMPLETED`).
- **Smart Canteen:** Browse 8 menu items, manage a cart, choose pickup slots, and track order progression (`PLACED` → `ACCEPTED` → `PREPARING` → `READY` → `COLLECTED`).
- **Digital Library:** Search 8+ books, reserve available copies, or join a **FIFO waitlist** when all copies are issued (with automatic promotion + notification on return).
- **QR Passes & Campus Points:** Every token, order, and book reservation generates a QR pass (`QLC:...`). Students earn **+10 Campus Points** on completed admin tokens, collected canteen orders, issued library books, and submitted feedback.

### 2. Staff Operations Console
- **Three-Tab Operations:** Switch between **Admin Queue**, **Canteen Orders**, and **Library**.
- **QR & Code Verification:** Scan student QR passes using the camera (ZXing `ScanContract`) or enter a token/order/reservation code manually across all three tabs.
- **Queue & Order Actions:** Call Next, Skip, Recall, and Complete admin tokens; advance or reject canteen orders; issue reserved books and process returns (auto-promoting the next waitlisted student).

### 3. Admin Console
- **Live Counter Controls:** Open or close administration counters in real time.
- **Canteen Menu Availability:** Toggle food items between Available and Sold Out.
- **Library Inventory Controls:** Adjust available copies (`-` / `+`, automatically promoting waitlisted students when copies increase) and add new books to the catalog.
- **Staff Account Creation & Feedback Viewer:** Create new Staff login accounts and review student ratings and feedback.

---

## Tech Stack
- **Language:** Kotlin (JVM 17)
- **Architecture:** MVVM with `ViewModel`, `StateFlow`, `ViewBinding`, and `ListAdapter` + `DiffUtil`
- **Local Persistence:** Room SQLite (`withTransaction`, reactive `Flow` queries, pre-seeded demo data via `LocalDataSeeder`)
- **UI:** Material Design 3 (`MaterialCardView`, `ChipGroup`, `BottomSheetDialogFragment`, Midnight Navy dark theme)
- **Navigation:** AndroidX Navigation Component
- **QR Generation & Scanning:** ZXing Core + `zxing-android-embedded` (`ScanContract`)
- **Min SDK:** 26 | **Target SDK:** 36 | **Compile SDK:** 37

---

## Demo Accounts
Pre-seeded accounts (also accessible via **Quick Demo Access** buttons on the login screen):
- **Student:** `student@college.edu` / `student123`
- **Staff:** `staff@college.edu` / `staff123`
- **Admin:** `admin@college.edu` / `admin123`

---

## Build & Run
1. Open `d:\QueueLessCollege` in Android Studio and click **Sync Project with Gradle Files**.
2. Or build and run unit tests from the terminal:
   ```powershell
   .\gradlew.bat assembleDebug testDebugUnitTest --no-daemon
   ```

> **Note:** On the Android Emulator, the ZXing QR scanner displays the emulator's simulated camera scene. Test QR camera scanning on a physical Android device, or type the token/order/reservation code directly in the **Verify** field.
