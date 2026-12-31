# LifeMaxxing OS — Data Management Audit Checklist

Tracks every finding from `DATA_AUDIT_REPORT.md`, its classification, reproduction evidence, and remediation status.

**Status Legend:**
- `[x]` Confirmed via automated test or direct code inspection (Phase 1)
- `[ ]` Pending fix & regression verification (Phase 2)

---

## P0 — Critical Findings

| ID | Type | Category | Summary | Affected Files | Automated Proof | Phase 1 Audit | Phase 2 Fix Verified |
|---|---|---|---|---|---|---|---|
| **DA-001** | Confirmed Bug | Dataset Isolation | Unscoped `getReminderById(id)` in `ReminderReceiver` & `FullScreenReminderActivity`, plus unscoped `getTaskById(taskId)` fallback | `ReminderReceiver.kt`, `FullScreenReminderActivity.kt`, `ReminderScheduler.kt` | `p0_unscopedGetReminderById_returnsWrongDatasetRowOnIdCollision` | [x] | [ ] |
| **DA-002** | Confirmed Bug | Migrations | Missing `MIGRATION_5_6` + incomplete `MIGRATION_2_3` composite PKs + `fallbackToDestructiveMigration(true)` wipes DB on upgrade | `AppDatabase.kt` | `p0_missingMigration5To6_triggersDestructiveWipeOnUpgradeToV15` | [x] | [ ] |
| **DA-003** | Confirmed Bug | Local Security | `ReminderReceiver` has `android:exported="true"` exposing internal alarm/task actions to third-party apps | `AndroidManifest.xml` | Static manifest audit | [x] | [ ] |
| **DA-004** | Confirmed Bug | Dataset Isolation | `ViewModel.duplicateDataset()` updates `prefs.currentDatasetId` without calling `repository.switchDataset(newId)` | `LifeMaxxingViewModel.kt`, `LifeMaxxingRepository.kt` | `p1_duplicateDataset_doesNotSwitchRepositoryActiveDatasetId` | [x] | [ ] |

---

## P1 — High Findings

| ID | Type | Category | Summary | Affected Files | Automated Proof | Phase 1 Audit | Phase 2 Fix Verified |
|---|---|---|---|---|---|---|---|
| **DA-005** | Confirmed Bug | Alarm Scheduling | `ReminderScheduler.cancel()` omits `ACTION_TRIGGER_REMINDER` on `Intent`, so `AlarmManager.cancel()` never cancels alarms | `ReminderScheduler.kt` | `p1_reminderSchedulerCancel_failsToCancelAlarmDueToMissingAction` | [x] | [ ] |
| **DA-006** | Confirmed Bug | Data Integrity | `duplicateDataset()` generates new task/goal IDs without remapping `reminder.taskId` and `reminder.goalId` | `LifeMaxxingRepository.kt` | `p1_duplicateDataset_breaksReminderTaskIdAndGoalIdReferences` | [x] | [ ] |
| **DA-007** | Confirmed Bug | CRUD / Integrity | `bulkDeleteTasks()` does not clear linked `reminders.taskId` (unlike single `deleteTask`) | `LifeMaxxingRepository.kt` | `p1_bulkDeleteTasks_leavesOrphanedReminderTaskId` | [x] | [ ] |
| **DA-008** | Confirmed Bug | CRUD / Integrity | `deleteGoal()` and `bulkDeleteGoals()` do not clear linked `reminders.goalId` | `LifeMaxxingRepository.kt` | Code inspection | [x] | [ ] |
| **DA-009** | Confirmed Bug | Data Integrity | `toggleHabitLog()` uses `System.currentTimeMillis().toString(36)` IDs; concurrent/same-ms calls overwrite logs via `REPLACE` | `LifeMaxxingRepository.kt` | `p1_concurrentToggleHabitLog_millisecondIdCollisionOverwritesHabitLogs` | [x] | [ ] |
| **DA-010** | Confirmed Bug | Import / Export | JSON round-trip drops `occurrencesJson`, `createdAt`/`updatedAt`, `missedAt`/`rescheduledAt`/`projectId`, title-only journal entries, and custom tags/colors | `DataIOManager.kt` | `p1_jsonRoundTrip_dropsOccurrencesJsonCreatedAtAndTitleOnlyJournal` | [x] | [ ] |
| **DA-010a** | Confirmed Bug | Import / Export | CSV round-trip drops `habitLogs`, `hashtags`, `journal.title`, and corrupts multi-line fields via `.lines()` split | `DataIOManager.kt` | `p1_csvRoundTrip_dropsHabitLogsHashtagsJournalTitleAndCorruptsMultilineNotes` | [x] | [ ] |
| **DA-010b** | Confirmed Bug | Import / Export | `ImportMode.MERGE_CURRENT` silently overwrites existing user records with matching IDs | `LifeMaxxingRepository.kt` | `p1_importMergeCurrent_silentlyOverwritesExistingRecordsWithMatchingIds` | [x] | [ ] |
| **DA-011** | Confirmed Bug | Alarm Scheduling | `resetAllData()`, `loadDemoData()`, `loadSixMonthRealisticPlan(false)`, and `REPLACE_CURRENT` do not cancel existing alarms before `clearDataset()` | `LifeMaxxingRepository.kt` | `p1_resetAllData_doesNotCancelScheduledAlarms` | [x] | [ ] |
| **DA-012** | Confirmed Bug | Transactions | Multi-step mutations (`duplicateDataset`, `insertPayloadForDataset`, `deleteDataset`, `deleteHabit`, `deleteTask`, `completeReminder`) are not wrapped in `withTransaction` | `LifeMaxxingRepository.kt` | Code inspection | [x] | [ ] |
| **DA-013** | Confirmed Bug | CRUD / Integrity | `deleteArea()` omits reminder `cat` check; `bulkDeleteAreas()` bypasses all in-use and minimum-1-area guards | `LifeMaxxingViewModel.kt`, `LifeMaxxingRepository.kt` | Code inspection | [x] | [ ] |
| **DA-014** | Confirmed Bug | Dataset Isolation | `ViewModel.renameTag()` writes renamed color to global `"tag_colors"` instead of `"tag_colors_$dsId"` | `LifeMaxxingViewModel.kt` | `p1_viewModelRenameTag_writesColorToGlobalUnscopedPrefsInsteadOfDatasetPrefs` | [x] | [ ] |
| **DA-015** | Confirmed Bug | CRUD (Journal) | `ViewModel.updateJournal()` unions `existingCleanTags + explicitTags`, making tag removal impossible | `LifeMaxxingViewModel.kt` | Code inspection | [x] | [ ] |
| **DA-016** | Confirmed Bug | Reminders | `ReminderReceiver.ACTION_SNOOZE` and `FullScreenReminderActivity.handleSnooze()` hardcode 5 minutes instead of `snoozeDurationMinutes` | `ReminderReceiver.kt`, `FullScreenReminderActivity.kt` | Code inspection | [x] | [ ] |
| **DA-027** | Potential Risk | Dataset Isolation | `insertPayloadForDataset()` schedules alarms even when `datasetId != currentDatasetId.value` (`switchToNew = false`) | `LifeMaxxingRepository.kt` | Code inspection | [x] | [ ] |
| **DA-033** | Potential Risk | Background / Boot | `ACTION_BOOT_COMPLETED` calls async `rescheduleAll()` without `goAsync()`, risking premature process kill | `ReminderReceiver.kt`, `ReminderScheduler.kt` | Code inspection | [x] | [ ] |

---

## P2 — Medium Findings

| ID | Type | Category | Summary | Affected Files | Automated Proof | Phase 1 Audit | Phase 2 Fix Verified |
|---|---|---|---|---|---|---|---|
| **DA-017** | Confirmed Bug | Export (Tags) | `exportSelectedTags()` populates `itemsArr` but never attaches it to the exported `JSONObject` | `LifeMaxxingViewModel.kt` | Code inspection | [x] | [ ] |
| **DA-018** | Confirmed Bug | Initialization | `initializeIfEmpty()` seeds `"default"` dataset but writes demo data into stale `currentDatasetId.value` if prefs differ | `LifeMaxxingRepository.kt` | Code inspection | [x] | [ ] |
| **DA-019** | Confirmed Bug | Dataset State | `loadSixMonthRealisticPlan()` and `executeImport(NEW_DATASET)` do not reload dataset tag prefs / reset UI filters | `LifeMaxxingViewModel.kt` | Code inspection | [x] | [ ] |
| **DA-020** | Confirmed Bug | Concurrency / Dates | `DateUtils.sdf` is a shared non-thread-safe `SimpleDateFormat`; `daysBetween` integer division fails across DST transitions | `DefaultData.kt` | Code inspection | [x] | [ ] |
| **DA-021** | Confirmed Bug | Calendar | `CalendarCalculator.getDateRangeForPreset()` ignores `anchorDate` for Yesterday / Last 7 / Last 30 days | `CalendarCalculator.kt` | Code inspection | [x] | [ ] |
| **DA-022** | Confirmed Bug | Analytics | Overdue goal insight displays raw negative `diff` (`"Deadline was -5 days ago"`) | `LifeMaxxingViewModel.kt` | Code inspection | [x] | [ ] |
| **DA-023** | Confirmed Bug | Settings / Files | `deleteCustomSound()` checks `_customSoundUri.contains(soundId)` (always false), leaving dangling deleted file path | `LifeMaxxingViewModel.kt` | `p1_deleteCustomSound_failsToClearActiveCustomSoundUri` | [x] | [ ] |
| **DA-028** | Potential Risk | Local Security | `android:allowBackup="true"` with empty `backup_rules.xml` / `data_extraction_rules.xml` backs up personal DB & prefs to cloud | `AndroidManifest.xml`, `backup_rules.xml`, `data_extraction_rules.xml` | Static audit | [x] | [ ] |
| **DA-029** | Potential Risk | Local Security | `FileProvider` exposes full `cacheDir`/`filesDir` (`path="."`); `shareFile()` does not sanitize filename or prune cached exports | `file_paths.xml`, `LifeMaxxingViewModel.kt` | Static audit | [x] | [ ] |
| **DA-031** | Potential Risk | Import / Export | Dedicated `exportRemindersJson` / `exportRemindersCsv` drop most reminder metadata fields | `DataIOManager.kt` | Code inspection | [x] | [ ] |
| **DA-032** | Potential Risk | Migrations | `@Database(exportSchema = false)` prevents automated schema diffing and `MigrationTestHelper` tests | `AppDatabase.kt` | Code inspection | [x] | [ ] |

---

## P3 — Low Findings

| ID | Type | Category | Summary | Affected Files | Automated Proof | Phase 1 Audit | Phase 2 Fix Verified |
|---|---|---|---|---|---|---|---|
| **DA-024** | Confirmed Bug | UI Caching | `_datasetSummaries` is not refreshed after single/bulk entity CRUD operations | `LifeMaxxingViewModel.kt` | Code inspection | [x] | [ ] |
| **DA-025** | Confirmed Bug | Reminders | `FullScreenReminderActivity.handleDone()` does not cancel/reschedule alarms and launches unscoped coroutine after `finish()` | `FullScreenReminderActivity.kt` | Code inspection | [x] | [ ] |
| **DA-026** | Confirmed Bug | DAO Hygiene | Dead unscoped `delete*(id)` and `getAll*()` methods remain in `LifeMaxxingDao` | `LifeMaxxingDao.kt` | Code inspection | [x] | [ ] |
| **DA-030** | Potential Risk | Local Security | CSV export does not neutralize spreadsheet formula injection prefixes (`=`, `+`, `-`, `@`) | `DataIOManager.kt` | Code inspection | [x] | [ ] |
| **DA-034** | Potential Risk | Import Validation | Empty `"id": ""` bypasses default ID generation; `normalizeDate()` silently falls back to `today()` and misparses `DD/MM/YYYY` | `DataIOManager.kt` | Code inspection | [x] | [ ] |
| **DA-035** | Potential Risk | Schema / Perf | Missing `@ForeignKey` constraints and secondary `@Index` annotations on `datasetId`, `habitId`, `taskId`, `date` | `Entities.kt` | Code inspection | [x] | [ ] |

---

## Phase 1 Verification Sign-Off

- [x] Complete codebase storage, entity, DAO, repository, ViewModel, receiver, IO, and security inspection completed
- [x] Isolated synthetic reproduction suite created at `app/src/test/java/com/example/DataAuditReproductionTests.kt`
- [x] Reproduction suite executed via `.\gradlew.bat --no-configuration-cache :app:testDebugUnitTest --tests "com.example.DataAuditReproductionTests"` (**13/13 passed**)
- [x] No production schemas or existing user data modified
- [x] Pre-existing dirty worktree changes preserved untouched

---

## Phase 2 Verification Status

The implementation has been changed, but the final consolidated Gradle test and
lint run and the independent review follow-up are pending. Keep every
**Phase 2 Fix Verified** cell unchecked until those gates complete. The original
13/13 Phase 1 result above describes only the original defect-reproduction suite;
it is not evidence that the current Phase 2 diff passes.
