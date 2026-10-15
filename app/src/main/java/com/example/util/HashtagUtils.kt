package com.example.util

import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.JournalEntry
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import java.util.Locale

data class HashtagUsage(
    val tag: String,
    val totalCount: Int,
    val taskCount: Int = 0,
    val goalCount: Int = 0,
    val habitCount: Int = 0,
    val eventCount: Int = 0,
    val reminderCount: Int = 0,
    val journalCount: Int = 0,
    val createdAt: Long = 0L
) {
    val displayTag: String get() = HashtagUtils.formatDisplay(tag)
}

data class HashtagAssociatedItems(
    val tag: String,
    val tasks: List<Task> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val habits: List<Habit> = emptyList(),
    val events: List<ScheduleEvent> = emptyList(),
    val reminders: List<Reminder> = emptyList(),
    val journalEntries: List<JournalEntry> = emptyList()
) {
    val totalCount: Int get() = tasks.size + goals.size + habits.size + events.size + reminders.size + journalEntries.size
    val isEmpty: Boolean get() = totalCount == 0
}

object HashtagUtils {

    /**
     * Normalizes a hashtag string:
     * - Trims leading/trailing whitespace
     * - Removes leading '#' symbols
     * - Replaces spaces and forbidden characters with hyphens
     * - Converts to lower-case for deterministic indexing & deduplication
     */
    fun normalize(raw: String): String {
        var clean = raw.trim()
        while (clean.startsWith("#")) {
            clean = clean.removePrefix("#").trim()
        }
        if (clean.isBlank()) return ""
        // Replace spaces with hyphens and sanitize letters/numbers/underscores/hyphens
        val sanitized = clean
            .replace("\\s+".toRegex(), "-")
            .replace("[^\\p{L}\\p{N}_-]".toRegex(), "")
            .trim('-', '_')
            .lowercase(Locale.ROOT)
        return if (sanitized.isNotBlank()) sanitized else clean.lowercase(Locale.ROOT)
    }

    /**
     * Formats a normalized tag for UI display with a '#' prefix.
     */
    fun formatDisplay(tag: String): String {
        val clean = tag.trim().removePrefix("#")
        return if (clean.isBlank()) "" else "#$clean"
    }

    fun isInternalTag(tag: String): Boolean {
        val t = tag.lowercase(Locale.ROOT).trim().removePrefix("#")
        if (t.isBlank()) return true
        if (t.startsWith("dataset_") || t == "system" || t == "internal" || t.startsWith("new-v")) return true
        if (t.matches("^[jtghre]_[a-z0-9]+$".toRegex())) return true // internal database IDs
        if (t in setOf(
            "title", "text", "spans", "paragraphs", "idx", "align", "alignment", "type",
            "heading", "subheading", "bullet", "number", "body", "left", "center", "right",
            "bold", "italic", "underline", "h1", "h2", "h3", "h4", "h5", "h6", "strong", "em",
            "true", "false", "btrue", "bfalse", "itrue", "ifalse", "utrue", "ufalse", "null", "undefined"
        )) return true
        if (t.startsWith("spans") || t.startsWith("paragraphs") || t.startsWith("idx") || t.startsWith("align")) return true
        if (t.startsWith("btrue") || t.startsWith("bfalse") || t.startsWith("itrue") || t.startsWith("ifalse")) return true
        if (t.contains("*") || t.contains("<") || t.contains(">") || t.contains("{") || t.contains("}") || t.contains("[") || t.contains("]")) return true
        return false
    }

    /**
     * Parses a raw string or list into a deduplicated, normalized list of hashtags.
     */
    fun parse(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        val trimmed = raw.trim()
        // If raw contains rich text JSON or markdown syntax, do not parse as hashtags
        if (trimmed.startsWith("{") || trimmed.contains("\"v\":") || trimmed.contains("###") || trimmed.contains("**") || trimmed.contains("<u>") || trimmed.contains("<li>")) {
            return emptyList()
        }
        if (trimmed.startsWith("[")) {
            if (trimmed.endsWith("]")) {
                val tokens = trimmed.removeSurrounding("[", "]")
                    .split(",")
                    .map { it.trim().removeSurrounding("\"", "'") }
                return tokens
                    .map { normalize(it) }
                    .filter { it.isNotBlank() && !isInternalTag(it) }
                    .distinct()
            }
            return emptyList()
        }
        val hashMatches = "#[a-zA-Z0-9_-]+".toRegex().findAll(trimmed).map { it.value }.toList()
        if (hashMatches.isNotEmpty()) {
            return hashMatches
                .map { normalize(it) }
                .filter { it.isNotBlank() && !isInternalTag(it) }
                .distinct()
        }
        if (trimmed.contains(",")) {
            val tokens = trimmed.split(",")
            return tokens
                .map { normalize(it) }
                .filter { it.isNotBlank() && !isInternalTag(it) }
                .distinct()
        }
        val single = normalize(trimmed)
        return if (single.isNotBlank() && !isInternalTag(single)) listOf(single) else emptyList()
    }

    /**
     * Converts a list of hashtags into a canonical comma-separated string for persistence.
     */
    fun serialize(tags: List<String>): String {
        return tags
            .map { normalize(it) }
            .filter { it.isNotBlank() && !isInternalTag(it) }
            .distinct()
            .joinToString(",")
    }

    /**
     * Determines whether an item's tag collection contains the target tag (case-insensitive & normalized).
     */
    fun containsTag(itemTags: List<String>, targetTag: String): Boolean {
        val normTarget = normalize(targetTag)
        if (normTarget.isBlank() || isInternalTag(normTarget)) return false
        return itemTags.any { normalize(it) == normTarget }
    }

    /**
     * Collects all unique, normalized hashtags across all active dataset entities.
     */
    fun extractAllDistinct(
        tasks: List<Task>,
        goals: List<Goal>,
        habits: List<Habit>,
        events: List<ScheduleEvent>,
        reminders: List<Reminder>,
        journal: List<JournalEntry>
    ): List<String> {
        val set = linkedSetOf<String>()
        tasks.forEach { t -> t.hashtags.forEach { val n = normalize(it); if (n.isNotBlank() && !isInternalTag(n)) set.add(n) } }
        goals.forEach { g -> g.hashtags.forEach { val n = normalize(it); if (n.isNotBlank() && !isInternalTag(n)) set.add(n) } }
        habits.forEach { h -> h.hashtags.forEach { val n = normalize(it); if (n.isNotBlank() && !isInternalTag(n)) set.add(n) } }
        events.forEach { e -> e.hashtags.forEach { val n = normalize(it); if (n.isNotBlank() && !isInternalTag(n)) set.add(n) } }
        reminders.forEach { r -> r.hashtags.forEach { val n = normalize(it); if (n.isNotBlank() && !isInternalTag(n)) set.add(n) } }
        journal.forEach { j -> j.hashtags.forEach { val n = normalize(it); if (n.isNotBlank() && !isInternalTag(n)) set.add(n) } }
        return set.sorted()
    }

    /**
     * Computes usage frequency and entity breakdown for each hashtag in the active dataset.
     */
    fun computeUsage(
        tasks: List<Task>,
        goals: List<Goal>,
        habits: List<Habit>,
        events: List<ScheduleEvent>,
        reminders: List<Reminder>,
        journal: List<JournalEntry>
    ): List<HashtagUsage> {
        val allTags = extractAllDistinct(tasks, goals, habits, events, reminders, journal)
        return allTags.map { tag ->
            val norm = normalize(tag)
            val tCount = tasks.count { containsTag(it.hashtags, norm) }
            val gCount = goals.count { containsTag(it.hashtags, norm) }
            val hCount = habits.count { containsTag(it.hashtags, norm) }
            val eCount = events.count { containsTag(it.hashtags, norm) }
            val rCount = reminders.count { containsTag(it.hashtags, norm) }
            val jCount = journal.count { containsTag(it.hashtags, norm) }
            val total = tCount + gCount + hCount + eCount + rCount + jCount
            val createdTimestamps = listOfNotNull(
                tasks.filter { containsTag(it.hashtags, norm) && it.createdAt > 0L }.minOfOrNull { it.createdAt },
                goals.filter { containsTag(it.hashtags, norm) && it.createdAt > 0L }.minOfOrNull { it.createdAt },
                habits.filter { containsTag(it.hashtags, norm) && it.createdAt > 0L }.minOfOrNull { it.createdAt },
                events.filter { containsTag(it.hashtags, norm) && it.createdAt > 0L }.minOfOrNull { it.createdAt },
                reminders.filter { containsTag(it.hashtags, norm) && it.createdAt > 0L }.minOfOrNull { it.createdAt },
                journal.filter { containsTag(it.hashtags, norm) && it.createdAt > 0L }.minOfOrNull { it.createdAt }
            )
            val tagCreatedAt = createdTimestamps.minOrNull() ?: 0L
            HashtagUsage(
                tag = norm,
                totalCount = total,
                taskCount = tCount,
                goalCount = gCount,
                habitCount = hCount,
                eventCount = eCount,
                reminderCount = rCount,
                journalCount = jCount,
                createdAt = tagCreatedAt
            )
        }.sortedWith(compareByDescending<HashtagUsage> { it.createdAt }.thenByDescending { it.totalCount }.thenBy { it.tag })
    }

    /**
     * Retrieves all items matching a specified hashtag across all entity types.
     */
    fun getAssociatedItems(
        tag: String,
        tasks: List<Task>,
        goals: List<Goal>,
        habits: List<Habit>,
        events: List<ScheduleEvent>,
        reminders: List<Reminder>,
        journal: List<JournalEntry>
    ): HashtagAssociatedItems {
        val norm = normalize(tag)
        if (norm.isBlank()) return HashtagAssociatedItems(tag = tag)
        return HashtagAssociatedItems(
            tag = norm,
            tasks = tasks.filter { containsTag(it.hashtags, norm) },
            goals = goals.filter { containsTag(it.hashtags, norm) },
            habits = habits.filter { containsTag(it.hashtags, norm) },
            events = events.filter { containsTag(it.hashtags, norm) },
            reminders = reminders.filter { containsTag(it.hashtags, norm) },
            journalEntries = journal.filter { containsTag(it.hashtags, norm) }
        )
    }
}
