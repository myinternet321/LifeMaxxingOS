# Project Guidelines & Persistent Rules

## APK Build & Output Management
- **Always Clean & Update Outputs**: On builds and updates, clean up stale APK artifacts in root and `dist/` directories.
- **Synchronized APK Artifacts**: Ensure the latest compiled debug APK from Gradle (`app/build/outputs/apk/debug/app-debug.apk` or `.build-outputs/app-debug.apk`) is placed in:
  - `./LifeMaxxingOS.apk`
  - `./dist/LifeMaxxingOS.apk`
  - `./dist/LifeMaxxingOS-debug.apk`
  This ensures any direct download or export from the file tree receives the latest compiled build.
- **Version Tracking**: Increment `versionCode` and `versionName` in `app/build.gradle.kts` when delivering feature updates so APK upgrades install cleanly without caching issues.

## Schema, Database, Prompts & User Guide Synchronization (MANDATORY)
- **Room Database Version & Migration**: Whenever any entity or database structure in `Entities.kt` / `AppDatabase.kt` changes (adding, removing, or modifying columns/tables), ALWAYS increment the `@Database(version = ...)` in `AppDatabase.kt` and add a lossless `Migration` so existing installs upgrade without crashing or losing data.
- **Data IO & AI Schema Prompts**: Whenever data models or fields change, ALWAYS update `DataIOManager.kt` across all 5 layers:
  1. JSON & CSV Import parsers (`validateAndParseJson`, `validateAndParseCsv`)
  2. JSON & CSV Exporters (`exportJson`, `exportCsvBundle`, `exportRemindersJson`, `exportRemindersCsv`)
  3. Sample templates (`getSampleJsonTemplate`, `getSampleCsvTemplate`, `getSampleRemindersJsonTemplate`)
  4. AI Prompts (`getMasterPromptForAI`, `getMasterPromptForRemindersAI`)
  5. Canonical Schema Guide (`getCompleteSchemaDocumentation`)
- **In-App User Guide (`GuideContent.kt`)**: Whenever features, settings, options, or data schemas are added, modified, or removed, ALWAYS update the corresponding chapters, options, and examples in `GuideContent.kt` so the manual stays 100% accurate.

## GLOBAL NAVIGATION & TRANSITION STANDARD
- **Centralized System (`GlobalScreenTransitions.kt`)**: Every navigable screen, full-screen form, sub-screen, and contextual container MUST strictly use the centralized transition specifications in `GlobalScreenTransitions.kt`. No screen-specific ad-hoc transition overrides are permitted.
- **Directional Motion Rules**:
  - **Normal Page Navigation (Forward)**: New page slides IN from the RIGHT (`RIGHT-IN`, entering page slides in from +100% width with fade-in; previous page exits to -25% with fade-out).
  - **Back Navigation (Reverse)**: Current page slides OUT toward the RIGHT (`RIGHT-OUT`, current page slides out to +100% with fade-out; previous page returns from -25% with fade-in).
  - **Creation / Full-Screen Forms**: Opening an entity creation/edit form (Task, Habit, Goal, Reminder, Event, Area, Journal Notepad) slides UP from the BOTTOM (`BOTTOM-IN`). Cancelling, saving, or navigating back slides DOWN toward the BOTTOM (`BOTTOM-OUT`).
  - **Root Bottom Navigation**: Top-level destination switching (Dashboard, Calendar, Tasks, Reminders, More) uses standard cross-fade (`fadeIn` + `fadeOut`) with coordinated easing, preventing layout flashes or artificial horizontal jumps.
  - **Sub-Screen Navigation**: Internal screen navigation (e.g. Tags List -> Tag Detail, User Guide Index -> Topic Detail, Reminder Sub-screens) MUST use `GlobalScreenTransitions.subScreenTransitionSpec` (RIGHT-IN on open, RIGHT-OUT on back).
- **Universal Timing & Easing Standard**:
  - Standard Page Transition: `280ms` with `FastOutSlowInEasing`.
  - Full-Screen Form Enter/Exit: `300ms` / `260ms` with `FastOutSlowInEasing`.
  - Root Crossfade: `220ms` in / `160ms` out.
  - Contextual Action Bars: `280ms` slide vertically + fade.
- **Edge-to-Edge & State Integrity**: All transitions must preserve seamless edge-to-edge window insets, system bar contrasts, and scroll positions without double-animation, white/black flashes, or layout resizing.
- **Automatic Inheritance**: Any new screen, view, or form created in the project MUST inherit this global transition system automatically.

