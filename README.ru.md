# Christmas Budget Tracker 🎄

[English](README.md) | **Русский**

Уютное праздничное Android-приложение на **Kotlin** и **Jetpack Compose** для планирования и учёта новогодних и рождественских расходов: подарков, декора, праздничного стола, поездок и развлечений. Работает полностью локально (offline-first).

Создано в рамках **Christmas Coding Challenge (Days 14–16)**.

![Kotlin](https://img.shields.io/badge/Kotlin-K2-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Persistence-Room_%2B_SharedPreferences-173F35?style=flat-square)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-D8B978?style=flat-square)

---

## ✨ Возможности

### 1. Главный экран (Dashboard)
- Карточка сезонного бюджета с отображением **общего бюджета**, **потраченной суммы**, **остатка** и прогресс-бара.
- Автоматическое состояние **Over Budget** (перерасход), если траты превысили лимит.
- Лента последних покупок с быстрым переходом к редактированию или добавлению нового расхода.
- Праздничные элементы в шапках на `Canvas` (мягкий снегопад, звёздочка, ёлочный шарик и геометрическая снежинка).

### 2. Список покупок (Transactions)
- **Живой поиск** по названиям расходов и заметкам.
- **Сортировка**: `Newest first`, `Highest first`, `Lowest first` (сначала новые / самые дорогие / самые дешёвые).
- **Фильтры по категориям** (`All`, `Gifts`, `Decorations`, `Food`, `Travel`, `Entertainment`, `Other`).
- Отображение превью заметки прямо в карточке покупки.
- **Свайп влево для удаления** (`SwipeToDismissBox`) + подтверждение через диалог.
- Праздничный **`Snackbar` с кнопкой Undo** для мгновенного восстановления удалённой записи.

### 3. Добавление и редактирование расходов
- Полный CRUD с сохранением в Room.
- Валидация ввода: нельзя сохранить пустое название, нулевую или отрицательную сумму.
- Выбор категории с соответствующими иконками и цветами, системный Material 3 `DatePicker` и необязательная заметка.
- Удобная работа с клавиатурой: `adjustResize`, `.imePadding()`, автофокус при создании нового расхода и переходы по полям кнопками `Next` / `Done` / `Search`.

### 4. Интерактивная аналитика (Holiday Analytics)
- **Daily Safe-to-Spend**: расчёт безопасного дневного лимита из остатка бюджета до **25 декабря** (с обратным отсчётом дней в заголовке).
- **Avg. Purchase** и **Top Category**: средний чек, общее количество покупок и самая затратная категория.
- **Planned vs Actual**: сводка в 3 колонки (`Planned`, `Spent`, `Left` / `Over`), градиентный прогресс-бар и бейдж статуса.
- **Интерактивный Donut-график (`Canvas`)**:
  - Плавная анимация появления со скруглёнными зазорами между секторами.
  - Нажатие на любой сектор (определение угла через `atan2`, сброс тапом в центр через `hypot`) или строку легенды подсвечивает категорию и показывает её сумму, долю и количество покупок в центре диаграммы.
- **Spending Timeline**: столбиковая диаграмма трат по последним активным дням (сделана на стандартных Compose-компонентах) с выделением **пикового дня**.
- **By Category**: детальная разбивка с иконками категорий, количеством покупок, долей в процентах и прогресс-барами.

### 5. Настройки бюджета и экспорт в CSV
- Редактирование общего сезонного бюджета с **живым предпросмотром остатка**.
- Поддержка валют: **USD (`$`)**, **EUR (`€`)**, **GBP (`£`)**, **RUB (`₽`)**.
- **Локальный экспорт в CSV** через системный Storage Access Framework (`CreateDocument`) — сохраняет `christmas-budget-2026.csv` без запроса лишних разрешений, с **UTF-8 BOM** и экранированием полей по RFC-4180 для корректного открытия в Excel и Google Таблицах.

### 6. Адаптивная иконка приложения
- Векторная адаптивная иконка (`ic_launcher` / `ic_launcher_round`) с ало-золотым ёлочным шариком на тёмно-зелёном фоне.

---

## 📸 Скриншоты

![Превью Christmas Budget](docs/screenshots/christmas-budget-preview.png)

|                                Dashboard                                 | Transactions | Analytics | Settings |
|:------------------------------------------------------------------------:| :---: | :---: | :---: |
| <img src="docs/screenshots/dashboard.png" width="200" alt="Dashboard" /> | <img src="docs/screenshots/transactions.png" width="200" alt="Transactions" /> | <img src="docs/screenshots/analytics.png" width="200" alt="Analytics" /> | <img src="docs/screenshots/settings.png" width="200" alt="Settings" /> |

---

## 🎨 Цветовая палитра

| Роль | Описание | HEX |
| :--- | :--- | :--- |
| Primary (Forest Green) | Основной еловый цвет шапок и акцентов | `#173F35` |
| Primary Gradient (Deep Green) | Дополнительная глубина градиента | `#245747` |
| Background (Cream) | Тёплый кремовый фон | `#FFF8EC` |
| Surface Low | Подложка карточек и полей ввода | `#F7F0E4` |
| Accent (Champagne) | Рамки, выделения и бейджи | `#D8B978` |
| Action / Alert (Festive Crimson) | Главные кнопки и статус перерасхода | `#99443A` |
| Alert Accent (Warm Red) | Вторичный акцент и цвет на графиках | `#B85C50` |

---

## 🛠 Стек и архитектура

- **Язык**: Kotlin (K2)
- **UI**: Jetpack Compose + Material 3
- **Навигация**: Navigation Compose (нижняя панель на 4 вкладки + экран добавления/редактирования)
- **База данных**: Room (`ExpenseEntity`, `ExpenseDao`, `ExpenseDatabase`) с предзаполненными тестовыми расходами при первом запуске
- **Настройки**: `SharedPreferences` с реактивным `StateFlow` (`BudgetPreferences`)
- **Асинхронность**: Kotlin Coroutines & `Flow` / `StateFlow`
- **Архитектура**: чистый **MVVM** со слоями `domain`, `data`, `presentation` и `navigation`
- **Тестирование**: JUnit 4

### Ключевые технические решения
- **Денежные расчёты в `Long`**: все суммы хранятся и считаются в минимальных единицах (центах/копейках), чтобы избежать ошибок округления чисел с плавающей точкой (`Double`/`Float`).
- **Гибридный подход к графикам**:
  - Сегментированный **Donut-график** реализован на `Canvas` с `pointerInput` / `detectTapGestures` и расчётом попадания по углу, при этом то же состояние связано со строками легенды для удобного нажатия на узкие сектора.
  - **Spending Timeline** построен на обычных Compose-элементах (`Row` / `Box`), чтобы подписи сумм и выделение пикового дня выглядели чётко и не требовали ручного hit-testing по прямоугольникам.
- **Offline-first и экспорт без разрешений**: нет серверов, авторизации и облачной синхронизации; CSV сохраняется через системный диалог (`ActivityResultContracts.CreateDocument`).

---

## 📂 Структура проекта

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
│   │   ├── repository/       # Интерфейс BudgetRepository
│   │   └── util/             # BudgetCalculator
│   ├── navigation/           # AppNavigation (NavHost, нижнее меню, SnackbarHost)
│   ├── presentation/
│   │   ├── addexpense/       # AddEditExpenseScreen и ViewModel
│   │   ├── analytics/        # AnalyticsScreen и ViewModel
│   │   ├── components/       # FestiveComponents, CurrencyFormatter, CsvExporter
│   │   ├── dashboard/        # DashboardScreen и ViewModel
│   │   ├── settings/         # BudgetSettingsScreen и ViewModel
│   │   └── transactions/     # TransactionsScreen и ViewModel
│   └── ui/theme/             # Color, Theme, Type
└── test/java/com/nadinee/christmasbudgettracker/
    ├── BudgetCalculatorTest.kt
    ├── CsvExporterTest.kt
    └── CurrencyFormatterTest.kt
```

---

## 🚀 Как запустить

1. Склонируйте репозиторий и откройте Android-проект в **Android Studio**.
2. Выполните Gradle Sync и дождитесь загрузки зависимостей.
3. Запустите конфигурацию `app` на эмуляторе или физическом устройстве.

> **Подсказка для эмулятора Android Studio:** если при нажатии на текстовое поле не появляется экранная клавиатура, откройте внутри эмулятора **Settings → System → Keyboard → Physical keyboard** и включите **Use on-screen keyboard**.

---

## 🧪 Unit-тесты

Запуск тестов из Android Studio (`app/src/test/`) или через Gradle:

```bash
./gradlew testDebugUnitTest
```

| Тестовый класс | Что проверяет |
| :--- | :--- |
| `BudgetCalculatorTest` | Расчёт остатка, процента бюджета, округление среднего чека, отсчёт дней до 25 декабря и дневной лимит |
| `CurrencyFormatterTest` | Форматирование валют (`USD`, `EUR`, `GBP`, `RUB`), компактные целые суммы, отрицательные значения и конвертация UTC-дат |
| `CsvExporterTest` | Наличие UTF-8 BOM, заголовки, формат сумм и экранирование полей по RFC-4180 |

---

## 🔮 Идеи для развития
- Фильтрация списка покупок по клику на столбец в **Spending Timeline** или сектор в **Analytics**.
- Импорт CSV / восстановление из резервной копии.
- Чек-лист подарков по получателям внутри категории `Gifts`.
- Виджет на главный экран с остатком бюджета и счётчиком дней до 25 декабря.

---

Сделано с ☕ и праздничным настроением в рамках **Christmas Coding Challenge**.
