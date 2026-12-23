# Expense Manager (حساب‌کتاب)

A modern personal expense, income, debt/receivable, and bank SMS manager Android app built with **Kotlin** and **Jetpack Compose** (Material 3).

## Key Features
- **Dual Visual Themes (Live Switch):**
  - **Soft Pastel (پاستل نرم):** Warm lavender & gold hero cards, pastel tiles, striped progress bars, and a floating pill dock.
  - **Dark Bento (دارک لوکس):** Obsidian surfaces with coral/gold/emerald/violet bento cards and a 3D-style wallet hero card.
- **Custom Persian Typography:** Bundled **Mikhak DS1 (`میخک`)** and **Estedad (`استعداد`)** fonts with full RTL layout and toggleable Persian/English digits & Toman/Rial units.
- **Click-First Transaction Entry:** Tactile on-screen numpad, one-tap additive amount chips (`+10K` to `+1M`), preset title & person chips, and 5 transaction types (**Expense**, **Income**, **Receivable**, **Debt**, **Transfer**).
- **Persian Bank SMS Parser:** Reads bank SMS messages (or pasted SMS / sample tests), filters OTP codes, detects bank & card last-4 digits, converts Rial to Toman, and lets you import in 1 tap.
- **Receipt Photo Capture & Gallery:** Take receipt photos via `FileProvider` camera or pick from gallery, view inline thumbnails, and zoom full-screen.
- **Debt & Receivable Tracking:** Separate open/settled lists with 1-tap settlement (`تسویه ✓`) and optional account cashflow sync.
- **Jalali (Shamsi) Calendar & Analytics:** Custom Jalali date picker, monthly filters, animated semi-circular health gauge, smooth Bezier spline chart, multi-color capsule bar chart, and category donut chart.
- **Monthly Budgets & Offline Backups:** Category spending caps with progress indicators, Excel-compatible UTF-8 BOM CSV export, and full JSON backup/restore.

## Tech Stack
- **Language:** Kotlin 2.0
- **UI:** Jetpack Compose + Material 3 + Custom Canvas Graphics & Spring Animations
- **Database:** Room (`SQLite`) with Coroutines & `Flow`
- **Build:** Gradle 8.8 / AGP 8.5.2 / `compileSdk 35` / `minSdk 26`

## Build & Test
```bash
gradle testDebugUnitTest assembleDebug
```
