# LifeMaxxing OS — Phase 1 Data Management Audit Report

**Audit Scope:** Complete local persistence, state management, dataset isolation, CRUD integrity, import/export, migrations, reminder scheduling, and local security.  
**Application Module:** `:app` (`com.aistudio.lifemaxxing.gmcfwb`, `versionCode = 92`, `versionName = "10.2"`, Room DB `version = 15`).  
**Audit Date:** 2026-12-31  
**Policy Compliance:** Read-only audit of production code. No production schemas, user data, or pre-existing dirty worktree files were modified. Automated reproduction tests run exclusively against synthetic data and temporary/in-memory databases.

---

## 1. Executive Summary

| Severity | Confirmed Bugs | Potential Risks | Total |
|---|---:|---:|---:|
| **P0 (Critical)** | 4 | 0 | 4 |
| **P1 (High)** | 13 | 2 | 15 |
| **P2 (Medium)** | 7 | 4 | 11 |
| **P3 (Low)** | 3 | 3 | 6 |
| **Total** | **27** | **9** | **36** |

**Top Immediate Blockers (P0):**
1. **Cross-Dataset Reminder Leakage & Wrong-Dataset Mutation (`DA-001`)**: `ReminderReceiver` and `FullScreenReminderActivity` query `dao.getReminderById(id)` without `datasetId`, and `FullScreenReminderActivity` falls back to unscoped `dao.getTaskById(taskId)`. When two datasets share an ID (e.g., `r1`), alarms silently drop or mutate reminders/tasks in the wrong dataset.
2. **Destructive Database Wipe on Upgrade from DB v1–v5 (`DA-002`)**: `AppDatabase.kt` omits `MIGRATION_5_6` and enables `.fallbackToDestructiveMigration(true)`. Upgrading from any DB version ≤ 5 wipes all user data. Additionally, `MIGRATION_2_3` adds `datasetId` without recreating composite primary keys `(id, datasetId)` for 7 of 8 entity tables.
3. **Exported `ReminderReceiver` Allows Arbitrary Third-Party Alarm/Task Manipulation (`DA-003`)**: `AndroidManifest.xml` declares `ReminderReceiver` with `android:exported="true"` and exposes internal custom actions (`ACTION_TRIGGER_REMINDER`, `ACTION_REMINDER_COMPLETE_WITH_TASK`, `ACTION_REMINDER_CANCEL`, etc.) with no permission guard.
4. **Active Dataset Desync on Dataset Duplication (`DA-004`)**: `LifeMaxxingViewModel.duplicateDataset()` updates `PreferencesManager.currentDatasetId` and loads the cloned dataset's tag prefs, but never calls `repository.switchDataset(newId)`. The UI continues reading/writing the source dataset while `ReminderReceiver` and next cold start use the cloned dataset ID.

---

## 2. Architecture Overview & Storage Inventory

LifeMaxxing OS is a single-module (`:app`) Android application built with Jetpack Compose, MVVM (`AndroidViewModel`), and purely local on-device storage. No active cloud sync or remote database is wired (Firebase AI / AppCheck / Retrofit / OkHttp dependencies exist in `app/build.gradle.kts`, while Firestore and DataStore are commented out).

### Storage Technologies Inventory

| Technology | Location / Name | Owner | Contents | Dataset-Scoped? |
|---|---|---|---|---|
| **Room (SQLite)** | `lifemaxxing_database` (v15) | `AppDatabase.kt`, `LifeMaxxingDao.kt`, `LifeMaxxingRepository.kt` | `datasets`, `areas`, `tasks`, `habits`, `habit_logs`, `goals`, `events`, `reminders`, `journal` | Yes (composite PK `(id, datasetId)` on 8 entity tables; `datasets` is global) |
| **SharedPreferences** | `lifemaxxing_prefs` (`MODE_PRIVATE`) | `PreferencesManager.kt` | Theme, 24h format, `currentDatasetId`, sound/vibration/volume prefs, `customSoundsJson` | Global |
| **SharedPreferences** | `dataset_custom_tags_<datasetId>` | `LifeMaxxingViewModel.kt` | Standalone custom tags (`tag -> createdAt`) | Per-dataset (by filename) |
| **SharedPreferences** | `tag_colors_<datasetId>` | `LifeMaxxingViewModel.kt` | Tag colors (`tag -> colorLong`) | Per-dataset (broken in `renameTag`, see `DA-014`) |
| **SharedPreferences** | `tag_colors` (unintended) | `LifeMaxxingViewModel.kt` (`renameTag`) | Orphaned renamed tag colors | **Global (Bug)** |
| **Internal Files** | `filesDir/custom_sounds/sound_*.<ext>` | `SoundLibraryManager.kt` | Uploaded custom alarm audio files | Global |
| **Cache Files** | `cacheDir/shared_plans/*` | `LifeMaxxingViewModel.shareFile()` | Exported JSON/CSV files shared via `FileProvider` | Temporary (never cleaned up) |
| **OS AlarmManager** | `PendingIntent` broadcasts to `ReminderReceiver` | `ReminderScheduler.kt` | Scheduled future reminder triggers | Intended active-dataset-only (broken cancel & no `datasetId` extra) |

---

## 3. Entity & Relationship Inventory

All 9 Room entities are defined in `app/src/main/java/com/example/data/local/Entities.kt` (`exportSchema = false`).

| Table | Primary Key | Logical Foreign Keys (Enforced?) | Notable Serialized/Embedded Fields |
|---|---|---|---|
| `datasets` | `id` | None | `isDefault`, `createdAt`, `lastModified` |
| `areas` | `(id, datasetId)` | `datasetId → datasets.id` (**Not enforced**) | `weight`, `active` |
| `tasks` | `(id, datasetId)` | `datasetId → datasets.id`, `cat → areas.id` (**Not enforced**) | `hashtags` (comma-separated) |
| `habits` | `(id, datasetId)` | `datasetId → datasets.id`, `cat → areas.id` (**Not enforced**) | `hashtags` (comma-separated) |
| `habit_logs` | `(id, datasetId)` | `datasetId → datasets.id`, `habitId → habits.id` (**Not enforced**) | `date` (`YYYY-MM-DD`) |
| `goals` | `(id, datasetId)` | `datasetId → datasets.id`, `cat → areas.id` (**Not enforced**) | `hashtags` (comma-separated) |
| `events` | `(id, datasetId)` | `datasetId → datasets.id`, `cat → areas.id` (**Not enforced**) | `hashtags` (comma-separated) |
| `reminders` | `(id, datasetId)` | `datasetId → datasets.id`, `cat → areas.id`, `taskId → tasks.id`, `goalId → goals.id` (**Not enforced**) | `commentsJson`, `historyJson`, `occurrencesJson`, `customDaysOfWeek`, `hashtags` |
| `journal` | `(id, datasetId)` | `datasetId → datasets.id` (**Not enforced**) | `text` (plain or rich-text JSON), `hashtags` |

**Schema Structural Observations:**
- Zero `@ForeignKey` constraints exist across all 9 tables; referential integrity relies entirely on application-layer code.
- Zero secondary `@Index` annotations exist (e.g., on `datasetId`, `habit_logs.habitId`, `reminders.taskId`, `tasks.date`), leading to full table scans on large datasets.
- Composite primary keys `(id, datasetId)` intentionally allow identical entity `id` values across different datasets (e.g., `"default"` and `"ds_2"` both having `"r1"` or `"t1"`).

---

## 4. Data Flow Analysis (`UI → ViewModel → Repository → Local Storage`)

1. **Reads (Reactive):**
   - `Room DAO` returns `Flow<List<*Entity>>` scoped by `datasetId`.
   - `LifeMaxxingRepository` holds `currentDatasetId: MutableStateFlow<String>` and exposes `areas`, `tasks`, `habits`, `habitLogs`, `goals`, `events`, `reminders`, `journal` via `currentDatasetId.flatMapLatest { id -> dao.getAll*(id) }`.
   - `LifeMaxxingViewModel` converts repository Flows to `StateFlow` via `.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())`, and derives `filteredTasks`, `filteredReminders`, `allHashtags`, and `reminderAnalytics`.
   - `MainActivity` collects `StateFlow`s via `collectAsState()` and passes immutable lists + callbacks into Compose screens.
2. **Writes (Imperative):**
   - UI callbacks invoke `LifeMaxxingViewModel` methods (`viewModelScope.launch { repository.* }`).
   - `LifeMaxxingRepository` performs `withContext(Dispatchers.IO)` Room inserts (`OnConflictStrategy.REPLACE`) and deletes, plus `ReminderScheduler` alarm calls.
   - **Bypass Paths:** `ReminderReceiver` and `FullScreenReminderActivity` bypass `LifeMaxxingRepository` and `LifeMaxxingViewModel`, opening `AppDatabase.getDatabase(context).dao()` directly.
   - **Non-Room State:** Custom tags and tag colors bypass `LifeMaxxingRepository` entirely and live in `SharedPreferences` managed directly by `LifeMaxxingViewModel`.
3. **Caching & Restart Persistence:**
   - `WhileSubscribed(5000)` keeps `StateFlow` active for 5s across configuration changes.
   - `currentDatasetId` is persisted to `PreferencesManager` (`lifemaxxing_prefs`) and read on `LifeMaxxingViewModel` construction.
   - `datasetSummaries` is manually cached in `_datasetSummaries: MutableStateFlow` and refreshed only when `datasets` Flow emits or explicit calls to `refreshDatasetSummaries()` run—individual CRUD operations (adding/deleting tasks, habits, etc.) do **not** refresh `_datasetSummaries` until dataset list changes or user navigates/triggers refresh.

---

## 5. Module-by-Module CRUD Audit

| Module | Create / Update | Read / Filter / Sort | Delete / Bulk Delete | Key Findings |
|---|---|---|---|---|
| **Tasks** | `saveTask`, `toggleTask`, `bulkToggleTasks`, `bulkChangeTaskPriority`, `bulkChangeTaskArea` | `filteredTasks` (`StateFlow`) | `deleteTask` cleans `reminders.taskId`; `bulkDeleteTasks` does **not** | `DA-007` (orphan `taskId` on bulk delete), `DA-012` (no transaction), `DA-024` (stale summaries) |
| **Reminders** | `saveReminder`, `completeReminder`, `undoReminderCompletion`, `snoozeReminder`, `rescheduleReminder`, `cancelReminder`, `skipOccurrence`, comments CRUD | `filteredReminders`, `reminderAnalytics` | `deleteReminder`, `bulkDeleteReminders` call broken `ReminderScheduler.cancel()` | `DA-001` (P0 cross-dataset), `DA-005` (broken alarm cancel), `DA-016` (hardcoded 5m snooze in receiver/fullscreen), `DA-025` (status/alarm edge cases) |
| **Habits & Logs** | `saveHabit`, `toggleHabitLog`, `bulkToggleHabitsToday`, `bulkChangeHabitArea` | `habits`, `habitLogs` | `deleteHabit`, `bulkDeleteHabits` delete logs (non-transactional) | `DA-009` (millisecond ID collision in `toggleHabitLog`), `DA-012` (non-atomic delete) |
| **Goals** | `saveGoal`, `bulkChangeGoalStatus`, `bulkChangeGoalArea` | `goals` | `deleteGoal`, `bulkDeleteGoals` do **not** clean `reminders.goalId` | `DA-008` (orphan `goalId` on goal delete) |
| **Calendar** | Delegates to entity dialogs / `saveDayNote` | `CalendarCalculator.buildUnifiedItems` | Delegates to entity delete callbacks | `DA-021` (`getDateRangeForPreset` ignores `anchorDate` for Yesterday/Last 7/30 days) |
| **Schedule / Time Blocks** | `saveEvent`, `bulkChangeEventArea` | `events` | `deleteEvent`, `bulkDeleteEvents` | `DA-012` (non-transactional bulk ops) |
| **Journal** | `saveJournal`, `saveDayNote`, `updateJournal` | `journal` | `deleteJournal`, `bulkDeleteJournal` | `DA-015` (`updateJournal` merges old+new tags, making tag removal impossible), `DA-010` (title-only entry dropped on JSON import) |
| **Life Areas** | `saveArea`, `toggleAreaActive`, `bulkToggleAreasActive` | `areas` | `deleteArea` checks tasks/habits/goals/events (misses reminders); `bulkDeleteAreas` has **no** guards | `DA-013` (area deletion leaves orphaned `cat`, bulk delete can delete all areas) |
| **Tags** | `addCustomTag`, `renameTag`, `bulkChangeTagColor`, `exportSelectedTags` | `allHashtags`, `datasetCustomTags`, `tagColors` | `bulkDeleteTags` updates all 6 entity tables non-atomically | `DA-014` (`renameTag` writes to global `tag_colors`), `DA-017` (`exportSelectedTags` drops `itemsArr`) |
| **Analytics** | Read-only derived state | `AnalyticsEngine`, `ViewModel` scoring | N/A | `DA-020` (`DateUtils.sdf` thread-safety & DST `daysBetween`), `DA-022` (negative days text in goal deadline insight) |
| **Datasets** | `createDataset`, `renameDataset`, `duplicateDataset`, `switchDataset`, `loadSixMonthRealisticPlan` | `datasets`, `datasetSummaries` | `deleteDataset` (protects `"default"`), `resetAllData`, `loadDemoData` | `DA-004` (P0 duplicate desync), `DA-006` (broken reminder links on duplicate), `DA-011` (orphan alarms on wipe/reset/replace), `DA-018` (`initializeIfEmpty` stale datasetId), `DA-019` (stale UI/tags on 6-month plan & import) |
| **Settings** | `PreferencesManager` + `SoundLibraryManager` | `StateFlow`s in `ViewModel` | `deleteCustomSound` | `DA-023` (`deleteCustomSound` never clears active `customSoundUri`) |

---

## 6. Dataset Isolation Audit

| Risk Area | Status | Findings |
|---|---|---|
| **DAO Queries** | **FAIL** | Unscoped `getReminderById(id)` and `getTaskById(id)` exist in `LifeMaxxingDao.kt` and are actively called by `ReminderReceiver.kt` (9 call sites) and `FullScreenReminderActivity.kt` (4 call sites) (`DA-001`). Unused unscoped `delete*(id)` and `getAll*()` methods also remain in `LifeMaxxingDao.kt` (`DA-026`). |
| **Background Operations (Alarms)** | **FAIL** | `ReminderScheduler.schedule()` does not include `datasetId` in the `Intent` or `PendingIntent` requestCode (`reminder.id.hashCode()`). `createDataset(..., switchToNew = false)` schedules alarms for a non-active dataset (`DA-027`). |
| **Dataset Switching / Duplication** | **FAIL** | `ViewModel.duplicateDataset()` sets `prefs.currentDatasetId = newId` without calling `repository.switchDataset(newId)` (`DA-004`). `loadSixMonthRealisticPlan()` and `executeImport(NEW_DATASET)` do not reload dataset-scoped tags/colors or reset UI filters (`DA-019`). |
| **Tag Storage Isolation** | **FAIL** | `ViewModel.renameTag()` writes to global `"tag_colors"` instead of `"tag_colors_$dsId"` (`DA-014`). |
| **Search & Analytics** | **PASS (with caveat)** | `filteredTasks`, `filteredReminders`, `allHashtags`, `CalendarCalculator`, and `AnalyticsEngine` consume repository Flows scoped by `currentDatasetId`, so they stay isolated unless `currentDatasetId` itself is desynced (`DA-004`). |
| **Import / Export Ownership** | **PARTIAL** | Exports correctly scope by `datasetId` via `getExportPayloadForDataset(datasetId)`. However, `MERGE_CURRENT` silently overwrites matching IDs (`DA-010b`), and dataset custom tags/colors are omitted from export/import (`DA-010`). |

---

## 7. Local Security Audit

| Area | Status | Evidence & Finding |
|---|---|---|
| **Exported Components** | **FAIL (P0)** | `AndroidManifest.xml:42-57` sets `android:exported="true"` on `ReminderReceiver` with 9 custom actions (`ACTION_TRIGGER_REMINDER`, `ACTION_REMINDER_COMPLETE_WITH_TASK`, `ACTION_REMINDER_CANCEL`, etc.). Any app on the device can spoof broadcasts to trigger full-screen alarms, complete user tasks, or cancel reminders (`DA-003`). |
| **Backup & Data Extraction** | **RISK (P2)** | `AndroidManifest.xml:14-16` sets `android:allowBackup="true"` while `backup_rules.xml` and `data_extraction_rules.xml` have empty/commented rules. Sensitive personal data (journal entries, goals, tasks, reminders) is included in Android Auto Backup / device-to-device transfer without explicit exclusion (`DA-028`). |
| **FileProvider Scope** | **RISK (P2)** | `res/xml/file_paths.xml` exposes `<cache-path path="." />` and `<files-path path="." />` (entire `cacheDir` and `filesDir`) rather than dedicated subdirectories (`shared_plans/`). Combined with unsanitized `filename` in `ViewModel.shareFile()` (`DA-029`). |
| **Temporary Files** | **RISK (P3)** | `ViewModel.shareFile()` writes plaintext JSON/CSV exports to `cacheDir/shared_plans/` and never prunes old files (`DA-029`). |
| **SQL Injection / Unsafe SQL** | **PASS** | All Room queries in `LifeMaxxingDao.kt` use parameterized bindings (`:id`, `:datasetId`). `AppDatabase.kt` `execSQL` statements are static DDL strings (only `System.currentTimeMillis()` is interpolated in `MIGRATION_2_3`). |
| **Sensitive Data in Logs** | **PASS** | `grep` across `app/src/main/java` found zero `Log.*`, `println`, or `printStackTrace` calls leaking user data. |
| **Storage Permissions** | **PASS** | No legacy `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` permissions requested; uses SAF (`ActivityResultContracts`) and `FileProvider`. |
| **CSV Formula Injection** | **RISK (P3)** | `DataIOManager.exportCsvBundle` / `exportRemindersCsv` does not neutralize cells starting with `=`, `+`, `-`, `@` (`DA-030`). |

---

## 8. Import/Export & Migration Audit

### Import/Export Fidelity Matrix

| Field / Entity | JSON Export | JSON Import | CSV Export | CSV Import | Status |
|---|---|---|---|---|---|
| `Reminder.occurrencesJson` | Missing | Missing | Missing | Missing | **Lost on round-trip (`DA-010`)** |
| `Reminder.missedAt`, `rescheduledAt`, `projectId` | Missing | Missing | Missing | Missing | **Lost on round-trip (`DA-010`)** |
| `Task/Habit/Goal/Event.createdAt` | Missing | Missing | Missing | Missing | **Lost on round-trip (`DA-010`)** |
| `JournalEntry.createdAt`, `updatedAt` | Missing | Missing | Missing | Missing | **Lost on round-trip (`DA-010`)** |
| `JournalEntry` (title-only, empty `text`) | Exported | **Dropped** | Exported (blank) | **Dropped** | **Data loss (`DA-010`)** |
| `HabitLog` (`habitLogs`) | Exported | Imported | **Missing** | **Hardcoded `emptyList()`** | **100% lost in CSV (`DA-010a`)** |
| `hashtags` (all 6 entities) | Exported | Imported | **Missing** | **Missing** | **100% lost in CSV (`DA-010a`)** |
| `JournalEntry.title` | Exported | Imported | **Missing** | **Missing** | **100% lost in CSV (`DA-010a`)** |
| Multi-line `notes` / `text` in CSV | N/A | N/A | Quoted | **Corrupted by `.lines()` split** | **Corrupted (`DA-010a`)** |
| Dataset Custom Tags & Tag Colors | Missing | Missing | Missing | Missing | **Not portable (`DA-010`)** |
| `exportRemindersJson` metadata (`taskId`, `goalId`, `cat`, `historyJson`, `occurrencesJson`, `hashtags`) | **Missing** | N/A | **Missing** | N/A | **Lossy (`DA-031`)** |

### Database Migration Audit (`AppDatabase.kt`, v1 → v15)

| Path | Result | Defect |
|---|---|---|
| `1 → 2 → 3 → 4 → 5 → 6` | **FAIL (Destructive Wipe)** | `MIGRATION_5_6` does **not exist** in `AppDatabase.kt`, and `.fallbackToDestructiveMigration(true)` is enabled (`DA-002`). |
| `2 → 3` (composite PKs) | **FAIL (Schema Mismatch)** | `MIGRATION_2_3` only runs `ALTER TABLE ... ADD COLUMN datasetId`, leaving single-column `PRIMARY KEY(id)` on `areas`, `tasks`, `habits`, `habit_logs`, `goals`, `events`, `journal`. Only `reminders` was recreated with `PRIMARY KEY(id, datasetId)` in `MIGRATION_11_12`. Room schema verification at v15 fails and triggers destructive wipe (`DA-002`). |
| `exportSchema = false` | **RISK (P2)** | No Room schema JSON snapshots exist, preventing automated `MigrationTestHelper` validation across versions (`DA-032`). |

---

## 9. Confirmed Bugs (Detailed Catalog)

### P0 — Critical

#### `DA-001` — Unscoped `getReminderById(id)` & Cross-Dataset `getTaskById(taskId)` Fallback
- **Severity:** P0 | **Type:** Confirmed Bug
- **Affected Files:**
  - `app/src/main/java/com/example/receiver/ReminderReceiver.kt` (lines 111, 138, 175, 211, 260, 294, 338, 379, 405)
  - `app/src/main/java/com/example/ui/screens/FullScreenReminderActivity.kt` (lines 121, 134, 152, 178)
  - `app/src/main/java/com/example/util/ReminderScheduler.kt` (lines 55–83)
- **Reproduction:** Insert reminder `id="r1"` in `"default"` and `"r1"` in `"ds_work"`. Switch active dataset to `"ds_work"`. Trigger or complete `"r1"` via `ReminderReceiver` / `FullScreenReminderActivity`. `dao.getReminderById("r1")` returns `"default"`'s row.
- **Test Evidence:** `DataAuditReproductionTests.p0_unscopedGetReminderById_returnsWrongDatasetRowOnIdCollision` — **PASSED** (confirmed defect).
- **Recommended Fix:** Pass `EXTRA_DATASET_ID` in all `ReminderScheduler` / `ReminderReceiver` / `FullScreenReminderActivity` intents; include `datasetId` in `PendingIntent` requestCode (`"${datasetId}_${reminder.id}".hashCode()`); replace all unscoped `getReminderById(id)` and `getTaskById(id)` calls with `(id, datasetId)` overloads; remove unscoped fallback in `FullScreenReminderActivity.kt:134`.

#### `DA-002` — Missing `MIGRATION_5_6` & Incomplete `MIGRATION_2_3` Cause Destructive Database Wipe
- **Severity:** P0 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/data/local/AppDatabase.kt` (lines 25–190)
- **Reproduction:** Create a Room v5 database containing user tasks and open `AppDatabase` with production migrations + `fallbackToDestructiveMigration(true)`. Room wipes all tables to 0 rows.
- **Test Evidence:** `DataAuditReproductionTests.p0_missingMigration5To6_triggersDestructiveWipeOnUpgradeToV15` — **PASSED** (confirmed 0 surviving tasks).
- **Recommended Fix:** Implement `MIGRATION_5_6` (no-op or required DDL), fix `MIGRATION_2_3` (or add a table-recreation migration ensuring composite `PRIMARY KEY(id, datasetId)` on all 8 entity tables), enable `exportSchema = true`, remove `fallbackToDestructiveMigration(true)` for production builds, and add Room `MigrationTestHelper` tests.

#### `DA-003` — Exported `ReminderReceiver` Exposes Internal Alarm & Task Actions to Third-Party Apps
- **Severity:** P0 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/AndroidManifest.xml` (lines 42–57)
- **Reproduction:** Any external app or `adb shell am broadcast -a com.example.ACTION_REMINDER_COMPLETE_WITH_TASK --es reminder_id r1 -n com.aistudio.lifemaxxing.gmcfwb/com.example.receiver.ReminderReceiver` can complete tasks, cancel reminders, or trigger full-screen alarms.
- **Recommended Fix:** Split `BOOT_COMPLETED` into a dedicated exported `BootReceiver` (checking `intent.action == Intent.ACTION_BOOT_COMPLETED`) and set `android:exported="false"` on `ReminderReceiver` for all internal `com.example.ACTION_*` actions.

#### `DA-004` — `LifeMaxxingViewModel.duplicateDataset()` Desyncs `PreferencesManager` from `Repository`
- **Severity:** P0 | **Type:** Confirmed Bug
- **Affected Files:**
  - `app/src/main/java/com/example/ui/viewmodel/LifeMaxxingViewModel.kt` (lines 1423–1458)
  - `app/src/main/java/com/example/data/repository/LifeMaxxingRepository.kt` (lines 180–231)
- **Reproduction:** Duplicate `"default"` dataset. `ViewModel` sets `prefs.currentDatasetId = newId` and loads `newId` tag prefs, but `repository.currentDatasetId.value` remains `"default"`. Subsequent UI edits mutate `"default"` while `ReminderReceiver` checks `prefs.currentDatasetId` (`newId`), dropping active alarms and switching datasets unexpectedly on restart.
- **Test Evidence:** `DataAuditReproductionTests.p1_duplicateDataset_doesNotSwitchRepositoryActiveDatasetId` — **PASSED** (confirmed `repository.currentDatasetId.value == "default"`).
- **Recommended Fix:** Call `repository.switchDataset(newId)` inside `ViewModel.duplicateDataset()` (or add `switchToNew: Boolean = true` parameter to `repository.duplicateDataset()`).

---

### P1 — High

#### `DA-005` — `ReminderScheduler.cancel()` Never Cancels Scheduled Alarms (Missing Intent Action)
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/util/ReminderScheduler.kt` (lines 55, 114–124)
- **Reproduction:** `schedule()` sets `intent.action = ReminderReceiver.ACTION_TRIGGER_REMINDER`. `cancel()` creates `Intent(context, ReminderReceiver::class.java)` with `action = null`. Because `Intent.filterEquals()` returns `false`, `AlarmManager.cancel()` does not match or cancel the alarm.
- **Test Evidence:** `DataAuditReproductionTests.p1_reminderSchedulerCancel_failsToCancelAlarmDueToMissingAction` — **PASSED** (`scheduledAlarms.size == 1` after `cancel()`).
- **Recommended Fix:** Set `action = ReminderReceiver.ACTION_TRIGGER_REMINDER` on the `Intent` in `ReminderScheduler.cancel()` (and match requestCode with `datasetId`).

#### `DA-006` — `duplicateDataset()` Leaves Broken `reminder.taskId` & `reminder.goalId` References
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/data/repository/LifeMaxxingRepository.kt` (lines 201–221)
- **Reproduction:** Duplicate a dataset containing a task-linked or goal-linked reminder. Tasks and goals receive new UUIDs, but `newReminders` copies `taskId` and `goalId` unchanged.
- **Test Evidence:** `DataAuditReproductionTests.p1_duplicateDataset_breaksReminderTaskIdAndGoalIdReferences` — **PASSED**.
- **Recommended Fix:** Build `taskIdMap` and `goalIdMap` (just like `habitIdMap`) and remap `taskId` and `goalId` when cloning reminders.

#### `DA-007` — `bulkDeleteTasks()` Leaves Orphaned `reminders.taskId` References
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/data/repository/LifeMaxxingRepository.kt` (lines 791–796 vs. 354–367)
- **Test Evidence:** `DataAuditReproductionTests.p1_bulkDeleteTasks_leavesOrphanedReminderTaskId` — **PASSED**.
- **Recommended Fix:** Unlink reminders whose `taskId in ids` inside a Room `@Transaction`.

#### `DA-008` — `deleteGoal()` & `bulkDeleteGoals()` Leave Orphaned `reminders.goalId` References
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/data/repository/LifeMaxxingRepository.kt` (lines 405–407, 829–833)
- **Recommended Fix:** Clear `goalId = ""` on linked reminders in the same dataset when deleting goals.

#### `DA-009` — Millisecond ID Collision in `toggleHabitLog()` Overwrites Habit Logs Under Concurrent/Fast Calls
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/data/repository/LifeMaxxingRepository.kt` (lines 384–392)
- **Reproduction:** Calling `toggleHabitLog` concurrently for multiple habits generates identical `"l_" + System.currentTimeMillis().toString(36)` IDs; `OnConflictStrategy.REPLACE` silently overwrites earlier logs.
- **Test Evidence:** `DataAuditReproductionTests.p1_concurrentToggleHabitLog_millisecondIdCollisionOverwritesHabitLogs` — **PASSED** (fewer than 25 logs survived). *(Note: sequential `bulkToggleHabitsToday` in Robolectric took >1ms per iteration and did not collide in single-threaded Robolectric, but remains vulnerable on fast hardware and concurrent calls.)*
- **Recommended Fix:** Use `UUID.randomUUID()` or deterministic composite ID `"hl_${habitId}_${date}"` (which also prevents duplicate logs for the same habit+date!).

#### `DA-010` — JSON Round-Trip Drops `occurrencesJson`, `createdAt`/`updatedAt`, Title-Only Journal Entries, and Custom Tags/Colors
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/data/io/DataIOManager.kt` (lines 250–395, 817–936)
- **Test Evidence:** `DataAuditReproductionTests.p1_jsonRoundTrip_dropsOccurrencesJsonCreatedAtAndTitleOnlyJournal` — **PASSED**.
- **Recommended Fix:** Export and parse `occurrencesJson`, `missedAt`, `rescheduledAt`, `projectId`, `createdAt`, `updatedAt`; allow journal entries where `title.isNotEmpty() || text.isNotEmpty()`; include dataset custom tags/colors in JSON export/import.

#### `DA-010a` — CSV Round-Trip Drops `habitLogs`, `hashtags`, `JournalEntry.title`, and Corrupts Multi-Line Fields
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/data/io/DataIOManager.kt` (lines 472, 699–710, 938–1000)
- **Test Evidence:** `DataAuditReproductionTests.p1_csvRoundTrip_dropsHabitLogsHashtagsJournalTitleAndCorruptsMultilineNotes` — **PASSED**.
- **Recommended Fix:** Add `HABIT_LOGS` section, `hashtags` columns, and `journal.title` column; replace `trimmed.lines()` with a RFC-4180 streaming CSV parser that supports quoted newlines.

#### `DA-010b` — `ImportMode.MERGE_CURRENT` Silently Overwrites Existing Records on ID Collision
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/data/repository/LifeMaxxingRepository.kt` (lines 771–775)
- **Test Evidence:** `DataAuditReproductionTests.p1_importMergeCurrent_silentlyOverwritesExistingRecordsWithMatchingIds` — **PASSED**.
- **Recommended Fix:** Detect colliding IDs during `MERGE_CURRENT` and either remap imported IDs (preserving internal references) or surface conflict resolution to the user.

#### `DA-011` — `resetAllData()`, `loadDemoData()`, `loadSixMonthRealisticPlan(false)`, and `REPLACE_CURRENT` Do Not Cancel Existing Alarms
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/data/repository/LifeMaxxingRepository.kt` (lines 284–289, 670–682, 766–770)
- **Test Evidence:** `DataAuditReproductionTests.p1_resetAllData_doesNotCancelScheduledAlarms` — **PASSED**.
- **Recommended Fix:** Fetch and cancel all dataset reminder alarms before `dao.clearDataset(targetDatasetId)`.

#### `DA-012` — Multi-Step Repository Writes Lack Room Transactions (Partial-Write Risk)
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/data/repository/LifeMaxxingRepository.kt` (`duplicateDataset`, `insertPayloadForDataset`, `deleteDataset`, `deleteHabit`, `bulkDeleteHabits`, `deleteTask`, `completeReminder`)
- **Recommended Fix:** Wrap all multi-table / multi-row mutations in `database.withTransaction { ... }`.

#### `DA-013` — `deleteArea()` Misses Reminder References; `bulkDeleteAreas()` Bypasses All Guards
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/ui/viewmodel/LifeMaxxingViewModel.kt` (lines 1599–1614), `LifeMaxxingRepository.kt` (lines 945–949)
- **Recommended Fix:** Include `reminders.value.any { it.cat == areaId }` in `deleteArea()`, enforce in-use and minimum-1-area guards in `bulkDeleteAreas()` (at repository layer as well).

#### `DA-014` — `LifeMaxxingViewModel.renameTag()` Writes Color to Global `"tag_colors"` Instead of `"tag_colors_$dsId"`
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/ui/viewmodel/LifeMaxxingViewModel.kt` (line 955)
- **Test Evidence:** `DataAuditReproductionTests.p1_viewModelRenameTag_writesColorToGlobalUnscopedPrefsInsteadOfDatasetPrefs` — **PASSED**.
- **Recommended Fix:** Change `"tag_colors"` to `"tag_colors_$dsId"`.

#### `DA-015` — `LifeMaxxingViewModel.updateJournal()` Prevents Removing Existing Tags
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `app/src/main/java/com/example/ui/viewmodel/LifeMaxxingViewModel.kt` (lines 1984–1986)
- **Reproduction:** `val validTags = (existingCleanTags + explicitTags)...` always unions old tags back into the updated entry.
- **Recommended Fix:** Use `explicitTags` authoritatively as the updated tag list.

#### `DA-016` — `ReminderReceiver.ACTION_SNOOZE` & `FullScreenReminderActivity.handleSnooze()` Hardcode 5 Minutes
- **Severity:** P1 | **Type:** Confirmed Bug
- **Affected Files:** `ReminderReceiver.kt` (line 263), `FullScreenReminderActivity.kt` (line 155)
- **Recommended Fix:** Read `entity.snoozeDurationMinutes.coerceAtLeast(1)` (or `EXTRA_SNOOZE_DURATION`).

---

### P2 — Medium

- **`DA-017` (`LifeMaxxingViewModel.kt:387-412`)**: `exportSelectedTags()` builds `itemsArr` with per-tag entity counts but never puts it into `json` (`json.put("items", itemsArr)` missing).
- **`DA-018` (`LifeMaxxingRepository.kt:109-121`)**: `initializeIfEmpty()` inserts `"default"` dataset then calls `loadDemoData()` using `currentDatasetId.value`; if `PreferencesManager` holds a stale non-`"default"` ID after a wipe, demo data is written under a nonexistent dataset ID.
- **`DA-019` (`LifeMaxxingViewModel.kt:1471-1479, 2091-2109`)**: `loadSixMonthRealisticPlan()` does not call `loadDatasetTagData(newId)`, and `executeImport(NEW_DATASET)` does not call `resetDatasetUiState()` or `loadDatasetTagData(newId)`, leaving stale filters and prior dataset's tags in memory.
- **`DA-020` (`DefaultData.kt:16-86`)**: `DateUtils.sdf` is a shared non-thread-safe `SimpleDateFormat` singleton accessed across IO and Main threads; `DateUtils.daysBetween` uses integer division by 24h which is off by 1 across DST spring-forward transitions.
- **`DA-021` (`CalendarCalculator.kt:191-208`)**: `getDateRangeForPreset()` ignores `anchorDate` for `YESTERDAY`, `LAST_7_DAYS`, and `LAST_30_DAYS`, computing offsets from `today()` instead.
- **`DA-022` (`LifeMaxxingViewModel.kt:2284-2290`)**: Passed goal deadline insight interpolates raw negative `diff` (`"Deadline was -5 days ago"`).
- **`DA-023` (`LifeMaxxingViewModel.kt:1187-1194`)**: `deleteCustomSound()` checks `_customSoundUri.value.contains(soundId)` (`snd_...`), which never matches `filePath` (`sound_<ms>_...`), leaving a dangling active sound URI. **Test Evidence:** `DataAuditReproductionTests.p1_deleteCustomSound_failsToClearActiveCustomSoundUri` — **PASSED**.

---

### P3 — Low

- **`DA-024` (`LifeMaxxingViewModel.kt`)**: `_datasetSummaries` is not refreshed after single/bulk CRUD operations, showing stale counts in `DataScreen` until a dataset-level event occurs.
- **`DA-025` (`FullScreenReminderActivity.kt:119-140`)**: `handleDone()` does not call `ReminderScheduler.cancel()` / `schedule()` after completing a reminder, and runs DB writes in an unscoped `CoroutineScope(Dispatchers.IO)` after `finish()`.
- **`DA-026` (`LifeMaxxingDao.kt`)**: Dead unscoped `delete*(id)` and `getAll*()` overloads remain in the DAO, creating a footgun for future cross-dataset bugs.

---

## 10. Potential Risks (Unreproduced / Architectural)

1. **`DA-027` (P1 Risk — `LifeMaxxingRepository.kt:304`)**: `insertPayloadForDataset()` unconditionally schedules alarms for all enabled reminders even if `datasetId != currentDatasetId.value` (e.g., `createDataset(..., switchToNew = false)`).
2. **`DA-028` (P2 Risk — `AndroidManifest.xml`, `backup_rules.xml`, `data_extraction_rules.xml`)**: `allowBackup="true"` with empty rules backs up unencrypted personal Room DB and SharedPreferences to cloud backup.
3. **`DA-029` (P2 Risk — `res/xml/file_paths.xml`, `LifeMaxxingViewModel.kt:2046`)**: `FileProvider` exposes full `cacheDir`/`filesDir` (`path="."`), `shareFile()` does not sanitize `filename`, and exported files in `cacheDir/shared_plans/` accumulate indefinitely.
4. **`DA-030` (P3 Risk — `DataIOManager.kt:940, 1148`)**: CSV export does not escape spreadsheet formula prefixes (`=`, `+`, `-`, `@`).
5. **`DA-031` (P2 Risk — `DataIOManager.kt:1132-1160`)**: Dedicated `exportRemindersJson` / `exportRemindersCsv` omit most reminder fields (`taskId`, `goalId`, `cat`, `customDaysOfWeek`, `occurrencesJson`, `historyJson`, `hashtags`).
6. **`DA-032` (P2 Risk — `AppDatabase.kt:23`)**: `exportSchema = false` prevents automated schema diffing and `MigrationTestHelper` verification.
7. **`DA-033` (P1 Risk — `ReminderReceiver.kt:47-50`)**: `ACTION_BOOT_COMPLETED` calls `ReminderScheduler.rescheduleAll(context)` without `goAsync()`, risking premature process termination before alarms are rescheduled.
8. **`DA-034` (P3 Risk — `DataIOManager.kt:240-395, 725-745`)**: Blank `"id": ""` in JSON/CSV bypasses `optString` / `?:` fallback defaults, causing ID collision on `""`; `normalizeDate()` silently converts unrecognized dates to `today()` without warning and misparses `DD/MM/YYYY` as `YYYY-DD-MM`.
9. **`DA-035` (P3 Risk — `Entities.kt`)**: Absence of `@ForeignKey` constraints and secondary `@Index` annotations on `datasetId`, `habitId`, `taskId`, `date` degrades query performance and allows silent orphan creation if any write path misses manual cleanup.

---

## 11. Automated Test Evidence

**Test Suite:** `app/src/test/java/com/example/DataAuditReproductionTests.kt`  
**Command Executed:**
```powershell
.\gradlew.bat --no-configuration-cache :app:testDebugUnitTest --tests "com.example.DataAuditReproductionTests"
```
**Result:** `BUILD SUCCESSFUL` — **13/13 tests passed** (all 13 confirmed defects reproduced cleanly using synthetic data and in-memory / temporary Robolectric databases).

| Test Method | Finding ID | Result |
|---|---|---|
| `p0_unscopedGetReminderById_returnsWrongDatasetRowOnIdCollision` | `DA-001` | PASSED (Bug Confirmed) |
| `p0_missingMigration5To6_triggersDestructiveWipeOnUpgradeToV15` | `DA-002` | PASSED (Bug Confirmed) |
| `p1_duplicateDataset_doesNotSwitchRepositoryActiveDatasetId` | `DA-004` | PASSED (Bug Confirmed) |
| `p1_reminderSchedulerCancel_failsToCancelAlarmDueToMissingAction` | `DA-005` | PASSED (Bug Confirmed) |
| `p1_duplicateDataset_breaksReminderTaskIdAndGoalIdReferences` | `DA-006` | PASSED (Bug Confirmed) |
| `p1_bulkDeleteTasks_leavesOrphanedReminderTaskId` | `DA-007` | PASSED (Bug Confirmed) |
| `p1_concurrentToggleHabitLog_millisecondIdCollisionOverwritesHabitLogs` | `DA-009` | PASSED (Bug Confirmed) |
| `p1_jsonRoundTrip_dropsOccurrencesJsonCreatedAtAndTitleOnlyJournal` | `DA-010` | PASSED (Bug Confirmed) |
| `p1_csvRoundTrip_dropsHabitLogsHashtagsJournalTitleAndCorruptsMultilineNotes` | `DA-010a` | PASSED (Bug Confirmed) |
| `p1_importMergeCurrent_silentlyOverwritesExistingRecordsWithMatchingIds` | `DA-010b` | PASSED (Bug Confirmed) |
| `p1_resetAllData_doesNotCancelScheduledAlarms` | `DA-011` | PASSED (Bug Confirmed) |
| `p1_viewModelRenameTag_writesColorToGlobalUnscopedPrefsInsteadOfDatasetPrefs` | `DA-014` | PASSED (Bug Confirmed) |
| `p1_deleteCustomSound_failsToClearActiveCustomSoundUri` | `DA-023` | PASSED (Bug Confirmed) |

---

## 12. Recommended Phase 2 Remediation Order

1. **Wave 1 (P0 — Data Safety & Security):** Fix `DA-001` (dataset-scoped alarm intents & DAO lookups), `DA-002` (migrations + `exportSchema = true` + remove destructive fallback), `DA-003` (split `BootReceiver` and set `ReminderReceiver` `exported="false"`), `DA-004` (switch repository dataset on duplicate).
2. **Wave 2 (P1 — Alarm & Referential Integrity):** Fix `DA-005` (`ReminderScheduler.cancel` action), `DA-006`/`DA-007`/`DA-008`/`DA-013` (referential cleanup & guards), `DA-009` (UUID/deterministic habit log IDs), `DA-011`/`DA-027`/`DA-033` (alarm lifecycle), `DA-012` (`withTransaction`).
3. **Wave 3 (P1 — Import/Export & Tags):** Fix `DA-010`/`DA-010a`/`DA-010b`/`DA-031` (lossless JSON/CSV + RFC-4180 parser + safe merge), `DA-014`/`DA-015`/`DA-016`/`DA-017`.
4. **Wave 4 (P2/P3 — Hardening & Polish):** Fix `DA-018`–`DA-035` (`DateUtils` thread-safety & DST, backup rules, `FileProvider` scoping, `deleteCustomSound`, dead DAO cleanup, indexes).

---

## 13. Phase 2 Implementation Update

Phase 2 implementation was added after the read-only Phase 1 audit. This section
supersedes Phase 1's implementation recommendations where a fix is listed below.
The fixes use synthetic in-memory or temporary databases; no production user data
was accessed, reset, or deleted.

### Implemented changes (final verification pending)

| Issue IDs | Root cause addressed | Main files changed | Regression evidence planned |
|---|---|---|---|
| `DA-001`, `DA-003`, `DA-005`, `DA-016`, `DA-027`, `DA-033` | Reminder identity and receiver actions lacked dataset ownership; boot work did not retain the process; alarm operations could run for inactive datasets; snooze ignored its configured duration. | `ReminderScheduler.kt`, `ReminderReceiver.kt`, `BootReceiver.kt`, `FullScreenReminderActivity.kt`, `AndroidManifest.xml` | Colliding dataset IDs, dataset-specific alarm cancellation, plus code/manifest inspection. |
| `DA-002` | Migration path and primary keys were incomplete, and destructive fallback could erase data. | `AppDatabase.kt` | Synthetic v5 and v15 databases migrated through the registered path and retained representative records. |
| `DA-004`, `DA-014`, `DA-018`, `DA-019` | Dataset duplication/import flows could desynchronize active state or use unscoped preferences. | `LifeMaxxingRepository.kt`, `LifeMaxxingViewModel.kt`, `MainActivity.kt` | Repository/ViewModel dataset-switch and scoped tag-preference tests. |
| `DA-006`, `DA-007`, `DA-008`, `DA-009`, `DA-011`, `DA-012`, `DA-013` | Related records, area guards, concurrent habit-log writes, reset alarms, and multi-row mutations were not consistently isolated or atomic. | `LifeMaxxingRepository.kt`, `LifeMaxxingDao.kt`, `LifeMaxxingViewModel.kt` | Synthetic relationship cleanup, concurrency, reset/alarm, and area-guard tests; transaction inspection. |
| `DA-010`, `DA-010a`, `DA-010b`, `DA-017`, `DA-031` | Import/export omitted fields or could overwrite colliding IDs; tag export omitted its items. | `DataIOManager.kt`, `LifeMaxxingRepository.kt`, `LifeMaxxingViewModel.kt` | JSON/CSV round trips, reminder metadata, import collision/rollback, and export scoping tests. |
| `DA-034` (partial) | Explicitly empty or whitespace-only imported IDs bypassed the missing-ID fallback. | `DataIOManager.kt` | JSON, CSV bundle, and dedicated reminder CSV tests assert generated IDs are nonblank and unique. |
| `DA-023`, `DA-025` | Custom sound deletion and full-screen reminder completion did not fully reconcile persisted and OS state. | `LifeMaxxingViewModel.kt`, `FullScreenReminderActivity.kt` | Existing custom-sound test plus reminder lifecycle code review. |
| `DA-028`, `DA-029` | Backup and file-provider exposure exceeded the minimum required scope; exports lacked bounded cleanup/safe names. | `AndroidManifest.xml`, `backup_rules.xml`, `data_extraction_rules.xml`, `file_paths.xml`, `LifeMaxxingViewModel.kt` | Manifest/provider inspection and filename/temp-file behavior tests where available. |
| `DA-030` | CSV cells beginning with formula operators were not protected when opened in spreadsheet software. | `DataIOManager.kt` | Formula-cell neutralization and import round-trip regression test. |

### Findings still open or only partially addressed

- `DA-010`: dataset custom-tag and tag-color preferences are not included in
  portable dataset exports/imports.
- `DA-015`: journal tag removal behavior has not been verified as corrected.
- `DA-020`–`DA-022`: shared date formatter/DST calculation, anchored calendar
  presets, and overdue-goal wording remain outside this fix batch.
- `DA-024`: dataset summary count refresh after entity CRUD remains outstanding.
- `DA-026`: unused unscoped DAO overloads remain a future-maintenance risk.
- `DA-032`: Room schema export remains disabled; synthetic migration tests do not
  replace generated-schema migration verification.
- `DA-034` (partial): blank IDs now use nonblank generated fallbacks; this awaits
  consolidated regression verification. Ambiguous/invalid date normalization
  still needs explicit validation rules.
- `DA-035`: foreign-key/index hardening remains unimplemented; application-level
  guards and cleanup do not provide SQLite-enforced relationships.
- Hardware/locked-screen alarm behavior, backup restore behavior on physical
  devices, and multi-process scheduling were not validated on a device.

At this checkpoint, the changed implementation had **not yet received its final
consolidated test/build result or independent code review**. Phase 2 checklist
items must remain unverified until those gates complete; see
`DATA_AUDIT_CHECKLIST.md` for the final evidence and status.
