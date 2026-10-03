package com.example.ui.screens.guide

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Data structures for the modular LifeMaxxing User Guide & System Manual.
 */

enum class GuideDifficulty {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED,
    ALL_LEVELS
}

enum class GuideCategory(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String
) {
    GETTING_STARTED(
        id = "getting_started",
        title = "Getting Started & System",
        description = "Core philosophy, architecture, and end-to-end workflow",
        iconName = "explore"
    ),
    CORE_EXECUTION(
        id = "core_execution",
        title = "Core Execution",
        description = "Tasks, Habits, Activities, and daily momentum",
        iconName = "check_circle"
    ),
    TIME_AND_PLANNING(
        id = "time_and_planning",
        title = "Time & Planning",
        description = "Schedules, Reminders, Calendar, and Time-blocking",
        iconName = "calendar"
    ),
    STRATEGY_AND_AREAS(
        id = "strategy_and_areas",
        title = "Strategy & Life Areas",
        description = "Goals, Life Areas, weights, and domain balancing",
        iconName = "track_changes"
    ),
    REVIEW_AND_INTELLIGENCE(
        id = "review_and_intelligence",
        title = "Review & Intelligence",
        description = "Analytics, Life Coach, Diagnostics, and Journaling",
        iconName = "analytics"
    ),
    DATA_AND_SYSTEM(
        id = "data_and_system",
        title = "Data, Settings & Audio",
        description = "Datasets, Import/Export, Alarms, Sounds, and UI Theme",
        iconName = "storage"
    ),
    CONCEPTS_COMPARISONS(
        id = "concepts_comparisons",
        title = "Concepts & Comparisons",
        description = "Task vs Reminder, Goal vs Area, and system rules",
        iconName = "school"
    )
}

data class GuideOption(
    val name: String,
    val description: String,
    val possibleValues: String? = null,
    val defaultValue: String? = null
)

data class GuideStep(
    val stepNumber: Int,
    val title: String,
    val instruction: String,
    val tip: String? = null
)

data class GuideSection(
    val id: String,
    val title: String,
    val content: String = "",
    val options: List<GuideOption> = emptyList(),
    val steps: List<GuideStep> = emptyList(),
    val calloutType: String? = null, // "tip", "warning", "info", "rule"
    val calloutText: String? = null
)

data class ComparisonRow(
    val featureOrAspect: String,
    val itemA: String,
    val itemB: String,
    val recommendation: String = ""
)

data class ComparisonTable(
    val title: String,
    val itemAName: String,
    val itemBName: String,
    val rows: List<ComparisonRow>
)

data class GuideTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: GuideCategory,
    val difficulty: GuideDifficulty = GuideDifficulty.BEGINNER,
    val readTimeMinutes: Int = 3,
    val keywords: List<String> = emptyList(),
    val summary: String,
    val whatItIs: String,
    val whyItExists: String,
    val whenToUse: String,
    val sections: List<GuideSection> = emptyList(),
    val comparisonTable: ComparisonTable? = null,
    val practicalExample: String? = null,
    val proTips: List<String> = emptyList(),
    val commonMistakes: List<String> = emptyList(),
    val relatedTopicIds: List<String> = emptyList()
)
