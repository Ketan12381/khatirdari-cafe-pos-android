# Khatirdari Cafe — Offline POS & Billing Android App

A 100% native, offline-first **Point of Sale (POS) & Billing** Android application built for **Khatirdari Cafe** (*A Multi-cuisine Family Restaurant*) using **Kotlin**, **Jetpack Compose**, **Material 3**, **Room (SQLite)**, and **MVVM** architecture.

> **Cafe Details (Hardcoded on Every Invoice)**
> - **Name:** Khatirdari Cafe — *A Multi-cuisine Family Restaurant*
> - **Address:** Sco 18 Huda market, Sector 10a, Near Kadipur petrol pump, GURUGRAM
> - **Phone:** 9910923764, 8826283979

---

## Key Features

### 1. Mobile-First POS & Multi-Variant Menu
- **Pre-Seeded Menu (18 Categories, 90+ Items & Variants):** Automatically seeded on first launch via `MenuSeeder` (and upgrade-safe for new categories like `ADD ON`), including Veg/Non-Veg indicators and portion/variant pricing (`Half`, `Full`, `Qtr`, `Veg`, `Paneer`, `Chicken`, `2Pcs`/`4Pcs`/`6Pcs`, etc.).
- **Category Filter Chips & Instant Search:** Filter by category (`VEG STARTER`, `ROLL`, `PASTA`, `FRIED RICE`, `MOMOS`, `NON-VEG STARTER`, `NOODLES`, `VEG MAIN COURSE`, `BURGER`, `NON-VEG MAIN COURSE`, `RICE`, `BREADS`, `COLD BEVERAGES`, `BOWL COMBO`, `SOUP`, `THALI`, `SALAD & HOT BEVERAGES`, `ADD ON`) or search by item/variant name.
- **Quantity Steppers & Sticky Cart Bar:** Quick `+` / `−` steppers on every item card with a live sticky bottom cart bar that opens the Checkout Bottom Sheet.

### 2. Smart Checkout & Billing
- **Automatic Device Date & Time:** Stamps real-time system date/time (`dd MMM yyyy, hh:mm a`) automatically on every invoice.
- **Customer Auto-Complete:** Typing a customer's name or 10-digit phone number auto-suggests returning customers from the local Room database.
- **Live Flat / Percentage Discounts:** Toggle between Flat (`₹`) and Percentage (`%`) discounts with live `Subtotal − Discount = Final Payable` calculation.
- **Edit & Regenerate Bills:** Tap the **Edit** icon on any generated bill (right after checkout, in **Bills**, or in **Customers**) to reload items into the cart, add/remove items, and regenerate the updated invoice under the same invoice number (`KC-1001`, `KC-1002`, ...).

### 3. Lifetime Room (SQLite) CRM & Bill History
- **Customers (`CustomerEntity`):** Tracks `phoneNumber` (Primary Key), `customerName`, `totalVisits`, `totalSpent`, and `lastVisitDate` offline for the lifetime of the device.
- **Customer Order History & CSV Export:** Tap any customer card to view all their past orders and open individual bills, or export the full customer directory to `.csv` in `Documents/KhatirdariCafe_Invoices/`.
- **Past Bills (`InvoiceEntity`):** Searchable invoice history (`KC-1001`, `KC-1002`, ...); tap any bill to preview, print, share, upload, or edit it.

### 4. High-Resolution Branded Invoices, Printing & Sharing
- **High-Res Canvas Receipt Renderer:** Renders a crisp `1728px` (3× 80mm thermal width) receipt bitmap featuring the circular-clipped `khatirdari_logo.jpg` (`330×330` px with gold border), cafe header, itemized table, discount breakdown, bold final total, and footer.
- **Scoped Storage (`MediaStore`):** Automatically saves every generated invoice PNG to `Documents/KhatirdariCafe_Invoices/` on Android 10+ (and `Environment.DIRECTORY_DOCUMENTS` on Android 8–9).
- **Native Printing (`PrintManager`):** Converts the rendered invoice into a `PrintedPdfDocument` and opens the system Print / Bluetooth thermal printer dialog.
- **One-Tap WhatsApp Share:** Attaches the invoice PNG via `FileProvider` (`ACTION_SEND`) and targets the customer's 10-digit phone number directly in WhatsApp.
- **Google Drive & Email Daily Backup:** Upload individual or all today's bills directly to Google Drive (`ACTION_SEND_MULTIPLE`), email them to a configured address, or enable the 11:00 PM daily backup reminder (`DailyBackupReceiver`).

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| **Language** | Kotlin `1.9.22` |
| **UI** | Jetpack Compose (BOM `2024.02.00`), Material 3, Material Icons Extended |
| **Architecture** | MVVM (`AndroidViewModel` + `StateFlow`) |
| **Navigation** | Navigation Compose `2.7.7` |
| **Local Database** | Room `2.6.1` (SQLite) with KSP `1.9.22-1.0.17` |
| **Serialization** | Gson `2.10.1` |
| **Build System** | Gradle `8.5`, Android Gradle Plugin `8.2.2` |
| **SDK Targets** | `minSdk 26` (Android 8.0) / `targetSdk 34` (Android 14) / `compileSdk 34` |

---

## Project Structure

```text
KhatirdariCafePOS/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/
        │   ├── drawable/khatirdari_logo.jpg      # Cafe logo for invoices
        │   ├── drawable/ic_khatirdari_logo.xml   # Adaptive/launcher icon
        │   └── xml/file_paths.xml                # FileProvider paths
        └── java/com/khatirdaricafe/pos/
            ├── KhatirdariApp.kt                  # Database init & menu seeding
            ├── MainActivity.kt
            ├── data/
            │   ├── AppDatabase.kt
            │   ├── MenuSeeder.kt
            │   ├── dao/ (MenuItemDao, CustomerDao, InvoiceDao)
            │   ├── entity/ (MenuItemEntity, CustomerEntity, InvoiceEntity)
            │   └── repository/ (MenuRepository, CustomerRepository, InvoiceRepository)
            ├── model/ (CartItem, InvoiceItem)
            ├── ui/
            │   ├── navigation/AppNavigation.kt
            │   ├── theme/ (Color, Theme, Type)
            │   └── screens/
            │       ├── pos/ (PosScreen, PosViewModel)
            │       ├── checkout/CheckoutBottomSheet.kt
            │       ├── customers/ (CustomersScreen, CustomersViewModel)
            │       └── history/ (InvoiceHistoryScreen, InvoiceHistoryViewModel)
            └── util/
                ├── InvoiceRenderer.kt
                ├── PrintHelper.kt
                ├── ShareHelper.kt
                ├── CsvExporter.kt
                └── BackupHelper.kt
```

---

## Build Instructions

### Prerequisites
- **Android Studio** (Hedgehog 2023.1 or newer) with **Android SDK Platform 34** and **Build-Tools 34.0.0**
- **JDK 17+** (Android Studio's bundled JBR works out of the box)

### Build Debug APK via Terminal
**macOS / Linux:**
```bash
./gradlew assembleDebug
```

**Windows (PowerShell):**
```powershell
.\gradlew.bat assembleDebug
```

The compiled APK will be generated at:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### Build in Android Studio
1. Open the `KhatirdariCafePOS` folder in **Android Studio**.
2. Wait for Gradle sync to complete.
3. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

### Install on Android Device via ADB
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
