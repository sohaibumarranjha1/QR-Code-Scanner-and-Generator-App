# Aperture QR Studio 🚀✨

Hey everyone! I built **Aperture QR Studio**, an award-winning, ultra-luxury Android application designed for high-precision QR Code & Barcode scanning, professional QR generation, and advanced design customization.

---

## 🌟 What I Built & Key Features

- **Dual-Mode Precision Scanner:** Powered by CameraX & Google ML Kit. Automatically adjusts its viewfinder overlay between a 1:1 Square (for QR codes) and a Wide Rectangle (for 1D product barcodes).
- **Smart Auto-Actions:** Instantly launches scanned links, opens WhatsApp chats directly (with phone number & country codes), dials phone numbers, or views map locations.
- **25+ QR & Barcode Generators:**
  - **WhatsApp Creator:** Integrated with a global **Country Code Dropdown** (`+92`, `+1`, `+44`, etc.) and number validation.
  - **Payment Creator:** Includes a dedicated **All Pakistan Banks & Wallets Dropdown** (`EasyPaisa`, `JazzCash`, `SadaPay`, `NayaPay`, `Meezan`, `HBL`, `UBL`, etc.).
  - **Social Media Hub:** Instant profile URL generation for Instagram, Facebook, X, TikTok, YouTube, LinkedIn, Telegram, and more via simple username input.
- **Aperture Customization Studio:**
  - Custom pattern styles (Square, Dots, Rounded, Smooth).
  - Finder eye styles & frame badges ("SCAN ME").
  - Preset luxury color palettes, RGB color picker, and **Custom Gallery Logo Upload**.
  - High-resolution export in **PNG, JPG, Vector SVG, and Print-Ready PDF**.
- **Code Library & History:**
  - Room database local persistence for scanned and created items.
  - Real-time search and a luxury **Filter & Sort Bottom Sheet** (Sort by Date, Name, and Filter by specific QR types).
  - **Export History to CSV / Excel** spreadsheet.
- **Security & Multi-Language:**
  - Biometric App Lock (Fingerprint / Face ID).
  - Full multi-language support (**English, Urdu, Hindi, Arabic, Spanish, French, and German**) with 100% UI translation.
  - Custom Bottom Sheet **Theme Mode Switcher** (Dark, Light, System Default) with seamless Day/Night palette adaptation.

---

## 🛠️ Tech Stack I Used

- **Language:** Kotlin 100%
- **Architecture:** Single-Activity, Fragment-Based MVVM (Model-View-ViewModel) with Repository Pattern
- **UI Toolkit:** Android Views, Material Design 3, ConstraintLayout, Custom Shape Drawables & Bottom Sheet Dialogs
- **Camera & AI:** Android CameraX, Google ML Kit Vision Barcode Scanning
- **Local Persistence:** Android Room Database, Jetpack DataStore & SharedPreferences
- **Concurrency:** Kotlin Coroutines & Flow

---

## 🚀 How to Run

1. Clone this repository or open the project folder in **Android Studio**.
2. Sync Gradle dependencies.
3. Connect an Android device or start an Emulator (API 24+).
4. Hit **Run** (`Shift + F10`) to launch Aperture QR Studio!

---
*Built with passion and meticulous attention to detail.* 👑
