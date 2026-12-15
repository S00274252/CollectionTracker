# Collection Tracker

An Android app for keeping track of anything you collect: trading cards, sneakers, vinyl, Lego sets and more. Photograph each item, record its condition and value, shake your phone for a random pick, hide prices when someone looks over your shoulder, and get a weekly summary of your collection.

Built with **Kotlin** and **Jetpack Compose** using **Material 3**, for the Mobile Applications module.

| | |
|---|---|
| **GitHub repository** | https://github.com/S00274252/CollectionTracker |
| **Clickable prototype** | https://canva.link/pdul5zc2whmd9wm |
| **Student** | S00274252 Roman Ilkevych|

---

## Features

| Feature | Description |
|---|---|
| **Collection list** | All items with photo thumbnail, category, condition badge and value. A summary card shows the item count and total value. Live search by name or category. |
| **Full CRUD (Room)** | Add, view, edit and delete items. Data is saved locally and survives app restarts. |
| **Validated form** | Required fields, numeric value check (accepts both `25.50` and `25,50`), category quick-pick chips, condition selector and a "Discard changes?" dialog on cancel or back. |
| **CameraX photos** | Live camera preview, photo capture, a Retake / Use photo review step, and the photo shown on the list, detail and form screens. Unused photo files are cleaned up automatically. |
| **Shake to shuffle** (accelerometer) | Shake the phone to see a random item from your collection in a bottom sheet. The same pick is also available from the 🔀 button in the top bar. |
| **Hide-value privacy mode** (proximity sensor) | Cover the top of the phone or place it face-down and every price changes to `€ •••`. Values come back 3 seconds after uncovering. Can be switched on or off in Settings. |
| **Weekly summary** (WorkManager) | A notification every Sunday at 18:00 with the number of items and total value. Opt-in, with a "Send summary now" button for testing. Values are hidden on the lock screen. |
| **Light and dark themes** | System, Light or Dark, chosen in Settings and saved with DataStore. |
| **Portrait and landscape** | Every screen adapts at 600 dp and wider: a grid on the list, two-pane detail and form screens, and the camera button moves to the side. |

---

## Screens

```
Collection List (start)
 ├─► Item Detail (itemId) ──► Add/Edit (itemId) ──► Camera
 ├─► Add/Edit (new item) ─────────────────────────► Camera
 └─► Settings
```

| Screen | Purpose | CRUD |
|---|---|---|
| Collection List | Browse, search, shuffle, summary | Read (+ Create for demo items) |
| Item Detail | Full item info and photo | Read, Delete |
| Add / Edit Item | Form for a new or existing item | Create, Update |
| Camera | CameraX preview, capture and review | — |
| Settings | Theme, privacy mode, weekly summary | — |

---

## Tech stack

| Area | Library | Version |
|---|---|---|
| Language | Kotlin | 2.2.10 |
| UI | Jetpack Compose (BOM) + Material 3 | 2026.02.01 |
| Navigation | Navigation Compose (`NavHost`, `NavController`) | 2.9.8 |
| Database | Room (with KSP) | 2.8.5 |
| State | ViewModel, StateFlow, `collectAsStateWithLifecycle` | Lifecycle 2.6.1 |
| Camera | CameraX (`camera-core`, `camera2`, `lifecycle`, `compose`) | 1.6.2 |
| Settings storage | DataStore Preferences | 1.2.0 |
| Background work | WorkManager | 2.12.0 |
| Testing | JUnit 4, kotlinx-coroutines-test, Compose UI Test | — |

**SDK levels:** `minSdk 24` (Android 7.0), `targetSdk 37`, `compileSdk 37.1`
**Build:** Android Gradle Plugin 9.5.2, Gradle Kotlin DSL with a version catalog (`gradle/libs.versions.toml`)

---

## Architecture

The app follows **MVVM** with **unidirectional data flow**: screens display state from a ViewModel and send events back to it. They never change data directly.

```
Room ──Flow──► Repository ──Flow──► ViewModel ──StateFlow<UiState>──► Composable screen
                                       ▲                                     │
                                       └─────────── events (clicks, input) ──┘
```

- **Repository interfaces** (`ItemRepository`, `SettingsRepository`, `SummaryScheduler`), so tests can swap in fakes.
- **Manual dependency injection:** `CollectionTrackerApp` → `AppContainer` → `AppViewModelProvider.Factory` → ViewModels. No Hilt needed.
- **Stateful / stateless split:** each screen has a `...Screen` (gets the ViewModel) and a `...Content` (pure UI). The `...Content` functions are used in previews and UI tests.
- **Only the item ID is passed between screens.** ViewModels read it from `SavedStateHandle` and load the rest from Room.

### Project structure

```
app/src/main/java/com/example/collectiontracker/
├── CollectionTrackerApp.kt      Application class, owns the AppContainer
├── MainActivity.kt              Single activity: theme, proximity privacy, NavHost
├── data/
│   ├── AppContainer.kt          Manual dependency injection
│   ├── ItemRepository.kt        Repository interface
│   ├── OfflineItemRepository.kt Room-backed repository
│   ├── SettingsRepository.kt    Settings interface + UserSettings
│   ├── DataStoreSettingsRepository.kt
│   ├── PhotoStorage.kt          Save / load / delete photo files
│   └── local/                   Room: entity, enum, DAO, database, demo data
├── sensors/
│   ├── ShakeDetector.kt         Accelerometer shake maths
│   ├── ShakeEffect.kt           Lifecycle-aware shake listener
│   └── ProximitySensor.kt       Lifecycle-aware proximity listener
├── work/
│   ├── WeeklySummaryWorker.kt   CoroutineWorker
│   ├── SummaryScheduler.kt      Schedule / cancel / run now
│   └── SummaryNotification.kt   Channel, permission, notification
└── ui/
    ├── navigation/              Screen routes (sealed class) + AppNavHost
    ├── screens/                 list, detail, edit, camera, settings (+ ViewModels)
    ├── components/              AppTopBar, ConditionBadge, ItemPhoto
    ├── theme/                   Colours, typography, shapes, spacing, ThemeMode
    └── util/                    Formatters, privacy (displayValue), layout breakpoint
```

---

## Data layer (Room)

Table **`items`** (entity `CollectionItem`):

| Column | Type | Notes |
|---|---|---|
| `id` | `Long` | Primary key, auto-generated |
| `name` | `String` | Required |
| `category` | `String` | Required, e.g. Trading cards |
| `item_value` | `Double` | Value in euro |
| `condition` | `ItemCondition` | Enum stored as text: MINT, GOOD, FAIR, POOR |
| `photo_path` | `String?` | Path to the CameraX photo in private app storage |
| `notes` | `String` | Optional |
| `date_added` | `Long` | Timestamp in milliseconds |

`ItemDao` provides `getAllItems()` (Flow, newest first), `getItem(id)` (Flow), `insert`, `update`, `delete`, plus `getRandomItem(excludeId)`, `getItemCount()` and `getTotalValue()` for shuffle and the weekly summary.

---

## Sensors

| Sensor | Used for | How |
|---|---|---|
| **Accelerometer** (`TYPE_ACCELEROMETER`) | Shake to shuffle | g-force = √(x² + y² + z²) / 9.81. A reading above **2.5 g** counts as a shake, with a **1 second cooldown**. Only listens while the List screen is visible. |
| **Proximity** (`TYPE_PROXIMITY`) | Hide-value privacy mode | Covered (less than 5 cm, or the sensor's "near" reading) hides all prices at once. Values reappear 3 seconds after uncovering. Only listens in the foreground and when the setting is on. |

Both sensors are registered with `LifecycleResumeEffect`, so they turn off when the app is in the background. Both features handle devices that don't have the sensor.

---

## Background work (WorkManager)

| | |
|---|---|
| **Purpose** | A weekly overview of collection size and value, without opening the app |
| **Trigger** | The user turns on "Weekly summary" in Settings (turning it off cancels it). "Send summary now" runs it once. |
| **Constraints** | Battery not low |
| **Scheduling** | `PeriodicWorkRequest` every 7 days, first run next Sunday at 18:00. Unique work with `KEEP`, so it's never duplicated. Survives app close and phone restart, and retries up to 3 times. |

The Android 13+ notification permission is requested only when the feature is switched on.

---

## Getting started

### Requirements
- A recent stable version of Android Studio
- Android SDK Platform **37.1** (install from **Tools → SDK Manager → SDK Platforms**, with **Show Package Details** ticked)
- An emulator or device running Android 7.0 (API 24) or newer

### Build and run
1. Clone the repository:
   ```bash
   git clone https://github.com/S00274252/CollectionTracker.git
   ```
2. Open the folder in Android Studio and wait for the Gradle sync to finish.
3. Select an emulator or connected device and press **Run ▶**.
4. On first launch, tap **Load demo items** to fill the collection with sample data.

### Testing sensors on the emulator
Open **⋯ Extended Controls → Virtual sensors**, or use the Terminal:

```bash
# Shake (about 3.2 g), then back to rest
adb emu sensor set acceleration 30:0:9.8
adb emu sensor set acceleration 0:9.8:0

# Cover / uncover the proximity sensor
adb emu sensor set proximity 0
adb emu sensor set proximity 5
```

The emulator's back camera shows a virtual 3D room, which works for testing photo capture.

---

## Testing

**46 automated tests** across three levels:

| Level | Location | What is tested | Count |
|---|---|---|---|
| Local unit tests | `app/src/test` | Form validation and value parsing, shake maths, proximity logic, weekly scheduling maths, notification text, List and Add/Edit ViewModels with a fake repository | 30 |
| Instrumented tests | `app/src/androidTest` | Room DAO against an in-memory database (create, read, update, delete, totals, random item) | 6 |
| Compose UI tests | `app/src/androidTest` | List screen (items, click, empty state, no results, privacy mask) and Add/Edit form (errors, typing, chips, save, discard dialog) | 10 |

Run them with:

```bash
./gradlew testDebugUnitTest           # unit tests, no emulator needed
./gradlew connectedDebugAndroidTest   # instrumented + UI tests, emulator running in portrait
```

On Windows use `.\gradlew` instead of `./gradlew`.

HTML reports:
- `app/build/reports/tests/testDebugUnitTest/index.html`
- `app/build/reports/androidTests/connected/debug/index.html`

CameraX capture, real sensor hardware and WorkManager timing were tested manually using the emulator's virtual sensors, `adb emu sensor`, "Send summary now" and the Background Task Inspector.

---

## Development history

The app was built incrementally, one commit per feature:

1. Material 3 theme with light/dark colours
2. Navigation Compose with empty screens
3. Room entity, DAO and database
4. Collection List screen with ViewModel
5. Add/Edit form with validation, detail screen and delete
6. CameraX photo capture
7. Shake-to-shuffle with the accelerometer
8. Proximity hide-value mode and settings saved with DataStore
9. WorkManager weekly summary notification
10. Landscape layouts
11. Unit and UI tests

---

## Known limitations

- The value is stored in euro only; there is no currency selection.
- Photos are stored only on the device and are not backed up.
- The database uses destructive migration, so changing the schema version clears existing data (fine for development, not for a released app).
- The weekly summary time is fixed at Sunday 18:00.
