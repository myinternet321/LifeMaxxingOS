package com.example.data.local

import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.JournalEntry
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun today(): String = sdf.format(Date())

    fun offsetDate(days: Int, fromDate: String? = null): String {
        val cal = Calendar.getInstance()
        if (!fromDate.isNullOrBlank()) {
            try {
                val parsed = sdf.parse(fromDate)
                if (parsed != null) cal.time = parsed
            } catch (_: Exception) {}
        }
        cal.add(Calendar.DAY_OF_YEAR, days)
        return sdf.format(cal.time)
    }

    fun formatDate(d: String): String {
        if (d.isBlank()) return "—"
        return try {
            val date = sdf.parse(d) ?: return d
            SimpleDateFormat("dd MMM", Locale.US).format(date)
        } catch (_: Exception) {
            d
        }
    }

    fun formatDateTime(d: String): String {
        if (d.isBlank()) return "—"
        return try {
            val date = sdf.parse(d) ?: return d
            SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).format(date)
        } catch (_: Exception) {
            d
        }
    }

    fun formatLastSaveTimestamp(timestamp: Long, is24Hour: Boolean = false): String {
        if (timestamp <= 0L) return "—"
        return try {
            val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
            val dayStr = SimpleDateFormat("dd MMM", Locale.US).format(cal.time)
            val timePattern = if (is24Hour) "HH:mm" else "h:mm a"
            val timeStr = SimpleDateFormat(timePattern, Locale.US).format(cal.time)
            "$dayStr, $timeStr"
        } catch (_: Exception) {
            "—"
        }
    }

    fun formatFullTimestampWithTime(timestamp: Long, is24Hour: Boolean = false): String {
        if (timestamp <= 0L) return "—"
        return try {
            val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
            val dayStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(cal.time)
            val timePattern = if (is24Hour) "HH:mm" else "h:mm a"
            val timeStr = SimpleDateFormat(timePattern, Locale.US).format(cal.time)
            "$dayStr, $timeStr"
        } catch (_: Exception) {
            "—"
        }
    }

    fun daysBetween(from: String, to: String): Int {
        return try {
            val d1 = sdf.parse(from)?.time ?: return 0
            val d2 = sdf.parse(to)?.time ?: return 0
            ((d2 - d1) / (1000 * 60 * 60 * 24)).toInt()
        } catch (_: Exception) {
            0
        }
    }

    fun formatTime(timeStr: String, is24Hour: Boolean = false): String {
        if (timeStr.isBlank()) return "—"
        return try {
            val clean = timeStr.trim()
            val parts = clean.split(":")
            val hour = parts.getOrNull(0)?.trim()?.toIntOrNull() ?: return timeStr
            val minute = parts.getOrNull(1)?.trim()?.take(2)?.toIntOrNull() ?: 0

            if (is24Hour) {
                String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))
            } else {
                val period = if (hour >= 12) "PM" else "AM"
                val hour12 = when {
                    hour == 0 -> 12
                    hour > 12 -> hour - 12
                    else -> hour
                }
                String.format(Locale.US, "%d:%02d %s", hour12, minute.coerceIn(0, 59), period)
            }
        } catch (_: Exception) {
            timeStr
        }
    }

    fun normalizeTime(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return "12:00"
        val upper = trimmed.uppercase()
        if (upper.contains("AM") || upper.contains("PM")) {
            val isPm = upper.contains("PM")
            val clean = upper.replace("AM", "").replace("PM", "").trim()
            val parts = clean.split(":")
            var hour = parts.getOrNull(0)?.trim()?.toIntOrNull() ?: 12
            val minute = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 0
            if (isPm && hour < 12) hour += 12
            if (!isPm && hour == 12) hour = 0
            return String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        }
        val parts = trimmed.split(":")
        val hour = parts.getOrNull(0)?.trim()?.toIntOrNull() ?: 12
        val minute = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 0
        return String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))
    }

    fun formatTime12Hour(timeStr: String): String = formatTime(timeStr, is24Hour = false)
    fun formatTime24Hour(timeStr: String): String = formatTime(timeStr, is24Hour = true)

    fun nowTime(): String {
        val cal = Calendar.getInstance()
        return String.format(Locale.US, "%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }

    fun currentTime(): String = nowTime()

    fun offsetTime(timeStr: String, minutes: Int): String {
        return try {
            val normalized = normalizeTime(timeStr)
            val parts = normalized.split(":")
            val h = parts.getOrNull(0)?.toIntOrNull() ?: 12
            val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val totalMins = ((h * 60 + m + minutes) % 1440 + 1440) % 1440
            String.format(Locale.US, "%02d:%02d", totalMins / 60, totalMins % 60)
        } catch (_: Exception) {
            timeStr
        }
    }

    fun getDayOfWeek(d: String, short: Boolean = true): String {
        return try {
            val date = sdf.parse(d) ?: return "—"
            val pattern = if (short) "EEE" else "EEEE"
            SimpleDateFormat(pattern, Locale.US).format(date)
        } catch (_: Exception) {
            "—"
        }
    }

    fun getDayOfMonth(d: String): Int {
        return try {
            val date = sdf.parse(d) ?: return 1
            val cal = Calendar.getInstance().apply { time = date }
            cal.get(Calendar.DAY_OF_MONTH)
        } catch (_: Exception) {
            1
        }
    }

    fun getMonth(d: String): Int {
        return try {
            val date = sdf.parse(d) ?: return 1
            val cal = Calendar.getInstance().apply { time = date }
            cal.get(Calendar.MONTH) + 1
        } catch (_: Exception) {
            1
        }
    }

    fun getYear(d: String): Int {
        return try {
            val date = sdf.parse(d) ?: return Calendar.getInstance().get(Calendar.YEAR)
            val cal = Calendar.getInstance().apply { time = date }
            cal.get(Calendar.YEAR)
        } catch (_: Exception) {
            Calendar.getInstance().get(Calendar.YEAR)
        }
    }

    fun getQuarter(d: String): Int {
        val m = getMonth(d)
        return ((m - 1) / 3) + 1
    }

    fun getMonthName(d: String, short: Boolean = false): String {
        return try {
            val date = sdf.parse(d) ?: return "—"
            val pattern = if (short) "MMM" else "MMMM"
            SimpleDateFormat(pattern, Locale.US).format(date)
        } catch (_: Exception) {
            "—"
        }
    }

    fun getMonthYearTitle(d: String): String {
        return try {
            val date = sdf.parse(d) ?: return d
            SimpleDateFormat("MMMM yyyy", Locale.US).format(date)
        } catch (_: Exception) {
            d
        }
    }

    fun formatMonthYear(d: String): String = getMonthYearTitle(d)

    fun formatFullDate(d: String): String = formatDateTime(d)

    fun startOfWeek(d: String): String {
        return try {
            val date = sdf.parse(d) ?: return d
            val cal = Calendar.getInstance(Locale.US).apply {
                firstDayOfWeek = Calendar.MONDAY
                time = date
                set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            }
            sdf.format(cal.time)
        } catch (_: Exception) {
            d
        }
    }

    fun endOfWeek(d: String): String {
        return try {
            val start = startOfWeek(d)
            offsetDays(start, 6)
        } catch (_: Exception) {
            d
        }
    }

    fun startOfMonth(d: String): String {
        return try {
            val date = sdf.parse(d) ?: return d
            val cal = Calendar.getInstance().apply {
                time = date
                set(Calendar.DAY_OF_MONTH, 1)
            }
            sdf.format(cal.time)
        } catch (_: Exception) {
            d
        }
    }

    fun endOfMonth(d: String): String {
        return try {
            val date = sdf.parse(d) ?: return d
            val cal = Calendar.getInstance().apply {
                time = date
                set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            }
            sdf.format(cal.time)
        } catch (_: Exception) {
            d
        }
    }

    fun startOfQuarter(d: String): String {
        val y = getYear(d)
        val q = getQuarter(d)
        val m = ((q - 1) * 3) + 1
        return String.format(Locale.US, "%04d-%02d-01", y, m)
    }

    fun endOfQuarter(d: String): String {
        val y = getYear(d)
        val q = getQuarter(d)
        val m = q * 3
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m - 1)
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
        }
        return sdf.format(cal.time)
    }

    fun setYear(d: String, year: Int): String {
        return try {
            val date = sdf.parse(d) ?: return String.format(Locale.US, "%04d-01-01", year)
            val cal = Calendar.getInstance().apply {
                time = date
                set(Calendar.YEAR, year)
            }
            sdf.format(cal.time)
        } catch (_: Exception) {
            String.format(Locale.US, "%04d-01-01", year)
        }
    }

    fun startOfYear(d: String): String {
        val y = getYear(d)
        return String.format(Locale.US, "%04d-01-01", y)
    }

    fun endOfYear(d: String): String {
        val y = getYear(d)
        return String.format(Locale.US, "%04d-12-31", y)
    }

    fun offsetDays(d: String, days: Int): String {
        return try {
            val date = sdf.parse(d) ?: return d
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.DAY_OF_YEAR, days)
            }
            sdf.format(cal.time)
        } catch (_: Exception) {
            d
        }
    }

    fun offsetMonths(d: String, months: Int): String {
        return try {
            val date = sdf.parse(d) ?: return d
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.MONTH, months)
            }
            sdf.format(cal.time)
        } catch (_: Exception) {
            d
        }
    }

    fun isWeekend(d: String): Boolean {
        return try {
            val date = sdf.parse(d) ?: return false
            val cal = Calendar.getInstance().apply { time = date }
            val day = cal.get(Calendar.DAY_OF_WEEK)
            day == Calendar.SATURDAY || day == Calendar.SUNDAY
        } catch (_: Exception) {
            false
        }
    }

    fun calculateDurationHours(start: String, end: String): Double {
        return try {
            val normStart = normalizeTime(start)
            val normEnd = normalizeTime(end)
            val p1 = normStart.split(":").map { it.toInt() }
            val p2 = normEnd.split(":").map { it.toInt() }
            val m1 = (p1[0] * 60) + p1[1]
            val m2 = (p2[0] * 60) + p2[1]
            val diff = if (m2 >= m1) m2 - m1 else (m2 + 1440) - m1
            diff / 60.0
        } catch (_: Exception) {
            1.0
        }
    }

    fun daysInMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun firstDayOfWeekInMonth(year: Int, month: Int): Int {
        // Returns 0 for Mon, 1 for Tue, ... 6 for Sun
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val day = cal.get(Calendar.DAY_OF_WEEK) // Sunday is 1, Monday is 2 ...
        return (day + 5) % 7
    }
}

object DefaultData {
    val defaultAreas = listOf(
        Area("music", "Music Composition", "spark", 5, true),
        Area("ai", "AI Engineering", "spark", 4, true),
        Area("business", "Business & Studio", "data", 3, true),
        Area("body", "Health & Physique", "habit", 3, true),
        Area("mindset", "Mental Recovery", "calendar", 2, true),
        Area("care", "Grooming & Skin", "goal", 1, true)
    )

    fun getDemoData(): DemoPayload {
        val t = DateUtils.today()
        val past = DateUtils.offsetDate(-1)
        val p2 = DateUtils.offsetDate(-2)
        val p3 = DateUtils.offsetDate(-4)

        val habits = listOf(
            Habit("h1", "Music composition practice", "music", 5, "sessions/week", true),
            Habit("h2", "AI deep work", "ai", 5, "sessions/week", true),
            Habit("h3", "Workout & mobility", "body", 4, "sessions/week", true),
            Habit("h4", "Business client development", "business", 2, "sessions/week", true),
            Habit("h5", "Meditation & wind down", "mindset", 6, "sessions/week", true)
        )

        val logs = listOf(
            HabitLog("l1", "h1", t),
            HabitLog("l2", "h1", past),
            HabitLog("l3", "h2", t),
            HabitLog("l4", "h2", p2),
            HabitLog("l5", "h3", p2),
            HabitLog("l6", "h3", p3),
            HabitLog("l7", "h4", p3),
            HabitLog("l8", "h5", t),
            HabitLog("l9", "h5", past)
        )

        val goals = listOf(
            Goal("g1", "Compose 4-track orchestral EP", "music", 45, 5, 8.0, DateUtils.offsetDate(90), "active", "Core artistic focus; balance with tech work.", hashtags = listOf("music", "creative", "ep")),
            Goal("g2", "Deploy production AI agent systems", "ai", 70, 4, 10.0, DateUtils.offsetDate(120), "active", "High-velocity technical execution.", hashtags = listOf("ai", "architecture", "coding")),
            Goal("g3", "Reach 12% body fat and 100kg deadlift", "body", 60, 3, 4.0, DateUtils.offsetDate(100), "active", "Strength, posture and stamina.", hashtags = listOf("fitness", "health")),
            Goal("g4", "Sign 3 studio retainer clients", "business", 25, 3, 3.5, DateUtils.offsetDate(150), "active", "Customer interviews and pitch decks.", hashtags = listOf("business", "clients"))
        )

        val tasks = listOf(
            Task("t1", "Harmonize chorus for Track 2", "music", t, "19:30", "Critical", false, "Explore minor 9th substitutions", hashtags = listOf("music", "deepwork")),
            Task("t2", "Optimize vector database latency", "ai", t, "08:30", "High", true, "Sub-50ms retrieval benchmark", hashtags = listOf("ai", "performance")),
            Task("t3", "Full body strength training", "body", t, "17:30", "High", false, "Squat 4x6, OHP 3x8", hashtags = listOf("fitness", "workout")),
            Task("t4", "Prepare client proposal slide deck", "business", past, "15:00", "Medium", false, "Outline deliverables and pricing tiers", hashtags = listOf("business", "proposal")),
            Task("t5", "Nightly mental wind-down", "mindset", t, "22:00", "Low", false, "No screens 45 min before sleep", hashtags = listOf("recovery", "sleep"))
        )

        val events = listOf(
            ScheduleEvent("e1", "Music Deep Work Session", "music", t, "19:30", "21:30", "Protected studio time. Phone in other room.", hashtags = listOf("music", "deepwork")),
            ScheduleEvent("e2", "AI Architecture Sprint", "ai", t, "08:30", "11:30", "System pipeline design and testing", hashtags = listOf("ai", "deepwork")),
            ScheduleEvent("e3", "Resistance Training", "body", t, "17:30", "18:45", "Weight training session", hashtags = listOf("fitness", "workout"))
        )

        val reminders = listOf(
            Reminder("r1", "Music Studio Focus Block", "19:30", t, "daily", true, notes = "Protect your primary creative identity", hashtags = listOf("music", "creative")),
            Reminder("r2", "Morning AI Deep Work", "08:30", t, "weekdays", true, notes = "Tackle hardest technical problem first", hashtags = listOf("ai", "deepwork")),
            Reminder("r3", "Weekly LifeMaxxing System Review", "20:00", t, "weekly", true, notes = "Audit balance, time blocks and trade-offs", hashtags = listOf("review", "system"))
        )

        val journal = listOf(
            JournalEntry("j1", past, "Strong session on track arrangement. Need to ensure AI sprints don't eat into the 19:30 music window.", hashtags = listOf("music", "reflection"))
        )

        return DemoPayload(defaultAreas, habits, logs, goals, tasks, events, reminders, journal)
    }

    /**
     * Generates a realistic 6-month (180 days) dataset reflecting authentic human life:
     * - Dedicated goals in creative arts (Music), career/tech (AI), fitness, business, recovery
     * - 180 days of daily habit logs showing realistic trends (e.g. high output in AI pulling time from music)
     * - Realistic completed milestones, current day agenda, and realistic overdue tasks
     * - Meaningful journal entries reflecting on energy management, trade-offs and focus
     */
    fun getSixMonthRealisticData(): DemoPayload {
        val today = DateUtils.today()
        val areas = defaultAreas

        val habits = listOf(
            Habit("h_mus", "Music composition & sound design", "music", 5, "sessions/week", true, hashtags = listOf("music", "creative")),
            Habit("h_ai", "AI deep work & coding", "ai", 5, "sessions/week", true, hashtags = listOf("ai", "deepwork")),
            Habit("h_bod", "Strength training & cardio", "body", 4, "sessions/week", true, hashtags = listOf("fitness", "strength")),
            Habit("h_biz", "Client outreach & market validation", "business", 2, "sessions/week", true, hashtags = listOf("business", "growth")),
            Habit("h_rec", "Meditation & digital detox", "mindset", 6, "sessions/week", true, hashtags = listOf("recovery", "mindfulness")),
            Habit("h_skn", "Skincare & posture routine", "care", 7, "days/week", true, hashtags = listOf("health", "routine"))
        )

        val habitLogs = mutableListOf<HabitLog>()
        var logIdCounter = 1000

        // Simulate 180 days of history
        for (dayOffset in -180..0) {
            val date = DateUtils.offsetDate(dayOffset)
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, dayOffset)
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun, 7=Sat
            val isWeekend = (dayOfWeek == Calendar.SUNDAY || dayOfWeek == Calendar.SATURDAY)

            // Music: In months 1-3 (days -180 to -90), very consistent (~70% of days).
            // In months 4-6 (days -89 to 0), tech work pressured music, dropping to ~40% of days.
            val musicChance = if (dayOffset < -90) 0.72 else 0.42
            if (Math.random() < musicChance) {
                habitLogs.add(HabitLog("log_${logIdCounter++}", "h_mus", date))
            }

            // AI: In months 1-3, standard 5/week (~65%). In months 4-6, high pressure (~85%).
            val aiChance = if (dayOffset < -90) 0.65 else 0.88
            if (!isWeekend || Math.random() < 0.35) {
                if (Math.random() < aiChance) {
                    habitLogs.add(HabitLog("log_${logIdCounter++}", "h_ai", date))
                }
            }

            // Body: Consistent 4 times a week (Mon, Wed, Fri, Sat or Sun)
            if (dayOfWeek in listOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.FRIDAY, Calendar.SATURDAY)) {
                if (Math.random() < 0.82) {
                    habitLogs.add(HabitLog("log_${logIdCounter++}", "h_bod", date))
                }
            }

            // Business: 2 times a week (Tue, Thu)
            if (dayOfWeek in listOf(Calendar.TUESDAY, Calendar.THURSDAY)) {
                if (Math.random() < 0.60) {
                    habitLogs.add(HabitLog("log_${logIdCounter++}", "h_biz", date))
                }
            }

            // Mindset/Recovery: 5-6 times a week early on, dropped to 3-4 recently
            val recChance = if (dayOffset < -90) 0.78 else 0.52
            if (Math.random() < recChance) {
                habitLogs.add(HabitLog("log_${logIdCounter++}", "h_rec", date))
            }

            // Skin & Posture: Daily habit (~85% consistency)
            if (Math.random() < 0.86) {
                habitLogs.add(HabitLog("log_${logIdCounter++}", "h_skn", date))
            }
        }

        val goals = listOf(
            Goal(
                id = "g_ep",
                title = "Compose & produce 4-track cinematic EP",
                cat = "music",
                progress = 48,
                importance = 5,
                weeklyHours = 8.0,
                deadline = DateUtils.offsetDate(65),
                status = "active",
                notes = "Core artistic expression. Must avoid postponing evening composition blocks.",
                hashtags = listOf("music", "creative", "ep")
            ),
            Goal(
                id = "g_ai_lead",
                title = "Master LLM agent architecture & ship production suite",
                cat = "ai",
                progress = 78,
                importance = 4,
                weeklyHours = 10.0,
                deadline = DateUtils.offsetDate(80),
                status = "active",
                notes = "High-leverage engineering mastery. Ensure it doesn't crowd out music.",
                hashtags = listOf("ai", "architecture", "deepwork")
            ),
            Goal(
                id = "g_health",
                title = "Reach 12% body fat & maintain 100kg deadlift",
                cat = "body",
                progress = 68,
                importance = 3,
                weeklyHours = 4.5,
                deadline = DateUtils.offsetDate(110),
                status = "active",
                notes = "Energy foundation. Physical strength preserves cognitive stamina.",
                hashtags = listOf("fitness", "strength", "health")
            ),
            Goal(
                id = "g_studio_biz",
                title = "Acquire 3 recurring commercial audio clients",
                cat = "business",
                progress = 32,
                importance = 3,
                weeklyHours = 3.5,
                deadline = DateUtils.offsetDate(160),
                status = "active",
                notes = "Validating sound design services with independent studios.",
                hashtags = listOf("business", "clients", "growth")
            ),
            Goal(
                id = "g_mindset_sleep",
                title = "Protect 8-hour sleep & daily cognitive recovery",
                cat = "mindset",
                progress = 58,
                importance = 3,
                weeklyHours = 5.0,
                deadline = DateUtils.offsetDate(365),
                status = "active",
                notes = "Non-negotiable recovery. Never sacrifice sleep to catch up on tasks.",
                hashtags = listOf("recovery", "sleep", "mindset")
            )
        )

        val tasks = mutableListOf(
            // Today's tasks
            Task("t_td_1", "Finalize string arrangement for EP Track 2", "music", today, "19:30", "Critical", false, "Focus on counter-melody transition", hashtags = listOf("music", "creative")),
            Task("t_td_2", "Benchmark embedding retrieval speed", "ai", today, "08:30", "High", true, "Optimized vector search under 45ms", hashtags = listOf("ai", "performance")),
            Task("t_td_3", "Heavy lower-body session (Deadlift + Lunges)", "body", today, "17:30", "High", false, "Warm up thoroughly; 3x5 working sets", hashtags = listOf("fitness", "strength")),
            Task("t_td_4", "Follow up with indie game director regarding trailer score", "business", today, "14:00", "Medium", false, "Send updated audio stems", hashtags = listOf("business", "clients")),
            Task("t_td_5", "20-minute evening breathwork & tech disconnect", "mindset", today, "22:15", "Low", false, "Prepare nervous system for deep sleep", hashtags = listOf("recovery", "sleep")),

            // Overdue tasks (demonstrates meaningful postponement patterns)
            Task("t_od_1", "Mix rough vocal demo for Track 1", "music", DateUtils.offsetDate(-5), "20:00", "High", false, "Postponed twice during AI deployment sprint", hashtags = listOf("music", "mix")),
            Task("t_od_2", "Audit monthly expenses & business budget", "business", DateUtils.offsetDate(-12), "16:00", "Medium", false, "Review software subscriptions", hashtags = listOf("business", "finance")),

            // Historical completed milestones across 6 months
            Task("t_hist_1", "Compose thematic motif for EP Track 1", "music", DateUtils.offsetDate(-160), "19:00", "Critical", true, "Captured main melodic idea", hashtags = listOf("music", "creative")),
            Task("t_hist_2", "Record live acoustic guitar textures", "music", DateUtils.offsetDate(-140), "20:00", "High", true, "Clean stereo mic configuration", hashtags = listOf("music", "recording")),
            Task("t_hist_3", "Build foundational Transformer model from scratch", "ai", DateUtils.offsetDate(-150), "09:00", "Critical", true, "PyTorch self-attention implementation verified", hashtags = listOf("ai", "deepwork")),
            Task("t_hist_4", "Hit 90kg deadlift target 3x5", "body", DateUtils.offsetDate(-135), "18:00", "High", true, "Form solid, back neutral", hashtags = listOf("fitness", "strength")),
            Task("t_hist_5", "Interview 5 indie game producers on audio workflows", "business", DateUtils.offsetDate(-120), "15:00", "High", true, "Identified need for rapid dynamic stem delivery", hashtags = listOf("business", "research")),
            Task("t_hist_6", "Draft full orchestration for Track 1", "music", DateUtils.offsetDate(-105), "19:30", "Critical", true, "Woodwinds and brass balanced", hashtags = listOf("music", "orchestration")),
            Task("t_hist_7", "Deploy multi-agent consensus network", "ai", DateUtils.offsetDate(-85), "10:00", "High", true, "State machine handling edge retries", hashtags = listOf("ai", "architecture")),
            Task("t_hist_8", "Implement evaluation suite for LLM outputs", "ai", DateUtils.offsetDate(-60), "11:00", "Critical", true, "Automated regression tests in CI/CD", hashtags = listOf("ai", "testing")),
            Task("t_hist_9", "10k outdoor trail run under 52 minutes", "body", DateUtils.offsetDate(-45), "08:00", "Medium", true, "Pacing maintained throughout", hashtags = listOf("fitness", "cardio")),
            Task("t_hist_10", "Deploy production inference endpoint on cloud", "ai", DateUtils.offsetDate(-25), "14:00", "Critical", true, "Auto-scaling latency within SLA", hashtags = listOf("ai", "devops")),
            Task("t_hist_11", "Complete structural mixdown of Track 2", "music", DateUtils.offsetDate(-15), "20:00", "High", true, "Stereo imaging and dynamic range adjusted", hashtags = listOf("music", "mix"))
        )

        val events = listOf(
            ScheduleEvent("ev_1", "Morning AI Architecture Deep Work", "ai", today, "08:30", "11:30", "Uninterrupted focus. High cognitive load.", hashtags = listOf("ai", "deepwork")),
            ScheduleEvent("ev_2", "Client Outreach & Comms", "business", today, "14:00", "15:00", "Audio licensing follow-ups", hashtags = listOf("business", "clients")),
            ScheduleEvent("ev_3", "Strength Training Session", "body", today, "17:30", "18:45", "Hypertrophy & endurance", hashtags = listOf("fitness", "strength")),
            ScheduleEvent("ev_4", "Studio Composition Focus Block", "music", today, "19:30", "21:30", "No emails or social media. Pure music flow.", hashtags = listOf("music", "creative")),
            ScheduleEvent("ev_5", "Sunday Executive Life Review", "mindset", DateUtils.offsetDate(2), "20:00", "21:00", "System balance audit & schedule protection", hashtags = listOf("review", "mindset"))
        )

        val reminders = listOf(
            Reminder("rm_mus", "Evening Music Composition Session", "19:30", today, "daily", true, notes = "Protect your primary artistic goal", hashtags = listOf("music", "creative")),
            Reminder("rm_ai", "Morning Deep Work Sprint", "08:30", today, "weekdays", true, notes = "Tackle the hardest engineering problem first", hashtags = listOf("ai", "deepwork")),
            Reminder("rm_posture", "Midday Mobility & Posture Check", "13:30", today, "daily", true, notes = "Stand up, stretch hip flexors, drink water", hashtags = listOf("health", "habits")),
            Reminder("rm_review", "Weekly LifeMaxxing System Review", "20:00", today, "weekly", true, notes = "Audit time trade-offs between AI and Music", hashtags = listOf("review", "system"))
        )

        val journal = listOf(
            JournalEntry("j_1", today, "Today's balance feels clearer. Planned the evening music block intentionally at 19:30 instead of letting work drift late.", title = "Evening Music Block Intentions", hashtags = listOf("music", "balance")),
            JournalEntry("j_2", DateUtils.offsetDate(-4), "Realized AI work has consumed 75% of my mental energy this past fortnight. Finished the inference pipeline, but Track 2 vocal demo is overdue. Adjusting evening schedule to prioritize music.", title = "Mental Energy & Schedule Balance", hashtags = listOf("ai", "reflection")),
            JournalEntry("j_3", DateUtils.offsetDate(-18), "Hit a personal record on deadlifts (97.5kg). Physical strength directly fuels my mental endurance during intense coding sprints.", title = "Physical Strength & Deadlift PR", hashtags = listOf("fitness", "milestone")),
            JournalEntry("j_4", DateUtils.offsetDate(-42), "Midway review: AI skills have leaped forward exponentially. Track 1 orchestration sounds rich and cinematic. Key lesson: small daily sessions beat sporadic weekend marathons.", title = "Midway System & Orchestration Review", hashtags = listOf("ai", "music")),
            JournalEntry("j_5", DateUtils.offsetDate(-75), "Warning flag: Skipped 4 guitar sessions in 6 days due to deployment crunches. Sleep was disrupted. Recovery is not a reward for work; it's the prerequisite for quality.", title = "Recovery & Guitar Session Flag", hashtags = listOf("recovery", "burnout")),
            JournalEntry("j_6", DateUtils.offsetDate(-110), "Completed client interviews. 4 out of 5 game creators struggle with adaptive music stems. Good signal for the business plan.", title = "Client Interview Validation", hashtags = listOf("business", "validation")),
            JournalEntry("j_7", DateUtils.offsetDate(-150), "Day 30 of the dual-pursuit system. Managing Music and AI simultaneously feels feasible as long as schedule blocks are strictly defended.", title = "Day 30 Dual-Pursuit System Check", hashtags = listOf("system", "productivity"))
        )

        return DemoPayload(areas, habits, habitLogs, goals, tasks, events, reminders, journal)
    }
}

data class DemoPayload(
    val areas: List<Area>,
    val habits: List<Habit>,
    val habitLogs: List<HabitLog>,
    val goals: List<Goal>,
    val tasks: List<Task>,
    val events: List<ScheduleEvent>,
    val reminders: List<Reminder>,
    val journal: List<JournalEntry>
)
