package com.example.data.io

import com.example.data.local.DateUtils
import com.example.data.local.DemoPayload
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.ImportValidationReport
import com.example.data.model.JournalEntry
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object DataIOManager {

    fun validateAndParseJson(jsonString: String): Pair<ImportValidationReport, DemoPayload?> {
        val warnings = mutableListOf<String>()
        val errors = mutableListOf<String>()

        val trimmed = jsonString.trim()
        if (trimmed.isEmpty()) {
            return Pair(
                ImportValidationReport(false, "File or text is empty.", errors = listOf("Empty content")),
                null
            )
        }

        try {
            if (trimmed.startsWith("[")) {
                // Array of objects (tasks, goals, or reminders)
                val jsonArray = JSONArray(trimmed)
                val parsedTasks = mutableListOf<Task>()
                val parsedGoals = mutableListOf<Goal>()
                val parsedReminders = mutableListOf<Reminder>()

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.optJSONObject(i) ?: continue
                    if (obj.has("repeat") || (obj.has("time") && !obj.has("priority") && !obj.has("progress") && !obj.has("weeklyHours") && !obj.has("deadline") && !obj.has("start"))) {
                        // Reminder object
                        val rawTime = obj.optString("time", "12:00")
                        val tags = if (obj.has("hashtags")) {
                            val hObj = obj.opt("hashtags")
                            if (hObj is JSONArray) {
                                (0 until hObj.length()).map { hObj.getString(it) }
                            } else {
                                com.example.util.HashtagUtils.parse(obj.optString("hashtags", ""))
                            }
                        } else emptyList()
                        parsedReminders.add(
                            Reminder(
                                id = importedId(obj.optString("id", ""), "r_${UUID.randomUUID().toString().take(6)}"),
                                title = obj.optString("title", "Reminder #${i + 1}"),
                                time = DateUtils.normalizeTime(rawTime),
                                date = obj.optString("date", ""),
                                repeat = obj.optString("repeat", "daily"),
                                enabled = obj.optBoolean("enabled", true),
                                soundUri = obj.optString("soundUri", ""),
                                soundName = obj.optString("soundName", ""),
                                notes = obj.optString("notes", ""),
                                alertLevel = obj.optString("alertLevel", "normal"),
                                soundEnabled = obj.optBoolean("soundEnabled", true),
                                vibrationEnabled = obj.optBoolean("vibrationEnabled", true),
                                snoozeEnabled = obj.optBoolean("snoozeEnabled", true),
                                vibrationPattern = obj.optString("vibrationPattern", "Short"),
                                snoozeDurationMinutes = obj.optInt("snoozeDurationMinutes", 5),
                                hashtags = tags
                            )
                        )
                    } else if (obj.has("progress") || obj.has("importance") || obj.has("weeklyHours")) {
                        val tags = if (obj.has("hashtags")) {
                            val hObj = obj.opt("hashtags")
                            if (hObj is JSONArray) {
                                (0 until hObj.length()).map { hObj.getString(it) }
                            } else {
                                com.example.util.HashtagUtils.parse(obj.optString("hashtags", ""))
                            }
                        } else emptyList()
                        parsedGoals.add(
                            Goal(
                                id = importedId(obj.optString("id", ""), "g_${UUID.randomUUID().toString().take(6)}"),
                                title = obj.optString("title", "Goal #${i + 1}"),
                                cat = obj.optString("cat", obj.optString("area", "music")),
                                progress = obj.optInt("progress", 0).coerceIn(0, 100),
                                importance = obj.optInt("importance", 3).coerceIn(1, 5),
                                weeklyHours = obj.optDouble("weeklyHours", 3.0),
                                deadline = obj.optString("deadline", DateUtils.offsetDate(90)),
                                status = obj.optString("status", "active"),
                                notes = obj.optString("notes", ""),
                                hashtags = tags
                            )
                        )
                    } else {
                        val tags = if (obj.has("hashtags")) {
                            val hObj = obj.opt("hashtags")
                            if (hObj is JSONArray) {
                                (0 until hObj.length()).map { hObj.getString(it) }
                            } else {
                                com.example.util.HashtagUtils.parse(obj.optString("hashtags", ""))
                            }
                        } else emptyList()
                        parsedTasks.add(
                            Task(
                                id = importedId(obj.optString("id", ""), "t_${UUID.randomUUID().toString().take(6)}"),
                                title = obj.optString("title", "Task #${i + 1}"),
                                cat = obj.optString("cat", obj.optString("area", "music")),
                                date = normalizeDate(obj.optString("date", DateUtils.today()), warnings),
                                time = DateUtils.normalizeTime(obj.optString("time", "12:00")),
                                priority = obj.optString("priority", "Medium"),
                                done = obj.optBoolean("done", false),
                                notes = obj.optString("notes", ""),
                                createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                                hashtags = tags
                            )
                        )
                    }
                }

                val payload = DemoPayload(
                    areas = emptyList(),
                    habits = emptyList(),
                    habitLogs = emptyList(),
                    goals = parsedGoals,
                    tasks = parsedTasks,
                    events = emptyList(),
                    reminders = parsedReminders,
                    journal = emptyList()
                )

                val summary = when {
                    parsedReminders.isNotEmpty() && parsedTasks.isEmpty() && parsedGoals.isEmpty() ->
                        "Dedicated Reminder Dataset: ${parsedReminders.size} alarms parsed from array format."
                    else ->
                        "Parsed ${parsedTasks.size} tasks, ${parsedGoals.size} goals, ${parsedReminders.size} reminders from array format."
                }

                return Pair(
                    ImportValidationReport(
                        isValid = true,
                        summary = summary,
                        areasCount = payload.areas.size,
                        tasksCount = parsedTasks.size,
                        goalsCount = parsedGoals.size,
                        remindersCount = parsedReminders.size,
                        warnings = warnings
                    ),
                    payload
                )
            }

            val root = JSONObject(trimmed)

            val parsedAreas = mutableListOf<Area>()
            val areasArr = root.optJSONArray("areas")
            if (areasArr != null) {
                for (i in 0 until areasArr.length()) {
                    val obj = areasArr.optJSONObject(i) ?: continue
                    val id = importedId(obj.optString("id", ""), "area_${i + 1}")
                    val name = obj.optString("name", "Area $id")
                    val icon = obj.optString("icon", "spark")
                    val weight = obj.optInt("weight", 3).coerceIn(1, 5)
                    val active = obj.optBoolean("active", true)
                    parsedAreas.add(Area(id, name, icon, weight, active))
                }
            }

            val parsedTasks = mutableListOf<Task>()
            val tasksArr = root.optJSONArray("tasks")
            if (tasksArr != null) {
                for (i in 0 until tasksArr.length()) {
                    val obj = tasksArr.optJSONObject(i) ?: continue
                    val title = obj.optString("title", "").trim()
                    if (title.isEmpty()) continue
                    val tags = if (obj.has("hashtags")) {
                        val hObj = obj.opt("hashtags")
                        if (hObj is JSONArray) (0 until hObj.length()).map { hObj.getString(it) }
                        else com.example.util.HashtagUtils.parse(obj.optString("hashtags", ""))
                    } else emptyList()
                    parsedTasks.add(
                        Task(
                            id = importedId(obj.optString("id", ""), "t_${UUID.randomUUID().toString().take(6)}"),
                            title = title,
                            cat = obj.optString("cat", obj.optString("area", "music")),
                            date = normalizeDate(obj.optString("date", DateUtils.today()), warnings),
                            time = obj.optString("time", ""),
                            priority = obj.optString("priority", "Medium"),
                            done = obj.optBoolean("done", false),
                            notes = obj.optString("notes", ""),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            hashtags = tags
                        )
                    )
                }
            }

            val parsedHabits = mutableListOf<Habit>()
            val habitsArr = root.optJSONArray("habits")
            if (habitsArr != null) {
                for (i in 0 until habitsArr.length()) {
                    val obj = habitsArr.optJSONObject(i) ?: continue
                    val name = obj.optString("name", "").trim()
                    if (name.isEmpty()) continue
                    val tags = if (obj.has("hashtags")) {
                        val hObj = obj.opt("hashtags")
                        if (hObj is JSONArray) (0 until hObj.length()).map { hObj.getString(it) }
                        else com.example.util.HashtagUtils.parse(obj.optString("hashtags", ""))
                    } else emptyList()
                    parsedHabits.add(
                        Habit(
                            id = importedId(obj.optString("id", ""), "h_${UUID.randomUUID().toString().take(6)}"),
                            name = name,
                            cat = obj.optString("cat", obj.optString("area", "music")),
                            target = obj.optInt("target", 5).coerceIn(1, 7),
                            unit = obj.optString("unit", "sessions/week"),
                            active = obj.optBoolean("active", true),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            hashtags = tags
                        )
                    )
                }
            }

            val parsedLogs = mutableListOf<HabitLog>()
            val logsArr = root.optJSONArray("habitLogs")
            if (logsArr != null) {
                for (i in 0 until logsArr.length()) {
                    val obj = logsArr.optJSONObject(i) ?: continue
                    val habitId = obj.optString("habitId", "")
                    val date = normalizeDate(obj.optString("date", DateUtils.today()), warnings)
                    if (habitId.isNotEmpty()) {
                        parsedLogs.add(
                            HabitLog(
                                id = importedId(obj.optString("id", ""), "hl_${UUID.randomUUID().toString().take(6)}"),
                                habitId = habitId,
                                date = date
                            )
                        )
                    }
                }
            }

            val parsedGoals = mutableListOf<Goal>()
            val goalsArr = root.optJSONArray("goals")
            if (goalsArr != null) {
                for (i in 0 until goalsArr.length()) {
                    val obj = goalsArr.optJSONObject(i) ?: continue
                    val title = obj.optString("title", "").trim()
                    if (title.isEmpty()) continue
                    val tags = if (obj.has("hashtags")) {
                        val hObj = obj.opt("hashtags")
                        if (hObj is JSONArray) (0 until hObj.length()).map { hObj.getString(it) }
                        else com.example.util.HashtagUtils.parse(obj.optString("hashtags", ""))
                    } else emptyList()
                    parsedGoals.add(
                        Goal(
                            id = importedId(obj.optString("id", ""), "g_${UUID.randomUUID().toString().take(6)}"),
                            title = title,
                            cat = obj.optString("cat", obj.optString("area", "music")),
                            progress = obj.optInt("progress", 0).coerceIn(0, 100),
                            importance = obj.optInt("importance", 3).coerceIn(1, 5),
                            weeklyHours = obj.optDouble("weeklyHours", 3.0),
                            deadline = normalizeDate(obj.optString("deadline", DateUtils.offsetDate(90)), warnings),
                            status = obj.optString("status", "active"),
                            notes = obj.optString("notes", ""),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            hashtags = tags
                        )
                    )
                }
            }

            val parsedEvents = mutableListOf<ScheduleEvent>()
            val eventsArr = root.optJSONArray("events")
            if (eventsArr != null) {
                for (i in 0 until eventsArr.length()) {
                    val obj = eventsArr.optJSONObject(i) ?: continue
                    val title = obj.optString("title", "").trim()
                    if (title.isEmpty()) continue
                    val tags = if (obj.has("hashtags")) {
                        val hObj = obj.opt("hashtags")
                        if (hObj is JSONArray) (0 until hObj.length()).map { hObj.getString(it) }
                        else com.example.util.HashtagUtils.parse(obj.optString("hashtags", ""))
                    } else emptyList()
                    parsedEvents.add(
                        ScheduleEvent(
                            id = importedId(obj.optString("id", ""), "e_${UUID.randomUUID().toString().take(6)}"),
                            title = title,
                            cat = obj.optString("cat", obj.optString("area", "music")),
                            date = normalizeDate(obj.optString("date", DateUtils.today()), warnings),
                            start = obj.optString("start", "09:00"),
                            end = obj.optString("end", "10:00"),
                            notes = obj.optString("notes", ""),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            hashtags = tags
                        )
                    )
                }
            }

            val parsedReminders = mutableListOf<Reminder>()
            val remArr = root.optJSONArray("reminders")
            if (remArr != null) {
                for (i in 0 until remArr.length()) {
                    val obj = remArr.optJSONObject(i) ?: continue
                    val title = obj.optString("title", "").trim()
                    if (title.isEmpty()) continue
                    val tags = if (obj.has("hashtags")) {
                        val hObj = obj.opt("hashtags")
                        if (hObj is JSONArray) (0 until hObj.length()).map { hObj.getString(it) }
                        else com.example.util.HashtagUtils.parse(obj.optString("hashtags", ""))
                    } else emptyList()
                    parsedReminders.add(
                        Reminder(
                            id = importedId(obj.optString("id", ""), "r_${UUID.randomUUID().toString().take(6)}"),
                            title = title,
                            time = obj.optString("time", "19:00"),
                            date = obj.optString("date", ""),
                            repeat = obj.optString("repeat", "daily"),
                            customDaysOfWeek = obj.optString("customDaysOfWeek", ""),
                            enabled = obj.optBoolean("enabled", true),
                            soundUri = obj.optString("soundUri", ""),
                            soundName = obj.optString("soundName", ""),
                            notes = obj.optString("notes", ""),
                            taskId = obj.optString("taskId", ""),
                            goalId = obj.optString("goalId", ""),
                            cat = obj.optString("cat", obj.optString("area", "mindset")),
                            priority = obj.optString("priority", "Medium"),
                            status = obj.optString("status", "scheduled"),
                            source = obj.optString("source", "Imported"),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            completedAt = obj.optLong("completedAt", 0L),
                            missedAt = obj.optLong("missedAt", 0L),
                            snoozedUntil = obj.optLong("snoozedUntil", 0L),
                            rescheduledAt = obj.optLong("rescheduledAt", 0L),
                            historyJson = obj.optString("historyJson", "[]"),
                            commentsJson = obj.optString("commentsJson", "[]"),
                            occurrencesJson = obj.optString("occurrencesJson", "[]"),
                            projectId = obj.optString("projectId", ""),
                            alertLevel = obj.optString("alertLevel", "normal"),
                            soundEnabled = obj.optBoolean("soundEnabled", true),
                            vibrationEnabled = obj.optBoolean("vibrationEnabled", true),
                            snoozeEnabled = obj.optBoolean("snoozeEnabled", true),
                            vibrationPattern = obj.optString("vibrationPattern", "Short"),
                            snoozeDurationMinutes = obj.optInt("snoozeDurationMinutes", 5),
                            hashtags = tags
                        )
                    )
                }
            }

            val parsedJournal = mutableListOf<JournalEntry>()
            val jourArr = root.optJSONArray("journal")
            if (jourArr != null) {
                for (i in 0 until jourArr.length()) {
                    val obj = jourArr.optJSONObject(i) ?: continue
                    val text = obj.optString("text", "").trim()
                    val title = obj.optString("title", "").trim()
                    if (text.isEmpty() && title.isEmpty()) continue
                    val tags = if (obj.has("hashtags")) {
                        val hObj = obj.opt("hashtags")
                        if (hObj is JSONArray) (0 until hObj.length()).map { hObj.getString(it) }
                        else com.example.util.HashtagUtils.parse(obj.optString("hashtags", ""))
                    } else emptyList()
                    parsedJournal.add(
                        JournalEntry(
                            id = importedId(obj.optString("id", ""), "j_${UUID.randomUUID().toString().take(6)}"),
                            date = normalizeDate(obj.optString("date", DateUtils.today()), warnings),
                            text = text,
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            hashtags = tags,
                            title = title,
                            updatedAt = obj.optLong("updatedAt", obj.optLong("createdAt", System.currentTimeMillis()))
                        )
                    )
                }
            }

            val payload = DemoPayload(
                areas = parsedAreas,
                habits = parsedHabits,
                habitLogs = parsedLogs,
                goals = parsedGoals,
                tasks = parsedTasks,
                events = parsedEvents,
                reminders = parsedReminders,
                journal = parsedJournal
            )

            // Perform Referential Integrity & Relationship Auditing
            val areaIds = parsedAreas.map { it.id }.toSet()
            val habitIds = parsedHabits.map { it.id }.toSet()
            val taskIds = parsedTasks.map { it.id }.toSet()
            val goalIds = parsedGoals.map { it.id }.toSet()

            if (areaIds.isNotEmpty()) {
                parsedGoals.forEach { g ->
                    if (g.cat.isNotBlank() && !areaIds.contains(g.cat)) {
                        warnings.add("Goal '${g.title}' references area '${g.cat}' which is absent from imported areas.")
                    }
                }
                parsedTasks.forEach { t ->
                    if (t.cat.isNotBlank() && !areaIds.contains(t.cat)) {
                        warnings.add("Task '${t.title}' references area '${t.cat}' which is absent from imported areas.")
                    }
                }
                parsedHabits.forEach { h ->
                    if (h.cat.isNotBlank() && !areaIds.contains(h.cat)) {
                        warnings.add("Habit '${h.name}' references area '${h.cat}' which is absent from imported areas.")
                    }
                }
                parsedEvents.forEach { e ->
                    if (e.cat.isNotBlank() && !areaIds.contains(e.cat)) {
                        warnings.add("Event '${e.title}' references area '${e.cat}' which is absent from imported areas.")
                    }
                }
            }

            if (habitIds.isNotEmpty()) {
                parsedLogs.forEach { l ->
                    if (l.habitId.isNotBlank() && !habitIds.contains(l.habitId)) {
                        warnings.add("Habit log references unknown habit ID '${l.habitId}'.")
                    }
                }
            }

            parsedReminders.forEach { r ->
                if (r.taskId.isNotBlank() && taskIds.isNotEmpty() && !taskIds.contains(r.taskId)) {
                    warnings.add("Reminder '${r.title}' references unknown task ID '${r.taskId}'.")
                }
                if (r.goalId.isNotBlank() && goalIds.isNotEmpty() && !goalIds.contains(r.goalId)) {
                    warnings.add("Reminder '${r.title}' references unknown goal ID '${r.goalId}'.")
                }
            }

            val totalItems = parsedTasks.size + parsedGoals.size + parsedHabits.size + parsedEvents.size + parsedReminders.size
            if (totalItems == 0) {
                warnings.add("JSON contained no tasks, goals, habits, or reminders.")
            }

            val summary = "Valid LifeMaxxing JSON: ${parsedTasks.size} tasks, ${parsedGoals.size} goals, ${parsedHabits.size} habits, ${parsedEvents.size} events, ${parsedReminders.size} reminders, ${parsedJournal.size} journal entries."
            return Pair(
                ImportValidationReport(
                    isValid = true,
                    summary = summary,
                    areasCount = parsedAreas.size,
                    tasksCount = parsedTasks.size,
                    habitsCount = parsedHabits.size,
                    goalsCount = parsedGoals.size,
                    eventsCount = parsedEvents.size,
                    remindersCount = parsedReminders.size,
                    journalCount = parsedJournal.size,
                    warnings = warnings
                ),
                payload
            )

        } catch (e: Exception) {
            errors.add("JSON parsing error: ${e.message}")
            return Pair(
                ImportValidationReport(false, "Invalid JSON format: ${e.message}", errors = errors),
                null
            )
        }
    }

    fun validateAndParseCsv(csvContent: String): Pair<ImportValidationReport, DemoPayload?> {
        val warnings = mutableListOf<String>()
        val errors = mutableListOf<String>()

        val trimmed = csvContent.trim()
        if (trimmed.isEmpty()) {
            return Pair(
                ImportValidationReport(false, "CSV content is empty.", errors = listOf("Empty content")),
                null
            )
        }

        try {
            val lines = parseCsvRecords(trimmed)
            var currentSection = ""

            val parsedAreas = mutableListOf<Area>()
            val parsedTasks = mutableListOf<Task>()
            val parsedHabits = mutableListOf<Habit>()
            val parsedHabitLogs = mutableListOf<HabitLog>()
            val parsedGoals = mutableListOf<Goal>()
            val parsedEvents = mutableListOf<ScheduleEvent>()
            val parsedReminders = mutableListOf<Reminder>()
            val parsedJournal = mutableListOf<JournalEntry>()

            var headers = listOf<String>()

            // Check if this is a sectioned bundle or a single table CSV
            val isSectioned = lines.any { line ->
                val upper = line.trim().uppercase()
                upper == "AREAS" || upper == "TASKS" || upper == "GOALS" || upper == "HABITS" ||
                    upper == "HABIT_LOGS" || upper == "SCHEDULE" || upper == "REMINDERS" || upper == "JOURNAL"
            }

            if (!isSectioned) {
                // Handle single-table CSV (e.g. exported tasks or goals list)
                val firstLine = lines.firstOrNull()?.let { parseCsvLine(it) } ?: emptyList()
                val lowerHeaders = firstLine.map { it.lowercase().trim() }

                if (lowerHeaders.contains("progress") || lowerHeaders.contains("importance")) {
                    currentSection = "GOALS"
                } else if (lowerHeaders.contains("target") || lowerHeaders.contains("unit")) {
                    currentSection = "HABITS"
                } else if (lowerHeaders.contains("repeat") || (lowerHeaders.contains("time") && !lowerHeaders.contains("priority") && !lowerHeaders.contains("cat"))) {
                    currentSection = "REMINDERS"
                } else {
                    currentSection = "TASKS"
                }
                headers = lowerHeaders

                for (idx in 1 until lines.size) {
                    val line = lines[idx].trim()
                    if (line.isEmpty()) continue
                    val cells = parseCsvLine(line)
                    val rowMap = headers.zip(cells).toMap()

                    when (currentSection) {
                        "REMINDERS" -> {
                            val title = rowMap["title"] ?: rowMap["name"] ?: continue
                            val rawTime = rowMap["time"] ?: "19:00"
                            parsedReminders.add(
                                Reminder(
                                    id = importedId(rowMap["id"], "r_${UUID.randomUUID().toString().take(6)}"),
                                    title = title,
                                    time = DateUtils.normalizeTime(rawTime),
                                    date = rowMap["date"] ?: "",
                                    repeat = rowMap["repeat"] ?: "daily",
                                    customDaysOfWeek = rowMap["customdaysofweek"] ?: "",
                                    enabled = rowMap["enabled"]?.toBooleanStrictOrNull() ?: true,
                                    soundUri = rowMap["sounduri"] ?: "",
                                    soundName = rowMap["soundname"] ?: "",
                                    notes = rowMap["notes"] ?: "",
                                    taskId = rowMap["taskid"] ?: "",
                                    goalId = rowMap["goalid"] ?: "",
                                    projectId = rowMap["projectid"] ?: "",
                                    cat = rowMap["cat"] ?: rowMap["area"] ?: "mindset",
                                    priority = rowMap["priority"] ?: "Medium",
                                    status = rowMap["status"] ?: "scheduled",
                                    source = rowMap["source"] ?: "Imported",
                                    createdAt = rowMap["createdat"]?.toLongOrNull() ?: System.currentTimeMillis(),
                                    completedAt = rowMap["completedat"]?.toLongOrNull() ?: 0L,
                                    missedAt = rowMap["missedat"]?.toLongOrNull() ?: 0L,
                                    snoozedUntil = rowMap["snoozeduntil"]?.toLongOrNull() ?: 0L,
                                    rescheduledAt = rowMap["rescheduledat"]?.toLongOrNull() ?: 0L,
                                    historyJson = rowMap["historyjson"] ?: "[]",
                                    commentsJson = rowMap["commentsjson"] ?: "[]",
                                    occurrencesJson = rowMap["occurrencesjson"] ?: "[]",
                                    alertLevel = rowMap["alertlevel"] ?: "normal",
                                    soundEnabled = rowMap["soundenabled"]?.toBooleanStrictOrNull() ?: true,
                                    vibrationEnabled = rowMap["vibrationenabled"]?.toBooleanStrictOrNull() ?: true,
                                    snoozeEnabled = rowMap["snoozeenabled"]?.toBooleanStrictOrNull() ?: true,
                                    vibrationPattern = rowMap["vibrationpattern"] ?: "Short",
                                    snoozeDurationMinutes = rowMap["snoozedurationminutes"]?.toIntOrNull() ?: 5,
                                    hashtags = com.example.util.HashtagUtils.parse(rowMap["hashtags"] ?: "")
                                )
                            )
                        }
                        "GOALS" -> {
                            val title = rowMap["title"] ?: rowMap["name"] ?: continue
                            parsedGoals.add(
                                Goal(
                                    id = importedId(rowMap["id"], "g_${UUID.randomUUID().toString().take(6)}"),
                                    title = title,
                                    cat = rowMap["area"] ?: rowMap["cat"] ?: "music",
                                    progress = rowMap["progress"]?.toIntOrNull() ?: 0,
                                    importance = rowMap["importance"]?.toIntOrNull() ?: 3,
                                    weeklyHours = rowMap["weeklyhours"]?.toDoubleOrNull() ?: 3.0,
                                    deadline = normalizeDate(rowMap["deadline"] ?: DateUtils.offsetDate(90), warnings),
                                    status = rowMap["status"] ?: "active",
                                    notes = rowMap["notes"] ?: "",
                                    createdAt = rowMap["createdat"]?.toLongOrNull() ?: System.currentTimeMillis(),
                                    hashtags = com.example.util.HashtagUtils.parse(rowMap["hashtags"] ?: "")
                                )
                            )
                        }
                        "HABITS" -> {
                            val name = rowMap["name"] ?: rowMap["title"] ?: continue
                            parsedHabits.add(
                                Habit(
                                    id = importedId(rowMap["id"], "h_${UUID.randomUUID().toString().take(6)}"),
                                    name = name,
                                    cat = rowMap["area"] ?: rowMap["cat"] ?: "music",
                                    target = rowMap["target"]?.toIntOrNull() ?: 5,
                                    unit = rowMap["unit"] ?: "sessions/week",
                                    active = rowMap["active"]?.toBooleanStrictOrNull() ?: true,
                                    createdAt = rowMap["createdat"]?.toLongOrNull() ?: System.currentTimeMillis(),
                                    hashtags = com.example.util.HashtagUtils.parse(rowMap["hashtags"] ?: "")
                                )
                            )
                        }
                        else -> {
                            val title = rowMap["title"] ?: rowMap["task"] ?: rowMap["name"] ?: continue
                            parsedTasks.add(
                                Task(
                                    id = importedId(rowMap["id"], "t_${UUID.randomUUID().toString().take(6)}"),
                                    title = title,
                                    cat = rowMap["area"] ?: rowMap["cat"] ?: "music",
                                    date = normalizeDate(rowMap["date"] ?: DateUtils.today(), warnings),
                                    time = rowMap["time"] ?: "",
                                    priority = rowMap["priority"] ?: "Medium",
                                    done = rowMap["done"]?.toBooleanStrictOrNull() ?: false,
                                    notes = rowMap["notes"] ?: "",
                                    createdAt = rowMap["createdat"]?.toLongOrNull() ?: System.currentTimeMillis(),
                                    hashtags = com.example.util.HashtagUtils.parse(rowMap["hashtags"] ?: "")
                                )
                            )
                        }
                    }
                }
            } else {
                // Parse multi-section bundle
                var headerLine = true
                for (line in lines) {
                    val trimmedLine = line.trim()
                    if (trimmedLine.isEmpty()) continue

                    val sectionMatch = when (trimmedLine.uppercase()) {
                        "AREAS" -> "AREAS"
                        "TASKS" -> "TASKS"
                        "HABITS" -> "HABITS"
                        "HABIT_LOGS" -> "HABIT_LOGS"
                        "GOALS" -> "GOALS"
                        "SCHEDULE" -> "SCHEDULE"
                        "REMINDERS" -> "REMINDERS"
                        "JOURNAL" -> "JOURNAL"
                        else -> null
                    }

                    if (sectionMatch != null) {
                        currentSection = sectionMatch
                        headerLine = true
                        continue
                    }

                    val cells = parseCsvLine(trimmedLine)
                    if (headerLine) {
                        headers = cells.map { it.lowercase().trim() }
                        headerLine = false
                        continue
                    }

                    val rowMap = headers.zip(cells).toMap()

                    when (currentSection) {
                        "AREAS" -> {
                            val name = rowMap["name"] ?: continue
                            val id = importedId(rowMap["id"], name.lowercase().replace(" ", "_"))
                            parsedAreas.add(
                                Area(
                                    id = id,
                                    name = name,
                                    icon = rowMap["icon"] ?: "spark",
                                    weight = rowMap["weight"]?.toIntOrNull() ?: 3,
                                    active = rowMap["active"]?.toBooleanStrictOrNull() ?: true
                                )
                            )
                        }
                        "TASKS" -> {
                            val title = rowMap["title"] ?: continue
                            parsedTasks.add(
                                Task(
                                    id = importedId(rowMap["id"], "t_${UUID.randomUUID().toString().take(6)}"),
                                    title = title,
                                    cat = rowMap["area"] ?: rowMap["cat"] ?: "music",
                                    date = normalizeDate(rowMap["date"] ?: DateUtils.today(), warnings),
                                    time = rowMap["time"] ?: "",
                                    priority = rowMap["priority"] ?: "Medium",
                                    done = rowMap["done"]?.toBooleanStrictOrNull() ?: false,
                                    notes = rowMap["notes"] ?: "",
                                    createdAt = rowMap["createdat"]?.toLongOrNull() ?: System.currentTimeMillis(),
                                    hashtags = com.example.util.HashtagUtils.parse(rowMap["hashtags"] ?: "")
                                )
                            )
                        }
                        "HABITS" -> {
                            val name = rowMap["name"] ?: continue
                            parsedHabits.add(
                                Habit(
                                    id = importedId(rowMap["id"], "h_${UUID.randomUUID().toString().take(6)}"),
                                    name = name,
                                    cat = rowMap["area"] ?: rowMap["cat"] ?: "music",
                                    target = rowMap["target"]?.toIntOrNull() ?: 5,
                                    unit = rowMap["unit"] ?: "sessions/week",
                                    active = rowMap["active"]?.toBooleanStrictOrNull() ?: true,
                                    createdAt = rowMap["createdat"]?.toLongOrNull() ?: System.currentTimeMillis(),
                                    hashtags = com.example.util.HashtagUtils.parse(rowMap["hashtags"] ?: "")
                                )
                            )
                        }
                        "HABIT_LOGS" -> {
                            val habitId = rowMap["habitid"] ?: continue
                            parsedHabitLogs.add(
                                HabitLog(
                                    id = importedId(rowMap["id"], "hl_${UUID.randomUUID().toString().take(6)}"),
                                    habitId = habitId,
                                    date = normalizeDate(rowMap["date"] ?: DateUtils.today(), warnings)
                                )
                            )
                        }
                        "GOALS" -> {
                            val title = rowMap["title"] ?: continue
                            parsedGoals.add(
                                Goal(
                                    id = importedId(rowMap["id"], "g_${UUID.randomUUID().toString().take(6)}"),
                                    title = title,
                                    cat = rowMap["area"] ?: rowMap["cat"] ?: "music",
                                    progress = rowMap["progress"]?.toIntOrNull() ?: 0,
                                    importance = rowMap["importance"]?.toIntOrNull() ?: 3,
                                    weeklyHours = rowMap["weeklyhours"]?.toDoubleOrNull() ?: 3.0,
                                    deadline = normalizeDate(rowMap["deadline"] ?: DateUtils.offsetDate(90), warnings),
                                    status = rowMap["status"] ?: "active",
                                    notes = rowMap["notes"] ?: "",
                                    createdAt = rowMap["createdat"]?.toLongOrNull() ?: System.currentTimeMillis(),
                                    hashtags = com.example.util.HashtagUtils.parse(rowMap["hashtags"] ?: "")
                                )
                            )
                        }
                        "SCHEDULE" -> {
                            val title = rowMap["title"] ?: continue
                            parsedEvents.add(
                                ScheduleEvent(
                                    id = importedId(rowMap["id"], "e_${UUID.randomUUID().toString().take(6)}"),
                                    title = title,
                                    cat = rowMap["area"] ?: rowMap["cat"] ?: "music",
                                    date = normalizeDate(rowMap["date"] ?: DateUtils.today(), warnings),
                                    start = rowMap["start"] ?: "09:00",
                                    end = rowMap["end"] ?: "10:00",
                                    notes = rowMap["notes"] ?: "",
                                    createdAt = rowMap["createdat"]?.toLongOrNull() ?: System.currentTimeMillis(),
                                    hashtags = com.example.util.HashtagUtils.parse(rowMap["hashtags"] ?: "")
                                )
                            )
                        }
                        "REMINDERS" -> {
                            val title = rowMap["title"] ?: continue
                            parsedReminders.add(
                                Reminder(
                                    id = importedId(rowMap["id"], "r_${UUID.randomUUID().toString().take(6)}"),
                                    title = title,
                                    time = DateUtils.normalizeTime(rowMap["time"] ?: "19:00"),
                                    date = rowMap["date"] ?: "",
                                    repeat = rowMap["repeat"] ?: "daily",
                                    customDaysOfWeek = rowMap["customdaysofweek"] ?: "",
                                    enabled = rowMap["enabled"]?.toBooleanStrictOrNull() ?: true,
                                    soundUri = rowMap["sounduri"] ?: "",
                                    soundName = rowMap["soundname"] ?: "",
                                    notes = rowMap["notes"] ?: "",
                                    taskId = rowMap["taskid"] ?: "",
                                    goalId = rowMap["goalid"] ?: "",
                                    projectId = rowMap["projectid"] ?: "",
                                    cat = rowMap["cat"] ?: rowMap["area"] ?: "mindset",
                                    priority = rowMap["priority"] ?: "Medium",
                                    status = rowMap["status"] ?: "scheduled",
                                    source = rowMap["source"] ?: "Imported",
                                    createdAt = rowMap["createdat"]?.toLongOrNull() ?: System.currentTimeMillis(),
                                    completedAt = rowMap["completedat"]?.toLongOrNull() ?: 0L,
                                    missedAt = rowMap["missedat"]?.toLongOrNull() ?: 0L,
                                    snoozedUntil = rowMap["snoozeduntil"]?.toLongOrNull() ?: 0L,
                                    rescheduledAt = rowMap["rescheduledat"]?.toLongOrNull() ?: 0L,
                                    historyJson = rowMap["historyjson"] ?: "[]",
                                    commentsJson = rowMap["commentsjson"] ?: "[]",
                                    occurrencesJson = rowMap["occurrencesjson"] ?: "[]",
                                    alertLevel = rowMap["alertlevel"] ?: "normal",
                                    soundEnabled = rowMap["soundenabled"]?.toBooleanStrictOrNull() ?: true,
                                    vibrationEnabled = rowMap["vibrationenabled"]?.toBooleanStrictOrNull() ?: true,
                                    snoozeEnabled = rowMap["snoozeenabled"]?.toBooleanStrictOrNull() ?: true,
                                    vibrationPattern = rowMap["vibrationpattern"] ?: "Short",
                                    snoozeDurationMinutes = rowMap["snoozedurationminutes"]?.toIntOrNull() ?: 5,
                                    hashtags = com.example.util.HashtagUtils.parse(rowMap["hashtags"] ?: "")
                                )
                            )
                        }
                        "JOURNAL" -> {
                            val text = rowMap["text"] ?: continue
                            parsedJournal.add(
                                JournalEntry(
                                    id = importedId(rowMap["id"], "j_${UUID.randomUUID().toString().take(6)}"),
                                    date = normalizeDate(rowMap["date"] ?: DateUtils.today(), warnings),
                                    text = text,
                                    title = rowMap["title"] ?: "",
                                    createdAt = rowMap["createdat"]?.toLongOrNull() ?: System.currentTimeMillis(),
                                    updatedAt = rowMap["updatedat"]?.toLongOrNull() ?: System.currentTimeMillis(),
                                    hashtags = com.example.util.HashtagUtils.parse(rowMap["hashtags"] ?: "")
                                )
                            )
                        }
                    }
                }
            }

            val payload = DemoPayload(
                areas = parsedAreas,
                habits = parsedHabits,
                habitLogs = parsedHabitLogs,
                goals = parsedGoals,
                tasks = parsedTasks,
                events = parsedEvents,
                reminders = parsedReminders,
                journal = parsedJournal
            )

            val summary = "Valid LifeMaxxing CSV: ${parsedTasks.size} tasks, ${parsedGoals.size} goals, ${parsedHabits.size} habits, ${parsedEvents.size} events, ${parsedReminders.size} reminders."
            return Pair(
                ImportValidationReport(
                    isValid = true,
                    summary = summary,
                    areasCount = parsedAreas.size,
                    tasksCount = parsedTasks.size,
                    habitsCount = parsedHabits.size,
                    goalsCount = parsedGoals.size,
                    eventsCount = parsedEvents.size,
                    remindersCount = parsedReminders.size,
                    journalCount = parsedJournal.size,
                    warnings = warnings
                ),
                payload
            )
        } catch (e: Exception) {
            errors.add("CSV parsing error: ${e.message}")
            return Pair(
                ImportValidationReport(false, "Invalid CSV format: ${e.message}", errors = errors),
                null
            )
        }
    }

    private fun normalizeDate(raw: String, warnings: MutableList<String>): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return DateUtils.today()
        // If matches YYYY-MM-DD
        if (trimmed.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) {
            return trimmed
        }
        // Handle common formats like DD/MM/YYYY or MM/DD/YYYY
        if (trimmed.contains("/")) {
            val parts = trimmed.split("/")
            if (parts.size == 3) {
                if (parts[2].length == 4) {
                    val y = parts[2]
                    val m = parts[0].padStart(2, '0')
                    val d = parts[1].padStart(2, '0')
                    warnings.add("Normalized date '$trimmed' to '$y-$m-$d'")
                    return "$y-$m-$d"
                }
            }
        }
        return DateUtils.today()
    }

    private fun parseCsvRecords(csv: String): List<String> {
        val records = mutableListOf<String>()
        val record = StringBuilder()
        var inQuotes = false
        var index = 0
        while (index < csv.length) {
            val char = csv[index]
            if (char == '"') {
                if (inQuotes && index + 1 < csv.length && csv[index + 1] == '"') {
                    record.append("\"\"")
                    index++
                } else {
                    inQuotes = !inQuotes
                    record.append(char)
                }
            } else if ((char == '\n' || char == '\r') && !inQuotes) {
                if (record.isNotEmpty()) records.add(record.toString())
                record.clear()
                if (char == '\r' && index + 1 < csv.length && csv[index + 1] == '\n') index++
            } else {
                record.append(char)
            }
            index++
        }
        require(!inQuotes) { "CSV contains an unclosed quoted field" }
        if (record.isNotEmpty()) records.add(record.toString())
        return records
    }

    private fun importedId(candidate: String?, fallback: String): String =
        candidate?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) } ?: fallback

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '\"') {
                if (inQuotes && i + 1 < line.length && line[i + 1] == '\"') {
                    sb.append('\"')
                    i++
                } else {
                    inQuotes = !inQuotes
                }
            } else if (c == ',' && !inQuotes) {
                result.add(decodeSpreadsheetLiteral(sb.toString().trim()))
                sb.clear()
            } else {
                sb.append(c)
            }
            i++
        }
        result.add(decodeSpreadsheetLiteral(sb.toString().trim()))
        return result
    }

    private fun decodeSpreadsheetLiteral(value: String): String {
        val formulaCharacters = "=+-@"
        return when {
            value.length > 2 && value.startsWith("''") && value[2] in formulaCharacters -> value.drop(1)
            value.length > 1 && value[0] == '\'' && value[1] in formulaCharacters -> value.drop(1)
            else -> value
        }
    }

    fun exportJson(payload: DemoPayload): String {
        val root = JSONObject()
        root.put("version", 9)
        root.put("exportDate", DateUtils.today())

        val areasArray = JSONArray()
        payload.areas.forEach {
            areasArray.put(JSONObject().apply {
                put("id", it.id); put("name", it.name); put("icon", it.icon)
                put("weight", it.weight); put("active", it.active)
            })
        }
        root.put("areas", areasArray)

        val tasksArray = JSONArray()
        payload.tasks.forEach {
            tasksArray.put(JSONObject().apply {
                put("id", it.id); put("title", it.title); put("cat", it.cat)
                put("date", it.date); put("time", it.time); put("priority", it.priority)
                put("done", it.done); put("notes", it.notes)
                put("createdAt", it.createdAt)
                if (it.hashtags.isNotEmpty()) {
                    val hArr = JSONArray()
                    it.hashtags.forEach { tag -> hArr.put(tag) }
                    put("hashtags", hArr)
                }
            })
        }
        root.put("tasks", tasksArray)

        val habitsArray = JSONArray()
        payload.habits.forEach {
            habitsArray.put(JSONObject().apply {
                put("id", it.id); put("name", it.name); put("cat", it.cat)
                put("target", it.target); put("unit", it.unit); put("active", it.active)
                put("createdAt", it.createdAt)
                if (it.hashtags.isNotEmpty()) {
                    val hArr = JSONArray()
                    it.hashtags.forEach { tag -> hArr.put(tag) }
                    put("hashtags", hArr)
                }
            })
        }
        root.put("habits", habitsArray)

        val logsArray = JSONArray()
        payload.habitLogs.forEach {
            logsArray.put(JSONObject().apply {
                put("id", it.id); put("habitId", it.habitId); put("date", it.date)
            })
        }
        root.put("habitLogs", logsArray)

        val goalsArray = JSONArray()
        payload.goals.forEach {
            goalsArray.put(JSONObject().apply {
                put("id", it.id); put("title", it.title); put("cat", it.cat)
                put("progress", it.progress); put("importance", it.importance)
                put("weeklyHours", it.weeklyHours); put("deadline", it.deadline)
                put("status", it.status); put("notes", it.notes)
                put("createdAt", it.createdAt)
                if (it.hashtags.isNotEmpty()) {
                    val hArr = JSONArray()
                    it.hashtags.forEach { tag -> hArr.put(tag) }
                    put("hashtags", hArr)
                }
            })
        }
        root.put("goals", goalsArray)

        val eventsArray = JSONArray()
        payload.events.forEach {
            eventsArray.put(JSONObject().apply {
                put("id", it.id); put("title", it.title); put("cat", it.cat)
                put("date", it.date); put("start", it.start); put("end", it.end)
                put("notes", it.notes)
                put("createdAt", it.createdAt)
                if (it.hashtags.isNotEmpty()) {
                    val hArr = JSONArray()
                    it.hashtags.forEach { tag -> hArr.put(tag) }
                    put("hashtags", hArr)
                }
            })
        }
        root.put("events", eventsArray)

        val remindersArray = JSONArray()
        payload.reminders.forEach {
            remindersArray.put(JSONObject().apply {
                put("id", it.id)
                put("title", it.title)
                put("time", it.time)
                put("date", it.date)
                put("repeat", it.repeat)
                put("customDaysOfWeek", it.customDaysOfWeek)
                put("enabled", it.enabled)
                put("soundUri", it.soundUri)
                put("soundName", it.soundName)
                put("notes", it.notes)
                put("taskId", it.taskId)
                put("goalId", it.goalId)
                put("cat", it.cat)
                put("priority", it.priority)
                put("status", it.status)
                put("source", it.source)
                put("createdAt", it.createdAt)
                put("completedAt", it.completedAt)
                put("missedAt", it.missedAt)
                put("snoozedUntil", it.snoozedUntil)
                put("rescheduledAt", it.rescheduledAt)
                put("historyJson", it.historyJson)
                put("commentsJson", it.commentsJson)
                put("occurrencesJson", it.occurrencesJson)
                put("projectId", it.projectId)
                put("alertLevel", it.alertLevel)
                put("soundEnabled", it.soundEnabled)
                put("vibrationEnabled", it.vibrationEnabled)
                put("snoozeEnabled", it.snoozeEnabled)
                put("vibrationPattern", it.vibrationPattern)
                put("snoozeDurationMinutes", it.snoozeDurationMinutes)
                if (it.hashtags.isNotEmpty()) {
                    val hArr = JSONArray()
                    it.hashtags.forEach { tag -> hArr.put(tag) }
                    put("hashtags", hArr)
                }
            })
        }
        root.put("reminders", remindersArray)

        val journalArray = JSONArray()
        payload.journal.forEach {
            journalArray.put(JSONObject().apply {
                put("id", it.id); put("date", it.date); put("title", it.title); put("text", it.text)
                put("createdAt", it.createdAt); put("updatedAt", it.updatedAt)
                if (it.hashtags.isNotEmpty()) {
                    val hArr = JSONArray()
                    it.hashtags.forEach { tag -> hArr.put(tag) }
                    put("hashtags", hArr)
                }
            })
        }
        root.put("journal", journalArray)

        return root.toString(2)
    }

    fun exportCsvBundle(payload: DemoPayload): String {
        val sb = StringBuilder()
        fun escapeCsv(v: Any?): String {
            val value = (v ?: "").toString()
            val safeValue = when {
                value.length > 1 && value[0] == '\'' && value[1] in "=+-@" -> "'$value"
                value.firstOrNull()?.let { it in "=+-@" } == true -> "'$value"
                else -> value
            }
            return "\"${safeValue.replace("\"", "\"\"")}\""
        }

        sb.append("AREAS\r\n")
        sb.append("id,name,icon,weight,active\r\n")
        payload.areas.forEach {
            sb.append("${escapeCsv(it.id)},${escapeCsv(it.name)},${escapeCsv(it.icon)},${it.weight},${it.active}\r\n")
        }
        sb.append("\r\n")

        sb.append("TASKS\r\n")
        sb.append("id,title,cat,date,time,priority,done,notes,createdAt,hashtags\r\n")
        payload.tasks.forEach {
            sb.append("${escapeCsv(it.id)},${escapeCsv(it.title)},${escapeCsv(it.cat)},${escapeCsv(it.date)},${escapeCsv(it.time)},${escapeCsv(it.priority)},${it.done},${escapeCsv(it.notes)},${it.createdAt},${escapeCsv(it.hashtags.joinToString(","))}\r\n")
        }
        sb.append("\r\n")

        sb.append("HABITS\r\n")
        sb.append("id,name,cat,target,unit,active,createdAt,hashtags\r\n")
        payload.habits.forEach {
            sb.append("${escapeCsv(it.id)},${escapeCsv(it.name)},${escapeCsv(it.cat)},${it.target},${escapeCsv(it.unit)},${it.active},${it.createdAt},${escapeCsv(it.hashtags.joinToString(","))}\r\n")
        }
        sb.append("\r\n")

        sb.append("HABIT_LOGS\r\n")
        sb.append("id,habitId,date\r\n")
        payload.habitLogs.forEach {
            sb.append("${escapeCsv(it.id)},${escapeCsv(it.habitId)},${escapeCsv(it.date)}\r\n")
        }
        sb.append("\r\n")

        sb.append("GOALS\r\n")
        sb.append("id,title,cat,progress,importance,weeklyHours,deadline,status,notes,createdAt,hashtags\r\n")
        payload.goals.forEach {
            sb.append("${escapeCsv(it.id)},${escapeCsv(it.title)},${escapeCsv(it.cat)},${it.progress},${it.importance},${it.weeklyHours},${escapeCsv(it.deadline)},${escapeCsv(it.status)},${escapeCsv(it.notes)},${it.createdAt},${escapeCsv(it.hashtags.joinToString(","))}\r\n")
        }
        sb.append("\r\n")

        sb.append("SCHEDULE\r\n")
        sb.append("id,title,cat,date,start,end,notes,createdAt,hashtags\r\n")
        payload.events.forEach {
            sb.append("${escapeCsv(it.id)},${escapeCsv(it.title)},${escapeCsv(it.cat)},${escapeCsv(it.date)},${escapeCsv(it.start)},${escapeCsv(it.end)},${escapeCsv(it.notes)},${it.createdAt},${escapeCsv(it.hashtags.joinToString(","))}\r\n")
        }
        sb.append("\r\n")

        sb.append("REMINDERS\r\n")
        sb.append("id,title,time,date,repeat,customDaysOfWeek,enabled,soundUri,soundName,notes,taskId,goalId,projectId,cat,priority,status,source,createdAt,completedAt,missedAt,snoozedUntil,rescheduledAt,historyJson,commentsJson,occurrencesJson,alertLevel,soundEnabled,vibrationEnabled,snoozeEnabled,vibrationPattern,snoozeDurationMinutes,hashtags\r\n")
        payload.reminders.forEach {
            sb.append("${escapeCsv(it.id)},${escapeCsv(it.title)},${escapeCsv(it.time)},${escapeCsv(it.date)},${escapeCsv(it.repeat)},${escapeCsv(it.customDaysOfWeek)},${it.enabled},${escapeCsv(it.soundUri)},${escapeCsv(it.soundName)},${escapeCsv(it.notes)},${escapeCsv(it.taskId)},${escapeCsv(it.goalId)},${escapeCsv(it.projectId)},${escapeCsv(it.cat)},${escapeCsv(it.priority)},${escapeCsv(it.status)},${escapeCsv(it.source)},${it.createdAt},${it.completedAt},${it.missedAt},${it.snoozedUntil},${it.rescheduledAt},${escapeCsv(it.historyJson)},${escapeCsv(it.commentsJson)},${escapeCsv(it.occurrencesJson)},${escapeCsv(it.alertLevel)},${it.soundEnabled},${it.vibrationEnabled},${it.snoozeEnabled},${escapeCsv(it.vibrationPattern)},${it.snoozeDurationMinutes},${escapeCsv(it.hashtags.joinToString(","))}\r\n")
        }
        sb.append("\r\n")

        sb.append("JOURNAL\r\n")
        sb.append("id,date,title,text,createdAt,updatedAt,hashtags\r\n")
        payload.journal.forEach {
            sb.append("${escapeCsv(it.id)},${escapeCsv(it.date)},${escapeCsv(it.title)},${escapeCsv(it.text)},${it.createdAt},${it.updatedAt},${escapeCsv(it.hashtags.joinToString(","))}\r\n")
        }

        return sb.toString()
    }

    fun exportExecutiveMarkdownSummary(payload: DemoPayload, balanceScore: Int): String {
        val sb = StringBuilder()
        sb.append("# LifeMaxxing OS — Executive Life Balance Report\r\n")
        sb.append("Generated on: ${DateUtils.today()} | Overall Balance Score: **$balanceScore%**\r\n\r\n")

        sb.append("## Core Life Areas\r\n")
        payload.areas.forEach { area ->
            val areaGoals = payload.goals.filter { it.cat == area.id }
            val areaTasks = payload.tasks.filter { it.cat == area.id }
            sb.append("- **${area.name}** (Priority Weight: ${area.weight}/5): ${areaGoals.size} active goals, ${areaTasks.count { it.done }}/${areaTasks.size} tasks completed\r\n")
        }
        sb.append("\r\n")

        sb.append("## Strategic Goals\r\n")
        payload.goals.forEach { g ->
            sb.append("- **${g.title}** [${g.cat}] — Importance: ${g.importance}/5 | Progress: ${g.progress}% | Target: ${g.weeklyHours} hrs/wk | Deadline: ${g.deadline}\r\n")
            if (g.notes.isNotBlank()) sb.append("  *Strategy: ${g.notes}*\r\n")
        }
        sb.append("\r\n")

        sb.append("## Keystone Habits\r\n")
        payload.habits.forEach { h ->
            sb.append("- **${h.name}** [${h.cat}]: Target ${h.target} ${h.unit}\r\n")
        }
        sb.append("\r\n")

        sb.append("## Active Reminders & Protected Focus Blocks\r\n")
        payload.reminders.forEach { r ->
            sb.append("- **${r.title}** at ${r.time} (${r.repeat}) — Status: ${if (r.enabled) "Active" else "Paused"}\r\n")
        }

        return sb.toString()
    }

    fun getMasterPromptForAI(): String {
        return """
You are LifeMaxxing OS Master AI Planner.
Generate a high-performance, realistic, and complete life operating system dataset in valid JSON format matching LifeMaxxing OS v5.2 Canonical Schema.

INSTRUCTIONS:
1. Output ONLY a single valid JSON object containing your life plan.
2. The dataset must cover primary life domains (e.g. Health, Music, AI Engineering, Career, Mental Recovery).
3. Do NOT wrap in markdown code blocks or add explanatory text outside the JSON.
4. Keep all dates in ISO "YYYY-MM-DD" format and times in "HH:mm" (24h) or "12-hour AM/PM" format.
5. Reference Area IDs correctly in `cat` fields.
6. Reference Habit IDs correctly in `habitLogs` array.
7. An explicitly empty array (e.g., "journal": []) is valid and will remain empty without default data injection.

JSON SCHEMA STRUCTURE:
{
  "version": 1,
  "areas": [
    {"id": "music", "name": "Music Composition", "icon": "spark", "weight": 5, "active": true},
    {"id": "ai", "name": "AI Engineering", "icon": "data", "weight": 4, "active": true},
    {"id": "body", "name": "Health & Physique", "icon": "habit", "weight": 3, "active": true},
    {"id": "mindset", "name": "Mental Recovery", "icon": "calendar", "weight": 2, "active": true}
  ],
  "goals": [
    {"id": "g1", "title": "Compose 4-track cinematic EP", "cat": "music", "progress": 30, "importance": 5, "weeklyHours": 8.0, "deadline": "2026-11-30", "status": "active", "notes": "Protect evening studio blocks"}
  ],
  "habits": [
    {"id": "h1", "name": "Daily composition session", "cat": "music", "target": 5, "unit": "sessions/week", "active": true}
  ],
  "habitLogs": [
    {"id": "hl1", "habitId": "h1", "date": "2026-09-18"}
  ],
  "tasks": [
    {"id": "t1", "title": "Harmonize chorus melody", "cat": "music", "date": "2026-09-19", "time": "19:30", "priority": "Critical", "done": false, "notes": "Minor 9th chord voicings"}
  ],
  "events": [
    {"id": "e1", "title": "Music Studio Focus Sprint", "cat": "music", "date": "2026-09-19", "start": "19:30", "end": "21:30", "notes": "No screens or social media"}
  ],
  "reminders": [
    {"id": "r1", "title": "Evening Music Focus Session", "time": "19:30", "repeat": "daily", "enabled": true, "notes": "Protect your creative identity", "taskId": "t1", "goalId": "g1", "priority": "Critical", "status": "scheduled", "alertLevel": "normal", "soundEnabled": true, "vibrationEnabled": true, "snoozeEnabled": true, "vibrationPattern": "Short", "snoozeDurationMinutes": 5}
  ],
  "journal": [
    {"id": "j1", "date": "2026-09-18", "text": "Solid flow state achieved during studio time."}
  ]
}
""".trimIndent()
    }

    fun getSampleJsonTemplate(): String {
        return """
{
  "areas": [
    {"id": "music", "name": "Music Composition", "weight": 5, "active": true},
    {"id": "ai", "name": "AI Engineering", "weight": 4, "active": true},
    {"id": "body", "name": "Health & Physique", "weight": 3, "active": true}
  ],
  "goals": [
    {"id": "g1", "title": "Master Cinematic Orchestration", "cat": "music", "progress": 40, "importance": 5, "weeklyHours": 8.0, "deadline": "2026-12-01", "status": "active", "notes": "High priority"}
  ],
  "habits": [
    {"id": "h1", "name": "Daily Composition Sprint", "cat": "music", "target": 5, "unit": "sessions/week", "active": true}
  ],
  "tasks": [
    {"id": "t1", "title": "Record acoustic guitar stems", "cat": "music", "date": "2026-09-10", "time": "19:30", "priority": "Critical", "done": false}
  ],
  "reminders": [
    {"id": "r1", "title": "Music Focus Block", "time": "19:30", "repeat": "daily", "enabled": true}
  ]
}
""".trimIndent()
    }

    fun getSampleCsvTemplate(): String {
        return """
AREAS
id,name,icon,weight,active
music,"Music Composition",spark,5,true
ai,"AI Engineering",spark,4,true
body,"Health & Physique",habit,3,true

TASKS
id,title,cat,date,time,priority,done,notes
t1,"Record guitar rhythm",music,2026-09-10,19:30,Critical,false,"Track 2 intro"
t2,"Train embedding model",ai,2026-09-10,08:30,High,true,"Batch size 64"

GOALS
id,title,cat,progress,importance,weeklyHours,deadline,status,notes
g1,"Release 4-track EP",music,45,5,8.0,2026-11-30,active,"Cinematic strings"

HABITS
id,name,cat,target,unit,active
h1,"Music composition",music,5,"sessions/week",true
""".trimIndent()
    }

    fun exportRemindersJson(reminders: List<Reminder>): String {
        val root = JSONObject()
        root.put("type", "reminders_dataset")
        root.put("version", 1)
        root.put("exportDate", DateUtils.today())
        val remArray = JSONArray()
        reminders.forEach { r ->
            remArray.put(JSONObject().apply {
                put("id", r.id)
                put("title", r.title)
                put("time", r.time)
                put("date", r.date)
                put("repeat", r.repeat)
                put("customDaysOfWeek", r.customDaysOfWeek)
                put("enabled", r.enabled)
                put("soundUri", r.soundUri)
                put("soundName", r.soundName)
                put("notes", r.notes)
                put("status", r.status)
                put("priority", r.priority)
                put("cat", r.cat)
                put("taskId", r.taskId)
                put("goalId", r.goalId)
                put("projectId", r.projectId)
                put("source", r.source)
                put("createdAt", r.createdAt)
                put("completedAt", r.completedAt)
                put("missedAt", r.missedAt)
                put("snoozedUntil", r.snoozedUntil)
                put("rescheduledAt", r.rescheduledAt)
                put("commentsJson", r.commentsJson)
                put("historyJson", r.historyJson)
                put("occurrencesJson", r.occurrencesJson)
                put("alertLevel", r.alertLevel)
                put("soundEnabled", r.soundEnabled)
                put("vibrationEnabled", r.vibrationEnabled)
                put("snoozeEnabled", r.snoozeEnabled)
                put("vibrationPattern", r.vibrationPattern)
                put("snoozeDurationMinutes", r.snoozeDurationMinutes)
                put("hashtags", JSONArray(r.hashtags))
            })
        }
        root.put("reminders", remArray)
        return root.toString(2)
    }

    fun exportRemindersCsv(reminders: List<Reminder>): String {
        val sb = StringBuilder()
        fun escapeCsv(v: Any?): String {
            val value = (v ?: "").toString()
            val safeValue = when {
                value.length > 1 && value[0] == '\'' && value[1] in "=+-@" -> "'$value"
                value.firstOrNull()?.let { it in "=+-@" } == true -> "'$value"
                else -> value
            }
            return "\"${safeValue.replace("\"", "\"\"")}\""
        }
        sb.append("id,title,time,date,repeat,customDaysOfWeek,enabled,soundUri,soundName,notes,taskId,goalId,projectId,cat,priority,status,source,createdAt,completedAt,missedAt,snoozedUntil,rescheduledAt,historyJson,commentsJson,occurrencesJson,alertLevel,soundEnabled,vibrationEnabled,snoozeEnabled,vibrationPattern,snoozeDurationMinutes,hashtags\r\n")
        reminders.forEach { r ->
            sb.append("${escapeCsv(r.id)},${escapeCsv(r.title)},${escapeCsv(r.time)},${escapeCsv(r.date)},${escapeCsv(r.repeat)},${escapeCsv(r.customDaysOfWeek)},${r.enabled},${escapeCsv(r.soundUri)},${escapeCsv(r.soundName)},${escapeCsv(r.notes)},${escapeCsv(r.taskId)},${escapeCsv(r.goalId)},${escapeCsv(r.projectId)},${escapeCsv(r.cat)},${escapeCsv(r.priority)},${escapeCsv(r.status)},${escapeCsv(r.source)},${r.createdAt},${r.completedAt},${r.missedAt},${r.snoozedUntil},${r.rescheduledAt},${escapeCsv(r.historyJson)},${escapeCsv(r.commentsJson)},${escapeCsv(r.occurrencesJson)},${escapeCsv(r.alertLevel)},${r.soundEnabled},${r.vibrationEnabled},${r.snoozeEnabled},${escapeCsv(r.vibrationPattern)},${r.snoozeDurationMinutes},${escapeCsv(r.hashtags.joinToString(","))}\r\n")
        }
        return sb.toString()
    }

    fun getSampleRemindersJsonTemplate(): String {
        return """
{
  "type": "reminders_dataset",
  "name": "Daily Rhythm & Focus Alarms",
  "reminders": [
    {
      "title": "Morning Sunlight & Hydration",
      "time": "07:00",
      "repeat": "daily",
      "enabled": true,
      "notes": "Drink 500ml water and view natural light"
    },
    {
      "title": "Morning Deep Work Sprint",
      "time": "09:00",
      "repeat": "daily",
      "enabled": true,
      "notes": "Single-task focus without interruption"
    },
    {
      "title": "Evening Creative Practice",
      "time": "19:30",
      "repeat": "daily",
      "enabled": true,
      "notes": "Music composition or skill development"
    },
    {
      "title": "Digital Sunset & Wind-down",
      "time": "22:30",
      "repeat": "daily",
      "enabled": true,
      "notes": "Dim lights and disconnect from screens"
    }
  ]
}
""".trimIndent()
    }

    fun getMasterPromptForRemindersAI(): String {
        return """
You are a LifeMaxxing OS scheduling & notification assistant.
Generate a high-performance daily reminder and focus block schedule in valid JSON format for LifeMaxxing OS.

REQUIREMENTS:
1. Include keystone daily reminders (morning routine, focused deep work blocks, hydration/sunlight, physical movement, evening shutdown, creative session).
2. Use precise 24-hour time format ("HH:mm") or 12-hour AM/PM format.
3. Output ONLY valid JSON matching this schema:

{
  "type": "reminders_dataset",
  "name": "High Performance Daily Rhythm",
  "reminders": [
    {
      "title": "Morning Sunlight & Hydration",
      "time": "07:00",
      "repeat": "daily",
      "enabled": true,
      "alertLevel": "normal",
      "soundEnabled": true,
      "vibrationEnabled": true,
      "snoozeEnabled": true,
      "vibrationPattern": "Short",
      "snoozeDurationMinutes": 5,
      "notes": "Drink 500ml water and view direct sunlight"
    },
    {
      "title": "Morning Deep Work Sprint 1",
      "time": "08:30",
      "repeat": "daily",
      "enabled": true,
      "notes": "Single-task focus, phone in airplane mode"
    },
    {
      "title": "Midday Re-fuel & Walk",
      "time": "12:30",
      "repeat": "daily",
      "enabled": true,
      "notes": "Nutrient dense meal and 20 min sunlight walk"
    },
    {
      "title": "Evening Creative Studio Block",
      "time": "19:30",
      "repeat": "daily",
      "enabled": true,
      "notes": "Music composition or synthesis exploration"
    },
    {
      "title": "Digital Sunset & Wind-down",
      "time": "22:00",
      "repeat": "daily",
      "enabled": true,
      "notes": "Dim screens, magnesium, prepare tomorrow's top 3 tasks"
    }
  ]
}
""".trimIndent()
    }

    fun getCompleteSchemaDocumentation(): String {
        return """
# LifeMaxxing OS v5.2 — Canonical Data Schema & External AI Contract

LifeMaxxing OS enforces a strict 5-Layer Synchronized Contract:
Internal Data Model ↔ Canonical Schema ↔ Export Format ↔ Import Validation ↔ External AI Generation Prompt

---

### 1. Dataset Isolation & Ownership
- Every imported dataset is assigned a unique internal `datasetId` upon creation.
- Entities belong exclusively to their active dataset.
- Cross-dataset entity references or data leakage are strictly impossible.
- Exporting a dataset outputs only records belonging to that dataset.

---

### 2. Authoritative Empty Collections Contract
- An explicitly empty collection (e.g., "areas": []) is valid user data and MUST remain empty (0 records) after import.
- Missing collections in an import file default to empty lists ([]) and NEVER trigger sample/default data injection.
- First-time app initialization is the ONLY context where default demo data is created.
- External AI data is imported authoritatively as-is without default-seeding or fallback modifications.

---

### 3. Entity Specification (8 Core Entities)

#### 1. Area (`areas`)
- `id` (String, Required): Unique category key (e.g. "music", "health")
- `name` (String, Required): Display name
- `icon` (String, Optional): Icon identifier ("spark", "habit", "data", "goal", "calendar")
- `weight` (Int, Optional): Priority weighting (1 to 5, default 3)
- `active` (Boolean, Optional): Active status (default true)

#### 2. Goal (`goals`)
- `id` (String, Required): Unique identifier
- `title` (String, Required): Goal statement
- `cat` / `area` (String, Optional): References Area `id`
- `progress` (Int, Optional): Completion percentage (0 to 100, default 0)
- `importance` (Int, Optional): Importance rating (1 to 5, default 3)
- `weeklyHours` (Double, Optional): Target hours per week (default 3.0)
- `deadline` (String, Optional): ISO date "YYYY-MM-DD"
- `status` (String, Optional): Enum: "active", "completed", "paused" (default "active")
- `notes` (String, Optional): Strategy notes

#### 3. Task (`tasks`)
- `id` (String, Required): Unique identifier
- `title` (String, Required): Action title
- `cat` / `area` (String, Optional): References Area `id`
- `date` (String, Optional): ISO date "YYYY-MM-DD" (default today)
- `time` (String, Optional): "HH:mm" (24h or 12h AM/PM like "7:30 PM")
- `priority` (String, Optional): Enum: "Critical", "High", "Medium", "Low" (default "Medium")
- `done` (Boolean, Optional): Completion state (default false)
- `notes` (String, Optional): Detail notes

#### 4. Habit (`habits`)
- `id` (String, Required): Unique identifier
- `name` (String, Required): Habit name
- `cat` / `area` (String, Optional): References Area `id`
- `target` (Int, Optional): Weekly target count (1 to 7, default 5)
- `unit` (String, Optional): Display unit (default "sessions/week")
- `active` (Boolean, Optional): Active status (default true)

#### 5. HabitLog (`habitLogs`)
- `id` (String, Required): Unique log entry ID
- `habitId` (String, Required): References Habit `id`
- `date` (String, Optional): ISO date "YYYY-MM-DD" (default today)

#### 6. ScheduleEvent (`events`)
- `id` (String, Required): Unique event ID
- `title` (String, Required): Event title
- `cat` / `area` (String, Optional): References Area `id`
- `date` (String, Optional): ISO date "YYYY-MM-DD" (default today)
- `start` (String, Optional): Start time "HH:mm" (default "09:00")
- `end` (String, Optional): End time "HH:mm" (default "10:00")
- `notes` (String, Optional): Location or description

#### 7. Reminder (`reminders`)
- `id` (String, Required): Unique reminder ID
- `title` (String, Required): Alarm notification title
- `time` (String, Optional): Time "HH:mm" or "12h AM/PM" (default "12:00")
- `date` (String, Optional): ISO date "YYYY-MM-DD" (empty for recurring)
- `repeat` (String, Optional): Enum: "once", "daily", "weekdays", "weekends", "weekly", "monthly", "yearly", "custom" (default "daily")
- `customDaysOfWeek` (String, Optional): e.g. "1,3,5" or "Mon,Wed,Fri"
- `enabled` (Boolean, Optional): Alarm enabled state (default true)
- `soundUri` (String, Optional): Custom or built-in tone URI/identifier
- `soundName` (String, Optional): Display name of selected alarm tone
- `alertLevel` (String, Optional): Enum: "normal" (Heads-Up Notification), "high_alert" (Full-Screen Alarm) (default "normal")
- `soundEnabled` (Boolean, Optional): Per-reminder alarm audio toggle (default true)
- `vibrationEnabled` (Boolean, Optional): Per-reminder haptic vibration toggle (default true)
- `snoozeEnabled` (Boolean, Optional): Per-reminder snooze button toggle (default true)
- `vibrationPattern` (String, Optional): Enum: "Short", "Medium", "Long", "Heartbeat", "Pulse", "Rapid", "Double Beat", "SOS", "Escalating" (default "Short")
- `snoozeDurationMinutes` (Int, Optional): Enum: 5, 10, 15, 20, 25, 30 (default 5)
- `taskId` (String, Optional): Linked Task `id`
- `goalId` (String, Optional): Linked Goal `id`
- `cat` / `area` (String, Optional): References Area `id`
- `priority` (String, Optional): Enum: "Urgent", "Critical", "High", "Medium", "Low"
- `status` (String, Optional): Enum: "scheduled", "completed", "paused", "rescheduled", "cancelled"
- `notes` (String, Optional): Context or instructions

#### 8. JournalEntry (`journal`)
- `id` (String, Required): Unique journal entry ID
- `date` (String, Optional): ISO date "YYYY-MM-DD" (default today)
- `text` (String, Required): Journal entry or reflection content

---

### 4. Full Pre-Commit Validation & Referential Integrity
- Import parser validates entire payload before performing database writes.
- Malformed time and date fields are normalized automatically when safe.
- Unresolved references (`cat`, `habitId`, `taskId`, `goalId`) generate validation warnings without crashing or corrupting data.
- Duplicate IDs within the same payload are safely resolved.
""".trimIndent()
    }

    fun verifySchemaContractSynchronization(): Pair<Boolean, List<String>> {
        val report = mutableListOf<String>()
        var allSynced = true

        // 1. Verify Master AI Prompt JSON extraction & parsing
        try {
            val masterPrompt = getMasterPromptForAI()
            val startIdx = masterPrompt.indexOf("{")
            val endIdx = masterPrompt.lastIndexOf("}")
            if (startIdx != -1 && endIdx != -1 && endIdx > startIdx) {
                val jsonSnippet = masterPrompt.substring(startIdx, endIdx + 1)
                val (res, payload) = validateAndParseJson(jsonSnippet)
                if (res.isValid && payload != null) {
                    report.add("✓ Master AI Prompt JSON is valid (${payload.areas.size} areas, ${payload.goals.size} goals, ${payload.tasks.size} tasks, ${payload.habits.size} habits)")
                } else {
                    allSynced = false
                    report.add("❌ Master AI Prompt JSON failed validation: ${res.summary}")
                }
            } else {
                allSynced = false
                report.add("❌ Master AI Prompt does not contain a valid JSON block")
            }
        } catch (e: Exception) {
            allSynced = false
            report.add("❌ Master AI Prompt validation error: ${e.message}")
        }

        // 2. Verify Reminders AI Prompt JSON extraction & parsing
        try {
            val remPrompt = getMasterPromptForRemindersAI()
            val startIdx = remPrompt.indexOf("{")
            val endIdx = remPrompt.lastIndexOf("}")
            if (startIdx != -1 && endIdx != -1 && endIdx > startIdx) {
                val jsonSnippet = remPrompt.substring(startIdx, endIdx + 1)
                val (res, payload) = validateAndParseJson(jsonSnippet)
                if (res.isValid && payload != null) {
                    report.add("✓ Reminders AI Prompt JSON is valid (${payload.reminders.size} alarms)")
                } else {
                    allSynced = false
                    report.add("❌ Reminders AI Prompt JSON failed validation: ${res.summary}")
                }
            } else {
                allSynced = false
                report.add("❌ Reminders AI Prompt does not contain a valid JSON block")
            }
        } catch (e: Exception) {
            allSynced = false
            report.add("❌ Reminders AI Prompt validation error: ${e.message}")
        }

        // 3. Verify Empty Collection Isolation Contract
        try {
            val emptyPayload = DemoPayload(
                areas = emptyList(),
                habits = emptyList(),
                habitLogs = emptyList(),
                goals = emptyList(),
                tasks = emptyList(),
                events = emptyList(),
                reminders = emptyList(),
                journal = emptyList()
            )
            val exportedJson = exportJson(emptyPayload)
            val (res, parsedPayload) = validateAndParseJson(exportedJson)
            if (res.isValid && parsedPayload != null && parsedPayload.areas.isEmpty() && parsedPayload.tasks.isEmpty()) {
                report.add("✓ Empty collection contract verified (0 injected defaults on import)")
            } else {
                allSynced = false
                report.add("❌ Empty collection contract failed: default data was injected into empty import")
            }
        } catch (e: Exception) {
            allSynced = false
            report.add("❌ Empty collection contract error: ${e.message}")
        }

        // 4. Verify Canonical Schema Versioning
        val schemaDoc = getCompleteSchemaDocumentation()
        val requiredEntities = listOf("areas", "goals", "tasks", "habits", "habitLogs", "events", "reminders", "journal")
        val missingInDoc = requiredEntities.filter { !schemaDoc.contains("`$it`") }
        if (schemaDoc.contains("v5.2") && missingInDoc.isEmpty()) {
            report.add("✓ Canonical Schema v5.2 covers all 8 domain entity collections")
        } else {
            allSynced = false
            report.add("❌ Canonical Schema v5.2 check failed (missing: $missingInDoc)")
        }

        return Pair(allSynced, report)
    }
}
