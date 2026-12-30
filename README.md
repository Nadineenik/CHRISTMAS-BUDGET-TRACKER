# Christmas Budget Tracker 🎄

**English** | [Русский](README.ru.md)

A festive, offline-first Android app built with **Kotlin** and **Jetpack Compose** for planning and tracking holiday expenses—gifts, decorations, festive food, travel, entertainment, and more.

Created as part of the **Christmas Coding Challenge (Days 14–16)**.

![Kotlin](https://img.shields.io/badge/Kotlin-K2-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Persistence-Room_%2B_SharedPreferences-173F35?style=flat-square)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-D8B978?style=flat-square)

---

## ✨ Features

### 1. Budget Dashboard
- Hero seasonal budget card displaying **Total Budget**, **Spent**, **Remaining**, and a visual progress bar.
- Automatic **Over Budget** warning state when spending exceeds the planned limit.
- Recent expenses list with quick access to edit any entry or add a new purchase.
- Festive custom `Canvas` header accents (soft snowfall, hanging gold star, bauble ornament, and geometric snowflake).

### 2. Transactions Management
- **Live search** across expense titles and notes.
- **Sorting** by `Newest first`, `Highest first`, or `Lowest first`.
- **Category filter chips** (`All`, `Gifts`, `Decorations`, `Food`, `Travel`, `Entertainment`, `Other`).
- Inline note previews on transaction cards.
- **Swipe-left to delete** (`SwipeToDismissBox`) plus confirmation dialog option.
- Festive **Undo `Snackbar`** to restore deleted expenses immediately.

### 3. Add & Edit Expenses
- Full CRUD workflow backed by Room.
- Input validation preventing empty titles or zero/negative amounts.
- Category selection chips with matching icons and color tints.
- Material 3 `DatePicker` dialog and optional note field.
- Smooth keyboard UX with `adjustResize`, `.imePadding()`, auto-focus on new expense creation, and `Next` / `Done` / `Search` IME actions.

### 4. Interactive Holiday Analytics
- **Daily Safe-to-Spend**: calculates how much you can safely spend per day from your remaining budget until **December 25** (with countdown in the header).
- **Avg. Purchase** & **Top Category**: instant summary cards showing your average ticket size, total purchase count, and largest spending category.
- **Planned vs Actual**: 3-column summary (`Planned`, `Spent`, `Left` / `Over`) with an animated gradient utilization bar and status badge.
- **Interactive Category Share Donut Chart (`Canvas`)**:
  - Smooth reveal animation with rounded, segmented arcs.
  - Tap any slice (angle hit-testing via `atan2` + center reset via `hypot`) or legend row to highlight a category and inspect its amount, share percentage, and item count in the center.
- **Spending Timeline**: bar chart of recent active spending days (built with Compose layout components) highlighting the **Peak** spending day.
- **By Category Breakdown**: icon-enriched horizontal progress bars with purchase counts and percentage shares.

### 5. Budget Settings & CSV Export
- Editable seasonal budget limit with **live remaining-balance preview**.
- Multi-currency support: **USD (`$`)**, **EUR (`€`)**, **GBP (`£`)**, and **RUB (`₽`)**.
- **Local CSV Export** via Android Storage Access Framework (`CreateDocument`) — saves `christmas-budget-2026.csv` with no storage permissions required, complete with **UTF-8 BOM** and RFC-4180 field escaping for Excel and Google Sheets.

### 6. Custom Adaptive App Icon
- Festive vector adaptive icon (`ic_launcher` / `ic_launcher_round`) featuring a crimson-and-gold ornament on a Forest Green background.

---

## 📸 Screenshots

![Christmas Budget Preview](docs/screenshots/christmas-budget-preview.png)

| Dashboard | Transactions | Analytics |                             Settings                              |
| :---: | :---: | :---: |:-----------------------------------------------------------------:|
| <img src="docs/screenshots/dashboard.png" width="200" alt="Dashboard" /> | <img src="docs/screenshots/transactions.png" width="200" alt="Transactions" /> | <img src="docs/screenshots/analytics.png" width="200" alt="Analytics" /> | <img src="docs/screenshots/settings.png" width="200" alt="Settings" /> |

---

## 🎨 Visual Palette

| Role | Color | Hex |
| :--- | :--- | :--- |
| Primary (Forest Green) | Evergreen header & accents | `#173F35` |
| Primary Gradient (Deep Green) | Secondary header depth | `#245747` |
| Background (Cream) | Warm cozy app canvas | `#FFF8EC` |
| Surface Low | Soft card/input backdrop | `#F7F0E4` |
| Accent (Champagne) | Borders, highlights & badges | `#D8B978` |
| Action / Alert (Festive Crimson) | Primary CTAs & over-budget state | `#99443A` |
| Alert Accent (Warm Red) | Secondary error/chart tone | `#B85C50` |

---

## 🛠 Tech Stack & Architecture

- **Language**: Kotlin (K2)
- **UI**: Jetpack Compose + Material 3
- **Navigation**: Navigation Compose (4-tab bottom bar + contextual Add/Edit route)
- **Database**: Room (`ExpenseEntity`, `ExpenseDao`, `ExpenseDatabase`) with pre-seeded holiday sample data on first launch
- **Preferences**: `SharedPreferences` wrapped in `StateFlow` (`BudgetPreferences`)
- **Concurrency**: Kotlin Coroutines & `Flow` / `StateFlow`
- **Architecture**: Clean **MVVM** separated into `domain`, `data`, `presentation`, and `navigation`
- **Testing**: JUnit 4

### Key Technical Decisions
- **`Long` minor-unit money math**: All monetary values are stored and calculated in minor units (cents/kopecks) as `Long` to eliminate floating-point rounding drift.
- **Pragmatic chart rendering**:
  - The segmented **Donut Chart** uses `Canvas` with `pointerInput` / `detectTapGestures` angular hit-testing and mirrors selection state with the legend rows for easy touch targeting on narrow slices.
  - The **Spending Timeline** uses standard Compose `Row`/`Box` layout primitives so value labels and peak highlights stay crisp and flexible without manual bounding-box hit-testing.
- **Offline-first & permission-free export**: No accounts, servers, or cloud sync required; CSV export uses Android's system document picker (`ActivityResultContracts.CreateDocument`).

---

## 📂 Project Structure

```text
app/src/
├── main/java/com/nadinee/christmasbudgettracker/
│   ├── ChristmasBudgetApplication.kt
│   ├── MainActivity.kt
│   ├── data/
│   │   ├── local/            # ExpenseDao, ExpenseDatabase, ExpenseEntity
│   │   ├── preferences/      # BudgetPreferences (SharedPreferences + StateFlow)
│   │   └── repository/       # BudgetRepositoryImpl
│   ├── domain/
│   │   ├── model/            # Budget, Expense, ExpenseCategory
│   │   ├── repository/       # BudgetRepository interface
│   │   └── util/             # BudgetCalculator
│   ├── navigation/           # AppNavigation (NavHost, bottom bar, SnackbarHost)
│   ├── presentation/
│   │   ├── addexpense/       # AddEditExpenseScreen & ViewModel
│   │   ├── analytics/        # AnalyticsScreen & ViewModel
│   │   ├── components/       # FestiveComponents, CurrencyFormatter, CsvExporter
│   │   ├── dashboard/        # DashboardScreen & ViewModel
│   │   ├── settings/         # BudgetSettingsScreen & ViewModel
│   │   └── transactions/     # TransactionsScreen & ViewModel
│   └── ui/theme/             # Color, Theme, Type
└── test/java/com/nadinee/christmasbudgettracker/
    ├── BudgetCalculatorTest.kt
    ├── CsvExporterTest.kt
    └── CurrencyFormatterTest.kt
```

---

## 🚀 Getting Started

1. Clone this repository and open the Android project in **Android Studio**.
2. Sync Gradle and wait for dependencies to resolve.
3. Run the `app` configuration on an Android emulator or physical device.

> **Tip for Android Emulator users:** If the on-screen soft keyboard does not appear when tapping a text field, open the emulator's **Settings → System → Keyboard → Physical keyboard** and enable **Use on-screen keyboard**.

---

## 🧪 Running Unit Tests

Run local unit tests from Android Studio (`app/src/test/`) or via Gradle:

```bash
./gradlew testDebugUnitTest
```

| Test Suite | Coverage |
| :--- | :--- |
| `BudgetCalculatorTest` | Remaining balance, utilization %, average rounding, inclusive Dec 25 countdown, and daily safe-to-spend logic |
| `CurrencyFormatterTest` | Multi-currency formatting (`USD`, `EUR`, `GBP`, `RUB`), compact whole values, negatives, and UTC date round-trips |
| `CsvExporterTest` | UTF-8 BOM prefix, header structure, decimal formatting, and RFC-4180 CSV escaping |

---

## 🔮 Possible Next Improvements
- Tap-to-filter expenses directly from a day bar in **Spending Timeline** or a category slice in **Analytics**.
- CSV import / backup restore alongside export.
- Gift recipient checklist linked to the `Gifts` category.
- Home-screen widget showing remaining holiday budget and days until December 25.

---

Made with ☕ and holiday spirit as part of the **Christmas Coding Challenge**.
