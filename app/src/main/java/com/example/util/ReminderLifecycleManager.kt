package com.example.util

import com.example.data.local.DateUtils
import com.example.data.model.OccurrenceRecord
import com.example.data.model.Reminder
import com.example.data.model.ReminderComment
import com.example.data.model.ReminderHistoryEntry
import com.example.data.model.ReminderOccurrence
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

object ReminderLifecycleManager {

    private val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    // ==========================================
    // 1. OCCURRENCE STORAGE & PARSING
    // ==========================================

    fun parseOccurrences(json: String): Map<String, OccurrenceRecord> {
        if (json.isBlank() || json == "[]" || json == "{}") return emptyMap()
        val map = mutableMapOf<String, OccurrenceRecord>()
        try {
            val trimmed = json.trim()
            if (trimmed.startsWith("[")) {
                val array = JSONArray(trimmed)
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val date = obj.optString("date", "")
                    if (date.isNotBlank()) {
                        map[date] = OccurrenceRecord(
                            date = date,
                            status = obj.optString("status", "completed"),
                            completedAt = obj.optLong("completedAt", 0L),
                            snoozedUntil = obj.optLong("snoozedUntil", 0L),
                            rescheduledDate = obj.optString("rescheduledDate", ""),
                            rescheduledTime = obj.optString("rescheduledTime", ""),
                            note = obj.optString("note", ""),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                        )
                    }
                }
            } else if (trimmed.startsWith("{")) {
                val jsonObj = JSONObject(trimmed)
                val keys = jsonObj.keys()
                while (keys.hasNext()) {
                    val date = keys.next()
                    val obj = jsonObj.optJSONObject(date)
                    if (obj != null) {
                        map[date] = OccurrenceRecord(
                            date = date,
                            status = obj.optString("status", "completed"),
                            completedAt = obj.optLong("completedAt", 0L),
                            snoozedUntil = obj.optLong("snoozedUntil", 0L),
                            rescheduledDate = obj.optString("rescheduledDate", ""),
                            rescheduledTime = obj.optString("rescheduledTime", ""),
                            note = obj.optString("note", ""),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                        )
                    }
                }
            }
        } catch (_: Exception) {}
        return map
    }

    fun serializeOccurrences(records: Collection<OccurrenceRecord>): String {
        val array = JSONArray()
        records.forEach { r ->
            array.put(JSONObject().apply {
                put("date", r.date)
                put("status", r.status)
                put("completedAt", r.completedAt)
                put("snoozedUntil", r.snoozedUntil)
                put("rescheduledDate", r.rescheduledDate)
                put("rescheduledTime", r.rescheduledTime)
                put("note", r.note)
                put("updatedAt", r.updatedAt)
            })
        }
        return array.toString()
    }

    // ==========================================
    // 2. RECURRENCE & DATE MATCHING
    // ==========================================

    fun isWeekday(dateStr: String): Boolean {
        val dayOfWeek = getDayOfWeek(dateStr)
        return dayOfWeek in 1..5
    }

    fun getDayOfWeek(dateStr: String): Int {
        val cal = Calendar.getInstance()
        val parts = dateStr.split("-").mapNotNull { it.trim().toIntOrNull() }
        if (parts.size >= 3) {
            cal.set(Calendar.YEAR, parts[0])
            cal.set(Calendar.MONTH, parts[1] - 1)
            cal.set(Calendar.DAY_OF_MONTH, parts[2])
        }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    fun getDayOfMonth(dateStr: String): Int {
        val parts = dateStr.split("-").mapNotNull { it.trim().toIntOrNull() }
        return if (parts.size >= 3) parts[2] else 1
    }

    fun getMonthAndDay(dateStr: String): String {
        val parts = dateStr.split("-")
        return if (parts.size >= 3) "${parts[1]}-${parts[2]}" else ""
    }

    fun isMonthlyMatch(startDate: String, dateStr: String): Boolean {
        val targetDay = getDayOfMonth(startDate)
        val cal = Calendar.getInstance()
        val parts = dateStr.split("-").mapNotNull { it.trim().toIntOrNull() }
        if (parts.size >= 3) {
            cal.set(Calendar.YEAR, parts[0])
            cal.set(Calendar.MONTH, parts[1] - 1)
            cal.set(Calendar.DAY_OF_MONTH, 1)
            val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val currentDay = parts[2]
            return if (targetDay >= maxDay) currentDay == maxDay else currentDay == targetDay
        }
        return getDayOfMonth(dateStr) == targetDay
    }

    /**
     * Checks if a reminder is scheduled or has an occurrence record on a specific date.
     */
    fun isDateMatchingRecurrence(reminder: Reminder, dateStr: String): Boolean {
        if (dateStr.isBlank()) return false

        // Cancelled series stops future occurrences
        if (reminder.status.equals("cancelled", ignoreCase = true)) {
            return false
        }

        val occurrences = parseOccurrences(reminder.occurrencesJson)

        // Check if an occurrence was postponed away from this date to another date
        val recordOnThisDate = occurrences[dateStr]
        if (recordOnThisDate != null && recordOnThisDate.status == "postponed" &&
            recordOnThisDate.rescheduledDate.isNotBlank() && recordOnThisDate.rescheduledDate != dateStr) {
            return false
        }

        // Check if any occurrence was postponed TO this date
        val postponedToThisDate = occurrences.values.any {
            it.status == "postponed" && it.rescheduledDate == dateStr
        }
        if (postponedToThisDate) {
            return true
        }

        // Check if an explicit occurrence record exists for this date
        if (occurrences.containsKey(dateStr)) {
            return true
        }

        val startDate = if (reminder.date.isNotBlank()) reminder.date else DateUtils.today()
        if (dateStr < startDate) {
            return false
        }

        return when (reminder.repeat.lowercase(Locale.US)) {
            "once" -> dateStr == startDate
            "daily" -> true
            "weekdays" -> isWeekday(dateStr)
            "weekends" -> !isWeekday(dateStr)
            "weekly" -> getDayOfWeek(dateStr) == getDayOfWeek(startDate)
            "biweekly", "every_2_weeks" -> DateUtils.daysBetween(startDate, dateStr) % 14 == 0
            "monthly" -> isMonthlyMatch(startDate, dateStr)
            "yearly" -> getMonthAndDay(dateStr) == getMonthAndDay(startDate)
            "custom" -> {
                if (reminder.customDaysOfWeek.isNotBlank()) {
                    val targetDays = parseDaysOfWeek(reminder.customDaysOfWeek)
                    targetDays.contains(getDayOfWeek(dateStr))
                } else {
                    true
                }
            }
            else -> dateStr == startDate
        }
    }

    // ==========================================
    // 3. DATE-SPECIFIC OCCURRENCE EVALUATION
    // ==========================================

    fun getOccurrenceForDate(
        reminder: Reminder,
        dateStr: String,
        nowMillis: Long = System.currentTimeMillis()
    ): ReminderOccurrence? {
        if (!isDateMatchingRecurrence(reminder, dateStr)) return null

        val occurrences = parseOccurrences(reminder.occurrencesJson)
        val isRecurring = !reminder.repeat.equals("once", ignoreCase = true)

        // Check if an occurrence was postponed away from dateStr to another date
        val recordOnThisDate = occurrences[dateStr]
        if (recordOnThisDate != null && recordOnThisDate.status == "postponed" &&
            recordOnThisDate.rescheduledDate.isNotBlank() && recordOnThisDate.rescheduledDate != dateStr) {
            return null
        }

        // Check if an occurrence was postponed TO this date
        val incomingPostponed = occurrences.values.firstOrNull {
            it.status == "postponed" && it.rescheduledDate == dateStr
        }

        val effTime = if (incomingPostponed != null && incomingPostponed.rescheduledTime.isNotBlank()) {
            incomingPostponed.rescheduledTime
        } else if (recordOnThisDate?.rescheduledTime?.isNotBlank() == true) {
            recordOnThisDate.rescheduledTime
        } else {
            reminder.time
        }

        val computedStatus = evaluateStatus(reminder, dateStr, nowMillis)
        val completedAt = if (isRecurring) {
            recordOnThisDate?.completedAt ?: 0L
        } else {
            recordOnThisDate?.completedAt ?: reminder.completedAt
        }
        val snoozedUntil = if (isRecurring) {
            recordOnThisDate?.snoozedUntil ?: 0L
        } else {
            recordOnThisDate?.snoozedUntil ?: reminder.snoozedUntil
        }

        return ReminderOccurrence(
            id = "${reminder.id}_$dateStr",
            reminderId = reminder.id,
            reminder = reminder,
            date = dateStr,
            time = effTime,
            status = computedStatus,
            completedAt = completedAt,
            snoozedUntil = snoozedUntil,
            isRecurring = isRecurring,
            recurrencePattern = reminder.repeat,
            note = recordOnThisDate?.note ?: incomingPostponed?.note ?: ""
        )
    }

    /**
     * Finds the next strictly future occurrence (triggerTime > nowMillis + 1000L).
     */
    fun getNextFutureOccurrence(
        reminder: Reminder,
        fromDate: String = DateUtils.today(),
        nowMillis: Long = System.currentTimeMillis()
    ): ReminderOccurrence? {
        if (!reminder.enabled || reminder.status.equals("cancelled", ignoreCase = true) || reminder.status.equals("paused", ignoreCase = true)) {
            return null
        }

        val occurrences = parseOccurrences(reminder.occurrencesJson)
        val isRecurring = !reminder.repeat.equals("once", ignoreCase = true)

        // Check if there is an incoming postponed occurrence scheduled into the future
        val futurePostponed = occurrences.values
            .filter { it.status == "postponed" && it.rescheduledDate.isNotBlank() }
            .mapNotNull { rec ->
                val effTime = if (rec.rescheduledTime.isNotBlank()) rec.rescheduledTime else reminder.time
                val trig = calculateTriggerTime(effTime, rec.rescheduledDate)
                if (trig > nowMillis + 1000L) {
                    ReminderOccurrence(
                        id = "${reminder.id}_${rec.rescheduledDate}",
                        reminderId = reminder.id,
                        reminder = reminder,
                        date = rec.rescheduledDate,
                        time = effTime,
                        status = "scheduled",
                        completedAt = 0L,
                        snoozedUntil = 0L,
                        isRecurring = isRecurring,
                        recurrencePattern = reminder.repeat,
                        note = "Postponed to ${rec.rescheduledDate} $effTime"
                    ) to trig
                } else null
            }
            .minByOrNull { it.second }

        // If once-off reminder:
        if (!isRecurring) {
            if (reminder.status.equals("completed", ignoreCase = true)) return null
            if (futurePostponed != null) {
                return futurePostponed.first
            }
            val effDate = if (reminder.date.isNotBlank()) reminder.date else fromDate
            val trig = calculateTriggerTime(reminder.time, effDate)
            return if (trig > nowMillis + 1000L) {
                ReminderOccurrence(
                    id = "${reminder.id}_$effDate",
                    reminderId = reminder.id,
                    reminder = reminder,
                    date = effDate,
                    time = reminder.time,
                    status = if (trig - nowMillis < 12 * 3600 * 1000L) "upcoming" else "scheduled",
                    completedAt = 0L,
                    snoozedUntil = 0L,
                    isRecurring = false,
                    recurrencePattern = "once"
                )
            } else null
        }

        // For recurring reminders, scan up to 365 days ahead starting from fromDate (or today)
        val cal = Calendar.getInstance()
        val parts = fromDate.split("-").mapNotNull { it.trim().toIntOrNull() }
        if (parts.size >= 3) {
            cal.set(Calendar.YEAR, parts[0])
            cal.set(Calendar.MONTH, parts[1] - 1)
            cal.set(Calendar.DAY_OF_MONTH, parts[2])
        }

        val today = DateUtils.today()
        for (i in 0..365) {
            val dateStr = sdfDate.format(cal.time)
            if (dateStr >= today) {
                val occ = getOccurrenceForDate(reminder, dateStr, nowMillis)
                if (occ != null && occ.status != "completed" && occ.status != "skipped" && occ.status != "cancelled") {
                    val triggerTime = calculateTriggerTime(occ.time, occ.date)
                    if (triggerTime > nowMillis + 1000L) {
                        if (futurePostponed != null && futurePostponed.second < triggerTime) {
                            return futurePostponed.first
                        }
                        return occ
                    }
                }
            }
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }

        return futurePostponed?.first
    }

    /**
     * Finds the next active / upcoming scheduled occurrence for a reminder.
     */
    fun getNextOccurrence(
        reminder: Reminder,
        fromDate: String = DateUtils.today(),
        nowMillis: Long = System.currentTimeMillis()
    ): ReminderOccurrence? {
        if (!reminder.enabled || reminder.status.equals("cancelled", ignoreCase = true) || reminder.status.equals("paused", ignoreCase = true)) return null
        return getNextFutureOccurrence(reminder, fromDate, nowMillis)
            ?: getOccurrenceForDate(reminder, fromDate, nowMillis)
    }

    /**
     * Expands all reminders into occurrences across a date range [startDate, endDate].
     */
    fun getOccurrencesInRange(
        reminders: List<Reminder>,
        startDate: String,
        endDate: String,
        nowMillis: Long = System.currentTimeMillis()
    ): List<ReminderOccurrence> {
        val list = mutableListOf<ReminderOccurrence>()
        val cal = Calendar.getInstance()
        val startParts = startDate.split("-").mapNotNull { it.trim().toIntOrNull() }
        if (startParts.size >= 3) {
            cal.set(Calendar.YEAR, startParts[0])
            cal.set(Calendar.MONTH, startParts[1] - 1)
            cal.set(Calendar.DAY_OF_MONTH, startParts[2])
        }

        var currentDate = sdfDate.format(cal.time)
        var daysCount = 0
        while (currentDate <= endDate && daysCount < 366) {
            reminders.forEach { r ->
                getOccurrenceForDate(r, currentDate, nowMillis)?.let { occ ->
                    list.add(occ)
                }
            }
            cal.add(Calendar.DAY_OF_YEAR, 1)
            currentDate = sdfDate.format(cal.time)
            daysCount++
        }

        return list.sortedWith(compareBy<ReminderOccurrence> { it.date }.thenBy { it.time })
    }

    /**
     * Retrieves all completed occurrences for a reminder across history.
     */
    fun getCompletedOccurrences(reminder: Reminder): List<ReminderOccurrence> {
        val occurrences = parseOccurrences(reminder.occurrencesJson)
        val list = mutableListOf<ReminderOccurrence>()
        occurrences.values.filter { it.status.equals("completed", ignoreCase = true) }.forEach { rec ->
            list.add(
                ReminderOccurrence(
                    id = "${reminder.id}_${rec.date}",
                    reminderId = reminder.id,
                    reminder = reminder,
                    date = rec.date,
                    time = reminder.time,
                    status = "completed",
                    completedAt = rec.completedAt,
                    snoozedUntil = 0L,
                    isRecurring = !reminder.repeat.equals("once", ignoreCase = true),
                    recurrencePattern = reminder.repeat,
                    note = rec.note
                )
            )
        }
        if (reminder.repeat.equals("once", ignoreCase = true) && reminder.status.equals("completed", ignoreCase = true)) {
            val dateStr = if (reminder.date.isNotBlank()) reminder.date else DateUtils.today()
            if (list.none { it.date == dateStr }) {
                list.add(
                    ReminderOccurrence(
                        id = "${reminder.id}_$dateStr",
                        reminderId = reminder.id,
                        reminder = reminder,
                        date = dateStr,
                        time = reminder.time,
                        status = "completed",
                        completedAt = reminder.completedAt,
                        snoozedUntil = 0L,
                        isRecurring = false,
                        recurrencePattern = "once",
                        note = ""
                    )
                )
            }
        }
        return list.sortedByDescending { it.completedAt }
    }

    fun getOccurrencesForDate(
        reminders: List<Reminder>,
        dateStr: String,
        nowMillis: Long = System.currentTimeMillis()
    ): List<ReminderOccurrence> {
        return reminders.mapNotNull { getOccurrenceForDate(it, dateStr, nowMillis) }
    }

    fun hasMissedOrOverdueOccurrences(
        reminder: Reminder,
        anchorDate: String = DateUtils.today(),
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (!reminder.enabled || reminder.status.equals("paused", ignoreCase = true)) return false
        val occurrences = parseOccurrences(reminder.occurrencesJson)
        if (occurrences.values.any { it.status == "missed" || it.status == "overdue" }) return true
        val todayOcc = getOccurrenceForDate(reminder, anchorDate, nowMillis)
        return todayOcc?.status == "overdue" || todayOcc?.status == "missed"
    }

    fun hasUpcomingOccurrence(
        reminder: Reminder,
        fromDate: String = DateUtils.today(),
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (!reminder.enabled || reminder.status.equals("paused", ignoreCase = true)) return false
        return getNextOccurrence(reminder, fromDate, nowMillis) != null
    }

    // ==========================================
    // 4. OCCURRENCE MUTATION ENGINE
    // ==========================================

    fun recordOccurrenceAction(
        reminder: Reminder,
        dateStr: String,
        action: String,
        source: String = "App",
        details: String = "",
        snoozedUntil: Long = 0L,
        rescheduledDate: String = "",
        rescheduledTime: String = "",
        nowMillis: Long = System.currentTimeMillis()
    ): Reminder {
        val occurrenceMap = parseOccurrences(reminder.occurrencesJson).toMutableMap()
        val isRecurring = !reminder.repeat.equals("once", ignoreCase = true)

        val targetStatus = when (action.lowercase(Locale.US)) {
            "completed", "complete", "done" -> "completed"
            "undo", "reopen", "active" -> "active"
            "snoozed", "snooze" -> "snoozed"
            "skipped", "skip" -> "skipped"
            "postponed", "postpone", "rescheduled", "reschedule" -> "postponed"
            "cancelled", "cancel" -> "cancelled"
            else -> action.lowercase(Locale.US)
        }

        if (targetStatus == "active") {
            // Remove occurrence record override so it reverts to natural state
            occurrenceMap.remove(dateStr)
        } else {
            occurrenceMap[dateStr] = OccurrenceRecord(
                date = dateStr,
                status = targetStatus,
                completedAt = if (targetStatus == "completed") nowMillis else 0L,
                snoozedUntil = snoozedUntil,
                rescheduledDate = rescheduledDate,
                rescheduledTime = rescheduledTime,
                note = details,
                updatedAt = nowMillis
            )
        }

        val updatedOccurrencesJson = serializeOccurrences(occurrenceMap.values)
        val updatedHistoryJson = appendHistory(
            reminder.historyJson,
            action = action,
            source = source,
            details = if (details.isNotBlank()) details else "$action for occurrence on $dateStr"
        )

        return if (!isRecurring) {
            // Update parent reminder fields for single reminders
            when (targetStatus) {
                "completed" -> reminder.copy(
                    status = "completed",
                    completedAt = nowMillis,
                    occurrencesJson = updatedOccurrencesJson,
                    historyJson = updatedHistoryJson
                )
                "active" -> reminder.copy(
                    status = "scheduled",
                    completedAt = 0L,
                    occurrencesJson = updatedOccurrencesJson,
                    historyJson = updatedHistoryJson
                )
                "snoozed" -> reminder.copy(
                    status = "snoozed",
                    snoozedUntil = snoozedUntil,
                    occurrencesJson = updatedOccurrencesJson,
                    historyJson = updatedHistoryJson
                )
                "postponed" -> reminder.copy(
                    status = "rescheduled",
                    date = if (rescheduledDate.isNotBlank()) rescheduledDate else reminder.date,
                    time = if (rescheduledTime.isNotBlank()) rescheduledTime else reminder.time,
                    rescheduledAt = nowMillis,
                    occurrencesJson = updatedOccurrencesJson,
                    historyJson = updatedHistoryJson
                )
                "cancelled" -> reminder.copy(
                    status = "cancelled",
                    enabled = false,
                    occurrencesJson = updatedOccurrencesJson,
                    historyJson = updatedHistoryJson
                )
                "dismissed" -> reminder.copy(
                    status = "dismissed",
                    snoozedUntil = 0L,
                    occurrencesJson = updatedOccurrencesJson,
                    historyJson = updatedHistoryJson
                )
                else -> reminder.copy(
                    occurrencesJson = updatedOccurrencesJson,
                    historyJson = updatedHistoryJson
                )
            }
        } else {
            // For recurring reminders, keep parent status as active/scheduled (never permanently completed as a whole)
            val clearSnooze = if (targetStatus == "dismissed" || targetStatus == "completed") 0L else reminder.snoozedUntil
            val parentStatus = if (reminder.status.equals("paused", ignoreCase = true) || !reminder.enabled) "paused" else "scheduled"
            reminder.copy(
                status = parentStatus,
                snoozedUntil = if (targetStatus == "snoozed") snoozedUntil else clearSnooze,
                occurrencesJson = updatedOccurrencesJson,
                historyJson = updatedHistoryJson
            )
        }
    }

    /**
     * Primary status evaluator for a reminder card/overview on a specific target date.
     */
    fun evaluateStatus(reminder: Reminder, nowMillis: Long): String {
        return evaluateStatus(reminder, DateUtils.today(), nowMillis)
    }

    fun evaluateStatus(
        reminder: Reminder,
        dateStr: String = DateUtils.today(),
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        if (!reminder.enabled || reminder.status.equals("paused", ignoreCase = true)) return "paused"
        if (reminder.status.equals("cancelled", ignoreCase = true)) return "cancelled"

        val targetDate = if (dateStr.isNotBlank()) dateStr else DateUtils.today()
        val isRecurring = !reminder.repeat.equals("once", ignoreCase = true)
        val occurrences = parseOccurrences(reminder.occurrencesJson)

        // For non-recurring reminders:
        if (!isRecurring) {
            if (reminder.status.equals("completed", ignoreCase = true)) return "completed"
            if (reminder.status.equals("dismissed", ignoreCase = true)) return "dismissed"
            if (reminder.status.equals("snoozed", ignoreCase = true)) {
                return if (reminder.snoozedUntil > nowMillis) "snoozed"
                else if (nowMillis - reminder.snoozedUntil > 30 * 60 * 1000L) "overdue"
                else "due"
            }
            val rDate = if (reminder.date.isNotBlank()) reminder.date else targetDate
            val targetTime = calculateTriggerTime(reminder.time, rDate)
            val diff = nowMillis - targetTime
            val today = DateUtils.today()
            return when {
                rDate < today -> "missed"
                rDate > today -> "scheduled"
                diff in -15 * 60 * 1000L..30 * 60 * 1000L -> "due"
                diff > 24 * 3600 * 1000L -> "missed"
                diff > 30 * 60 * 1000L -> "overdue"
                diff in -12 * 3600 * 1000L..0L -> "upcoming"
                else -> "scheduled"
            }
        }

        // For recurring reminders: Evaluate strictly for targetDate!
        // 1. Check if there is an explicit occurrence recorded on targetDate
        val dateOcc = occurrences[targetDate]
        if (dateOcc != null) {
            val occStatus = dateOcc.status.lowercase(Locale.US)
            when (occStatus) {
                "completed" -> return "completed"
                "skipped" -> return "skipped"
                "cancelled" -> return "cancelled"
                "dismissed" -> return "dismissed"
                "snoozed" -> {
                    if (dateOcc.snoozedUntil > nowMillis) return "snoozed"
                    val overdueDiff = nowMillis - dateOcc.snoozedUntil
                    return if (overdueDiff > 30 * 60 * 1000L) "overdue" else "due"
                }
                "postponed", "rescheduled" -> return "postponed"
                // "notified" is NOT a terminal status: fall through to dynamic calculation!
            }
        }

        // 2. Check if an occurrence was postponed TO this targetDate
        val incomingPostponed = occurrences.values.firstOrNull {
            it.status == "postponed" && it.rescheduledDate == targetDate
        }
        val effTime = if (incomingPostponed != null && incomingPostponed.rescheduledTime.isNotBlank()) {
            incomingPostponed.rescheduledTime
        } else {
            reminder.time
        }

        // 3. Dynamic evaluation for targetDate based on current time & date
        val today = DateUtils.today()
        val targetTime = calculateTriggerTime(effTime, targetDate)
        val diff = nowMillis - targetTime

        return when {
            targetDate < today -> "missed"
            targetDate > today -> "scheduled"
            diff in -15 * 60 * 1000L..30 * 60 * 1000L -> "due"
            diff > 24 * 3600 * 1000L -> "missed"
            diff > 30 * 60 * 1000L -> "overdue"
            diff in -12 * 3600 * 1000L..0L -> "upcoming"
            else -> "scheduled"
        }
    }

    fun calculateTriggerTime(timeStr: String, dateStr: String): Long {
        val normalized = DateUtils.normalizeTime(timeStr)
        val parts = normalized.split(":").mapNotNull { it.trim().toIntOrNull() }
        val hour = if (parts.isNotEmpty()) parts[0] else 19
        val minute = if (parts.size > 1) parts[1] else 0

        val calendar = Calendar.getInstance()
        if (dateStr.isNotBlank() && dateStr.contains("-")) {
            val dateParts = dateStr.split("-").mapNotNull { it.trim().toIntOrNull() }
            if (dateParts.size >= 3) {
                calendar.set(Calendar.YEAR, dateParts[0])
                calendar.set(Calendar.MONTH, dateParts[1] - 1)
                calendar.set(Calendar.DAY_OF_MONTH, dateParts[2])
            }
        }

        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun computeNextOccurrence(
        currentDate: String,
        timeStr: String,
        repeat: String,
        customDaysOfWeek: String = ""
    ): Pair<String, String> {
        val normalizedTime = DateUtils.normalizeTime(timeStr)
        val calendar = Calendar.getInstance()

        val baseDateStr = if (currentDate.isNotBlank()) currentDate else DateUtils.today()
        val parts = baseDateStr.split("-").mapNotNull { it.trim().toIntOrNull() }
        if (parts.size >= 3) {
            calendar.set(Calendar.YEAR, parts[0])
            calendar.set(Calendar.MONTH, parts[1] - 1)
            calendar.set(Calendar.DAY_OF_MONTH, parts[2])
        }

        when (repeat.lowercase(Locale.US)) {
            "daily" -> {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            "weekdays" -> {
                do {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                    val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
                } while (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY)
            }
            "weekly" -> {
                calendar.add(Calendar.WEEK_OF_YEAR, 1)
            }
            "monthly" -> {
                calendar.add(Calendar.MONTH, 1)
            }
            "yearly" -> {
                calendar.add(Calendar.YEAR, 1)
            }
            "custom" -> {
                val targetDays = parseDaysOfWeek(customDaysOfWeek)
                if (targetDays.isNotEmpty()) {
                    var count = 0
                    do {
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                        count++
                        val calDay = when (calendar.get(Calendar.DAY_OF_WEEK)) {
                            Calendar.MONDAY -> 1
                            Calendar.TUESDAY -> 2
                            Calendar.WEDNESDAY -> 3
                            Calendar.THURSDAY -> 4
                            Calendar.FRIDAY -> 5
                            Calendar.SATURDAY -> 6
                            Calendar.SUNDAY -> 7
                            else -> 1
                        }
                        if (targetDays.contains(calDay)) break
                    } while (count < 14)
                } else {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            else -> {
                return Pair(baseDateStr, normalizedTime)
            }
        }

        val nextDateStr = sdfDate.format(calendar.time)
        return Pair(nextDateStr, normalizedTime)
    }

    fun parseDaysOfWeek(customDaysStr: String): Set<Int> {
        if (customDaysStr.isBlank()) return emptySet()
        return customDaysStr.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..7 }
            .toSet()
    }

    // ==========================================
    // 5. HISTORY & COMMENTS
    // ==========================================

    fun appendHistory(
        currentJson: String,
        action: String,
        source: String = "App",
        details: String = ""
    ): String {
        val entry = ReminderHistoryEntry(
            id = "rh_" + UUID.randomUUID().toString().take(8),
            action = action,
            timestamp = System.currentTimeMillis(),
            source = source,
            details = details
        )
        val list = parseHistory(currentJson).toMutableList()
        list.add(0, entry) // prepend newest
        val array = JSONArray()
        list.take(50).forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id)
                put("action", item.action)
                put("timestamp", item.timestamp)
                put("source", item.source)
                put("details", item.details)
            })
        }
        return array.toString()
    }

    fun parseHistory(json: String): List<ReminderHistoryEntry> {
        if (json.isBlank() || json == "[]") return emptyList()
        return try {
            val array = JSONArray(json)
            val list = mutableListOf<ReminderHistoryEntry>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                list.add(
                    ReminderHistoryEntry(
                        id = obj.optString("id", ""),
                        action = obj.optString("action", "Updated"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        source = obj.optString("source", "App"),
                        details = obj.optString("details", "")
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun appendComment(
        currentJson: String,
        text: String
    ): String {
        val comment = ReminderComment(
            id = "rc_" + UUID.randomUUID().toString().take(8),
            text = text.trim(),
            timestamp = System.currentTimeMillis()
        )
        val list = parseComments(currentJson).toMutableList()
        list.add(comment)
        val array = JSONArray()
        list.forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id)
                put("text", item.text)
                put("timestamp", item.timestamp)
            })
        }
        return array.toString()
    }

    fun editComment(
        currentJson: String,
        commentId: String,
        newText: String
    ): String {
        val list = parseComments(currentJson).toMutableList()
        val index = list.indexOfFirst { it.id == commentId }
        if (index != -1) {
            list[index] = list[index].copy(text = newText.trim(), timestamp = System.currentTimeMillis())
        }
        val array = JSONArray()
        list.forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id)
                put("text", item.text)
                put("timestamp", item.timestamp)
            })
        }
        return array.toString()
    }

    fun deleteComment(
        currentJson: String,
        commentId: String
    ): String {
        val list = parseComments(currentJson).filterNot { it.id == commentId }
        val array = JSONArray()
        list.forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id)
                put("text", item.text)
                put("timestamp", item.timestamp)
            })
        }
        return array.toString()
    }

    fun parseComments(json: String): List<ReminderComment> {
        if (json.isBlank() || json == "[]") return emptyList()
        return try {
            val array = JSONArray(json)
            val list = mutableListOf<ReminderComment>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                list.add(
                    ReminderComment(
                        id = obj.optString("id", ""),
                        text = obj.optString("text", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun matchesTimeOfDay(timeStr: String, filter: String): Boolean {
        if (filter.equals("all", ignoreCase = true) || filter.isBlank()) return true
        val normalized = DateUtils.normalizeTime(timeStr)
        val hour = normalized.split(":").firstOrNull()?.toIntOrNull() ?: 12
        return when (filter.lowercase(Locale.US)) {
            "morning" -> hour in 5..11
            "afternoon" -> hour in 12..16
            "evening" -> hour in 17..20
            "night" -> hour >= 21 || hour < 5
            else -> true
        }
    }

    fun matchesDatePreset(dateStr: String, preset: String): Boolean {
        if (preset.equals("all", ignoreCase = true) || preset.isBlank()) return true
        val today = DateUtils.today()
        val targetDate = if (dateStr.isNotBlank()) dateStr else today
        val daysDiff = DateUtils.daysBetween(today, targetDate)

        return when (preset.lowercase(Locale.US)) {
            "today" -> daysDiff == 0
            "tomorrow" -> daysDiff == 1
            "this_week" -> daysDiff in 0..6
            "next_week" -> daysDiff in 7..13
            "this_month" -> daysDiff in 0..30
            "past", "previous_period" -> daysDiff < 0
            else -> true
        }
    }
}
