# Aperture QR Studio: Comprehensive Technical & Design Documentation 📐👑

This document provides a comprehensive breakdown of the architecture, design system, core modules, technologies, and engineering decisions behind **Aperture QR Studio**.

---

## 1. Architecture & Design Pattern
- **Pattern:** Single-Activity, Fragment-Based Architecture following the **MVVM (Model-View-ViewModel)** pattern and Repository pattern.
- **Why it was chosen:** A single-activity architecture (`MainActivity`) combined with modular fragments (`DashboardFragment`, `ScannerFragment`, `CreateFragment`, `LibraryFragment`, `SettingsFragment`, etc.) provides instantaneous navigation, zero fragment transition jank, shared `MainViewModel` state management across tabs, and robust lifecycle safety.
- **Benefits:** Clean separation of concerns, testable ViewModels, reactive UI updates via Kotlin StateFlow, and low memory footprint.

---

## 2. The "Aperture Luxury" UI/UX Design System
- **Color Palettes:**
  - *Dark Mode (`values-night/colors.xml`):* Deep luxury primary background (`#0D0D0B`), elevated cards (`#171715`, `#1D1C19`), warm gold accents (`#F2BD4A`), and crisp primary text (`#F5F4F0`).
  - *Light Mode (`values/colors.xml`):* Clean light background (`#F8F9FA`), pure white cards (`#FFFFFF`), high-contrast dark text (`#1A1A1A`), and subtle strokes (`#E0E0E0`).
- **Visual Styling:**
  - Glassmorphism pill bottom navigation (`bg_pill_nav`) with gold active icon indicators.
  - Custom shape drawables (`bg_card_dark`, `bg_card_gold_border`, `bg_edit_text`) referencing dynamic color resources so UI elements seamlessly adapt between Dark and Light themes.
  - Custom Gold-Bordered Toasts with icons (`ToastUtils`) for engaging haptic and visual feedback.

---

## 3. Core Modules & Feature Breakdown

### A. Dual-Mode Precision Camera Scanner (`ScannerFragment.kt`)
- **Technology:** Android CameraX (`PreviewView`, `ProcessCameraProvider`, `ImageAnalysis`) + Google ML Kit Vision Barcode Scanning.
- **Key Features:**
  - **Adaptive Viewfinder Overlay:** Dynamically switches between a 1:1 Square (260x260dp) for 2D QR codes and a Wide Rectangle (320x140dp) for 1D product barcodes.
  - **Laser Scan Line Animation:** Glowing gold object animator moving up and down across the viewfinder.
  - **Haptic Vibration Feedback:** Tactile vibration upon successful code detection.
  - **Auto-Open & Smart Actions (`ActionUtils`):** Instantly routes scanned URLs to browser, WhatsApp (`wa.me`) to direct chat, phone numbers to dialer, and emails/maps to respective handlers.

### B. 25+ Code Generators with Smart Dropdowns (`CreateFragment.kt`)
- **Key Features:**
  - **WhatsApp Creator:** Features an interactive **Country Code Dropdown (`AutoCompleteTextView`)** and phone number formatter (`https://wa.me/<digits>`).
  - **Payment Creator:** Features an interactive **All Pakistan Banks & Wallets Dropdown** (`EasyPaisa`, `JazzCash`, `SadaPay`, `NayaPay`, `Meezan`, `HBL`, `UBL`, `MCB`, etc.).
  - **Social Media Hub:** Username-based generator formatting handles into official profile URLs (`https://instagram.com/username`, `https://x.com/username`, etc.).

### C. Aperture Customization Studio (`CustomizationFragment.kt`)
- **Key Features:**
  - **Pattern & Eye Styles:** Square, Dots, Rounded, Smooth patterns and Rounded/Circle finder eyes.
  - **Custom Gallery Logo Upload:** Allows users to pick any PNG/JPEG image from their device gallery to embed as a center logo overlay.
  - **Scan-Safe Contrast Analyzer:** Real-time luminance contrast calculation ensuring scannability safety (Warns if contrast ratio < 4.5:1).
  - **Multi-Format Export:** High-res PNG, JPG, Vector SVG, and Print-Ready PDF generation via `Exporter`.

### D. Code Library & History (`LibraryFragment.kt`)
- **Technology:** Android Room Database (`QrItemDao`, `QrItemEntity`, `AppDatabase`).
- **Key Features:**
  - Categorized tabs: All, Scanned, Created, Favorites.
  - Real-time search query filtering.
  - **Luxury Filter & Sort Bottom Sheet:** Sort by Date (Newest/Oldest) or Name (A-Z), and filter by specific QR types.
  - **Export History to CSV / Excel:** 1-tap export of saved history records to a `.csv` spreadsheet file shareable via Intent.

### E. Security & Preferences (`SettingsFragment.kt` & `LanguageFragment.kt`)
- **Key Features:**
  - **Biometric App Lock:** Fingerprint / Face ID authentication security prompt using `androidx.biometric`.
  - **Multi-Language Support:** Full UI translation for English, Urdu, Hindi, Arabic, Spanish, French, and German with atomic SharedPreferences locale sync.
  - **Theme Mode Switcher:** Custom Bottom Sheet for Dark, Light, and System Default appearance modes.

---

## 4. Technical Benefits & Performance Optimizations
- **Zero UI Freezing:** Asynchronous coroutines for database queries and synchronous atomic SharedPreferences commits for onboarding/language eliminate ANRs and UI jank.
- **Memory Efficiency:** Bitmap recycling and single-threaded camera executor ensure smooth 60fps camera preview and rendering performance.
- **Robust Error Handling:** Comprehensive `runCatching` blocks around file exports, intents, and barcode analysis prevent runtime crashes.
