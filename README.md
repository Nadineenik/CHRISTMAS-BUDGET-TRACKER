# Christmas Budget Tracker 🎄

A cozy, festive Android app built with **Kotlin** and **Jetpack Compose** for planning and tracking holiday spending across gifts, decorations, food, travel, and seasonal events.

## Features

- **Budget Overview (Dashboard)**
    - Hero seasonal budget card with live spent/remaining balance and animated progress bar.
    - Clear over-budget warning state when spending exceeds the planned limit.
    - Recent expenses feed with quick edit and one-tap add shortcut.
- **Expenses & Quick Actions (Transactions)**
    - Instant search across expense titles and notes, plus inline note previews.
    - Sorting (`Newest first`, `Highest first`, `Lowest first`) and category filter chips.
    - Swipe-left to delete with a festive **Undo** Snackbar and delete confirmation option.
- **Add & Edit Expenses**
    - Positive-amount validation, title validation, category selection chips, Material 3 `DatePicker`, and optional notes.
    - Smart keyboard navigation (`Next` between fields, IME padding, auto-focus on new expense).
- **Holiday Analytics**
    - Planned vs. Actual utilization bar, Category Share donut chart, and By Category bar breakdown.
    - Key insights: **Avg. Purchase**, **Top Category**, and **Daily Safe-to-Spend** countdown until December 25.
- **Budget Settings & CSV Export**
    - Editable total seasonal budget with live remaining-balance preview.
    - Multi-currency support (`USD $`, `EUR €`, `GBP £`, `RUB ₽`).
    - Local **CSV export** via Storage Access Framework (`christmas-budget-2026.csv`) with UTF-8 BOM for Excel/Sheets compatibility.

## Tech Stack & Architecture

- **Language**: Kotlin (K2)
- **UI**: Jetpack Compose + Material 3 (`Canvas` charts & festive ornaments, custom Forest Green / Cream / Champagne / Crimson theme)
- **Navigation**: Navigation Compose (4-tab bottom bar + contextual Add/Edit screen)
- **Persistence**: Room (`ExpenseEntity`, `ExpenseDao`, `ExpenseDatabase`) + `SharedPreferences` (`BudgetPreferences`) — 100% local-first, no login required
- **Architecture**: Clean MVVM (`domain`, `data`, `presentation`, `navigation`) with `StateFlow` and `Long` minor-unit (cents) monetary math

## Running Unit Tests

Run local unit tests from Android Studio (`test/` source set) or via Gradle:

```bash
./gradlew testDebugUnitTest
```

Covered suites:
- `BudgetCalculatorTest` — remaining balance, utilization %, average rounding, Christmas countdown, and daily safe-to-spend logic.
- `CurrencyFormatterTest` — multi-currency formatting, compact whole amounts, and UTC date round-trips.
- `CsvExporterTest` — UTF-8 BOM, header format, decimal formatting, and RFC-4180 CSV escaping.
