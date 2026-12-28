# Project Guidelines & Persistent Rules

This is the canonical shared instruction document for all project agents. Read it
before planning, editing, testing, or reviewing. Agent roles and workflow entry
points are documented in [the agent guide](docs/agents/README.md); those files
define responsibilities, not alternative project standards.

## Architecture & Development Boundaries

- This is a single-module Android application (`:app`), not a web application or
  a multi-module architecture. Dependencies and plugins use
  `gradle/libs.versions.toml`; use the checked-in Gradle wrapper.
- Production Kotlin is under `app/src/main/java/com/example/`.
  `MainActivity.kt` wires application state, screens, callbacks, and navigation.
  `ui/viewmodel/LifeMaxxingViewModel.kt` owns application state and operations;
  `data/repository/LifeMaxxingRepository.kt` connects domain models and Room.
  `data/local/` contains entities, DAO, database, migrations, and date utilities.
  `data/model/`, `data/preferences/`, and `data/io/` own domain data, settings,
  and import/export respectively.
- `ui/screens/` contains production screens, with calendar, analytics, and guide
  subdirectories. `ui/designsystem/screens/` also exists: do not assume these
  alternate views are production replacements. Trace the actual call site first.
- Shared UI exists in `ui/components/`, `ui/components/library/` (atomic,
  composite, layout, specialized), and `ui/designsystem/components/`. Search all
  three before adding a component. Similar names do not prove identical behavior.
  Do not reorganize or merge these layers as part of unrelated work.
- **Protected behavior requires explicit user approval before modification:**
  ViewModels, repositories, domain models, Room/DAO/schema/migrations, preferences,
  data import/export, scheduling, receivers/services, reminder lifecycle/audio,
  analytics/calculation/date/filter/sort logic, and state-changing callbacks.
  Protection follows behavior even when the code is inside a screen or component.
  Reading and testing are allowed; an architecture recommendation is not approval.
  Report the exact files, reason, risk, and tests when requesting approval.
- Inspect the dirty worktree before starting. Preserve pre-existing tracked and
  untracked work. Do not reset, overwrite, commit, install, or publish unrelated
  changes. Setup/validation of agents alone must not modify app code, dependencies,
  screenshots, versions, or APKs.

## Kotlin, Compose & Reusable Components

- Match the surrounding Kotlin style. Use PascalCase for types and composable UI
  functions, camelCase for properties/functions, descriptive names, named
  arguments for complex calls, immutable values where practical, and explicit
  nullability. Do not add dependencies or abstractions without a demonstrated need.
- Keep screen inputs and callbacks compatible. Hoist business state; composables
  must not directly access Room, schedule alarms, or create repositories.
  Preserve existing Flow/lifecycle collection and state-restoration behavior.
- Reuse existing components first. Prefer small typed APIs with a caller-supplied
  `Modifier`, explicit state and callbacks, and composable slots where variation
  is real. Do not hide unsupported actions behind silent no-op callbacks.
- Use `LifeMaxxingTheme`, `AppThemeTokens.semantic`, existing color/status tokens,
  `AppThemeTypography`, and `AppShapes`/existing shape aliases. Reuse the existing
  spacing, grid, control, and elevation tokens rather than parallel token objects.
  Avoid new screen-local colors, typography scales, shapes, or standard controls.
- The visual references are `design-preview/index.html`, `design-preview/ui.css`,
  and `design-preview/app.js`. Read them together for structure, styling, and
  interactions. The browser preview is not proof of Android runtime behavior.
  CSS pixels and browser motion must not override Android touch targets or the
  navigation rules below. Resolve reference/production conflicts before editing.
- Theme definitions live in `ui/theme/Color.kt`, `DesignTokens.kt`, `Type.kt`,
  `Shape.kt`, and `Theme.kt`. Validate both Light and Dark: semantic contrast,
  Plus Jakarta Sans typography, soft Light surfaces and flat Dark surfaces.
  Keep existing runtime behavior when no visual change was requested.
- Material primitives are legitimate inside shared component implementations.
  New direct Material controls in screens require an explicit design-system
  exception or a shared component request. Review changed call sites, not imports
  alone; report legacy usage without launching an unrequested global migration.
- Include Light/Dark previews with deterministic sample data for new components,
  plus concise API/usage documentation where contributors will find the component.
  Cover long text, empty/disabled/error/selected states as applicable. Preserve
  accessibility semantics, descriptive icon actions, focus order, font scaling,
  and at least the existing 48dp interactive target token.
- Preserve screen structure, action order, search/filter/sort behavior, selection,
  scroll state, back handling, forms, edge-to-edge insets, and callback arguments.
  Never move business calculations during a visual refactor.

## Agent Coordination & Completion

- `lifemaxxing-orchestrator` is the normal entry point. Specialists may be invoked
  independently for bounded work; they return results to the coordinator rather
  than starting competing implementations.
- The orchestrator chooses a workflow, records acceptance criteria and actual
  dependencies, and assigns one writer to each exact file at a time. Shared token,
  component, guide, and test files need explicit ownership too. Parallelize only
  disjoint writes or read-only tasks; release ownership in each handoff.
- Each assignment and response includes: task ID; role; objective; allowed files;
  protected/excluded files; dependencies; assumptions; approval status; changes
  and evidence; validation commands/results; blockers; next owner.
  Use `planned`, `in-progress`, `blocked`, `ready-for-qa`, `ready-for-review`, or
  `complete`. These are a communication convention, not a runtime state machine.
- Use the host's native delegation tools only for agents it actually exposes.
  Do not invent tool names, automation triggers, background daemons, or an
  `agents` allowlist unsupported by the Copilot harness. If a role cannot be
  invoked, report blocked native delegation; explicitly label any manual
  instruction-based rehearsal and do not count it as native invocation.
- Shared UI changes require a consumer inventory and application-wide impact
  review. Design System approves visual standards; Architecture reviews coupling;
  QA validates behavior; Code Review independently reviews the resulting diff.
  Run review in a separate context from implementation. Reviewers must not approve
  their own implementation or repair it during the review.
- Critical test failures and unresolved high-impact review findings block
  completion. A missing device/tool, skipped test, dry run, cached report, or
  plausible plan is not a passing run. Record limitations and evidence honestly.

## Testing & Build Procedures

- Local tests: `app/src/test/java/com/example/` uses JUnit, Robolectric, Compose
  UI tests, and Roborazzi. Device tests live in `app/src/androidTest/`.
  Screenshot baselines are in `app/src/test/screenshots/`.
- Run the smallest relevant selectors together, then expand when shared impact
  warrants it. Examples from the repository root in PowerShell:
  ```powershell
  .\gradlew.bat --no-configuration-cache :app:testDebugUnitTest --tests "com.example.ComponentLibraryTests"
  .\gradlew.bat --no-configuration-cache :app:testDebugUnitTest --tests "com.example.FunctionalRegressionTests" --tests "com.example.NavigationAndHeaderTests"
  .\gradlew.bat --no-configuration-cache :app:verifyRoborazziDebug --tests "com.example.VisualRegressionTests"
  .\gradlew.bat --no-configuration-cache :app:lintDebug
  ```
- Verify Roborazzi task availability with `:app:tasks --all` if the plugin changes.
  Use verification, not recording, for regression gates. Never regenerate or
  approve baselines merely to make a failing test pass. Baseline updates require
  an approved visual change, reviewed comparisons, and a separate record step.
- Device validation requires an explicitly identified available emulator/device:
  `.\gradlew.bat --no-configuration-cache :app:connectedDebugAndroidTest`.
  Do not reset a shared ADB server, wipe data, or start/stop another user's device.
  Screenshots do not replace callback, persistence, navigation, or alarm tests.
- For shared UI, cover affected Calendar, Tasks, Reminders, Habits, Goals, and
  other consumers. Distinguish component harness tests from real app integration.
  Report missing coverage (including hardware/locked-screen alarm checks) rather
  than claiming all workflows are covered by the existing suite.
- Gradle daemon toolchain selection is in `gradle/gradle-daemon-jvm.properties`
  (currently Java 21); Java source compatibility in the app is a separate setting.
  Respect local Android SDK configuration; never commit machine paths or secrets.
- For APK delivery use the existing `Android: Build debug APK` VS Code task when
  available, or `.\gradlew.bat --no-configuration-cache :app:assembleDebug` followed
  by the output synchronization rules below. Check exit status and compare SHA256
  hashes of the source APK and all three deliverables. Inspect and remove only
  identified stale APKs; never broadly clean a shared workspace.
- Release builds use `:app:assembleRelease` only when requested and with signing
  credentials supplied securely through the existing environment configuration.
  Do not print credentials, alter signing, publish, or install on a device without
  approval. Agent/docs-only changes do not require APK delivery or version bumps.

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
