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

## GLOBAL USER-FACING TEXT STANDARD
All user-facing UI text across the entire application must follow:
- **Short + Clear + Basic English**: Use simple, standard English written for a normal, non-technical user.
- **No Explicit Instructional Text**: Never use "Tap...", "Click...", "Press...", or "Select..." when the UI action or button is already obvious.
- **No Redundant Explanations**: Avoid explaining obvious buttons, labels, and icons. Remove duplicated wording between headings, subtitles, and buttons.
- **No Complex Jargon / Technical Terms**: Never expose developer terminology, internal state names, metadata/payload details, serialization terms, or character counts in user-facing UI.
- **Single Clear Titles over Unnecessary Two-Word Titles**: Prefer concise one-word labels ("Notes", "Datasets", "Vibration", "Action items", "Time tracking", "App theme") unless two distinct concepts are genuinely required.
- **Concise Actions**: Prefer "Save", "Cancel", "Delete", "Edit", "Add note", "Choose file", "Import", "Export".
- **Consistent Terminology**: Keep terms uniform across all screens, dialogs, forms, empty states, settings, and the manual.

## GLOBAL NAVIGATION & TRANSITION STANDARD
- **Centralized System (`GlobalScreenTransitions.kt`)**: Every navigable screen, full-screen form, sub-screen, and contextual container MUST strictly use the centralized transition specifications in `GlobalScreenTransitions.kt`. No screen-specific ad-hoc transition overrides are permitted.
- **Directional Motion Rules**:
  - **Normal Page Navigation (Forward)**: New page slides IN from the RIGHT (`RIGHT-IN`, entering page slides in from +100% width with fade-in; previous page exits to -25% with fade-out).
  - **Back Navigation (Reverse)**: Current page slides OUT toward the RIGHT (`RIGHT-OUT`, current page slides out to +100% with fade-out; previous page returns from -25% with fade-in).
  - **Creation / Full-Screen Forms**: Opening an entity creation/edit form (Task, Habit, Goal, Reminder, Event, Area, Journal Notepad) slides UP from the BOTTOM (`BOTTOM-IN`). Cancelling, saving, or navigating back slides DOWN toward the BOTTOM (`BOTTOM-OUT`).
  - **Root Bottom Navigation**: Top-level destination switching uses directional horizontal slide (`forwardSlideTransition` / `backwardSlideTransition`) based on navigation direction.
  - **Sub-Screen Navigation**: Internal screen navigation (e.g. Tags List -> Tag Detail, User Guide Index -> Topic Detail, Reminder Sub-screens) MUST use `GlobalScreenTransitions.subScreenTransitionSpec` (RIGHT-IN on open, RIGHT-OUT on back).
- **Universal Timing & Easing Standard**:
  - Standard Page Transition: `280ms` with `FastOutSlowInEasing`.
  - Full-Screen Form Enter/Exit: `300ms` / `260ms` with `FastOutSlowInEasing`.
  - Contextual Action Bars: `280ms` slide vertically + fade.
- **Edge-to-Edge & State Integrity**: All transitions must preserve seamless edge-to-edge window insets, system bar contrasts, and scroll positions without double-animation, white/black flashes, or layout resizing.
- **Automatic Inheritance**: Any new screen, view, or form created in the project MUST inherit this global transition system automatically.

## HARDWARE BUTTON & POWER BUTTON ALARM MUTING STANDARD
- **Instant Mute Without State Change**: Whenever an alarm or reminder is ringing (whether foreground, background, or locked screen), pressing any hardware volume button (Volume Up, Volume Down, Mute) or the Power/Lock button MUST instantly silence audio playback and vibration.
- **Strict State Preservation**: Stopping the ringtone must NEVER complete, dismiss, snooze, or change the reminder's status, and must never dismiss the notification. Notification actions (Complete, Snooze, Dismiss, Complete + Task, Skip) must remain fully interactive and accessible in the notification shade.
- **Multi-Layer Detection**: Implemented via:
  1. `ContentObserver` on `Settings.System.CONTENT_URI` to capture volume button adjustments globally in real time.
  2. Broadcast receiver for `VOLUME_CHANGED_ACTION`, `ACTION_SCREEN_OFF`, `ACTION_SCREEN_ON`, `ACTION_CLOSE_SYSTEM_DIALOGS`, and `ACTION_USER_PRESENT` registered with `RECEIVER_EXPORTED`.
  3. Key event interception (`dispatchKeyEvent`, `onKeyDown`, `onKeyUp`) for `KEYCODE_VOLUME_UP`, `KEYCODE_VOLUME_DOWN`, `KEYCODE_VOLUME_MUTE`, `KEYCODE_POWER`, and `KEYCODE_HEADSETHOOK` in `MainActivity` and `FullScreenReminderActivity`.
  4. Activity lifecycle and window focus hooks (`onWindowFocusChanged(false)`, `onStop()`) in `FullScreenReminderActivity`.
