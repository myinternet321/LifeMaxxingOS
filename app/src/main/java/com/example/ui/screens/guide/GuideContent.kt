package com.example.ui.screens.guide

/**
 * Built-in User Guide & System Manual content repository for LifeMaxxingOS.
 * Contains exhaustive documentation, comparisons, workflows, and step-by-step guides.
 */
object GuideContent {

    val topics: List<GuideTopic> by lazy {
        listOf(
            // -------------------------------------------------------------
            // 1. GETTING STARTED & SYSTEM ARCHITECTURE
            // -------------------------------------------------------------
            GuideTopic(
                id = "system_overview",
                title = "The LifeMaxxing System Overview",
                subtitle = "How vision, strategy, daily execution, and analytics connect",
                category = GuideCategory.GETTING_STARTED,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 4,
                keywords = listOf("overview", "system", "philosophy", "workflow", "lifecycle", "getting started", "basics", "introduction"),
                summary = "LifeMaxxing is a closed-loop personal operating system that connects high-level life vision to daily tactical actions and analytics feedback.",
                whatItIs = "LifeMaxxing is not a disjointed to-do list or isolated calendar. It is a unified life operating system where your overarching life vision cascades into strategic Goals, which are categorized by Life Areas, translated into daily Tasks, Habits, and Activities, protected through Schedules and Reminders, and evaluated through deep Analytics and Life Coach reflections.",
                whyItExists = "Traditional productivity apps fail because they separate task lists from calendar time-blocking and long-term goal tracking. Users get overwhelmed by long task lists without scheduled time, or lose sight of whether their daily actions actually advance their core life ambitions. LifeMaxxing closes this loop.",
                whenToUse = "Read this whenever you need a mental model of how different screens and data entities in LifeMaxxing fit together to form a cohesive daily rhythm.",
                practicalExample = """
                    THE COMPLETE 9-STEP LIFEMAXXING CYCLE:
                    1. Vision & Identity: You decide you want to build exceptional physical health.
                    2. Life Area: You create or customize the "Health & Fitness" Area with a 25% target balance weight and a vibrant color.
                    3. Strategic Goal: Under "Health & Fitness", you define the Goal "Run a Half-Marathon by December" with a target deadline and importance 5/5.
                    4. Tactical Execution:
                       • Habit: "Morning 5km Run" (Frequency: 4x/week)
                       • Task: "Buy proper road running shoes" (Due: This Friday, High Priority)
                       • Activity: Log 45 min focused recovery / stretching session.
                    5. Time Protection:
                       • Schedule: Block 06:30 - 07:30 AM every Tue/Thu/Sat on your Calendar.
                       • Reminder: Set a 06:15 AM audible alarm with 10-minute snooze buffer.
                    6. Execution & Check-in: When the alarm rings, execute the run, check off the reminder, and tap the habit ribbon on your Dashboard.
                    7. Analytics: View your Overall Life Score, habit consistency, and area time balance to see if Health & Fitness is receiving its intended 25% focus.
                    8. Life Coach & Journal: Read helpful suggestions for uncommitted goals and log your evening journal reflection.
                    9. Adjustments: Adjust next week's schedule and priorities based on real progress.
                """.trimIndent(),
                sections = listOf(
                    GuideSection(
                        id = "core_pillars",
                        title = "The 3 Core Life Pillars",
                        content = "Every score in LifeMaxxing is anchored to three foundational pillars:\n\n1. Task Execution: How reliably you finish planned tasks on or before their due dates.\n2. Habit Consistency: How regularly you maintain your daily and weekly habits.\n3. Life Balance: How evenly you invest your time and energy across all your life areas.",
                        calloutType = "info",
                        calloutText = "Aim to keep all 3 pillars above 80% to achieve top performance in Analytics."
                    ),
                    GuideSection(
                        id = "daily_rhythm",
                        title = "Recommended Daily Workflow",
                        content = "• Morning (2 min): Open Home / Dashboard. Check your Priority Focus items and Today's Agenda.\n• Daytime: Execute tasks as scheduled. Complete or snooze alarms as they appear.\n• Evening (3 min): Check off completed habits, log an evening Journal reflection, and review tomorrow's planned blocks.",
                        steps = listOf(
                            GuideStep(1, "Morning Review", "Review Today's timeline and urgent reminders on Dashboard."),
                            GuideStep(2, "Protect Time", "Ensure high-priority tasks have corresponding schedule blocks on Calendar."),
                            GuideStep(3, "Execute & Record", "Tap habit icons and task checkboxes immediately after execution."),
                            GuideStep(4, "Evening Reflection", "Write 2 sentences in Journal and check the Life Coach for actionable tips.")
                        )
                    )
                ),
                proTips = listOf(
                    "Start with only 3 to 5 core habits before adding complex goals.",
                    "Always link tasks to a Life Area so your Analytics accurately reflect where your energy goes.",
                    "Use the Contextual Date selector in Calendar to plan ahead for specific days."
                ),
                commonMistakes = listOf(
                    "Creating dozens of tasks with no due dates or scheduled time blocks.",
                    "Neglecting Life Areas until the balance score drops into severe deficit."
                ),
                relatedTopicIds = listOf("dashboard_guide", "tasks_guide", "habits_guide", "goals_guide", "analytics_guide")
            ),

            // -------------------------------------------------------------
            // 2. DASHBOARD / HOME
            // -------------------------------------------------------------
            GuideTopic(
                id = "dashboard_guide",
                title = "Home & Executive Dashboard",
                subtitle = "Your central command center for today's priorities and metrics",
                category = GuideCategory.CORE_EXECUTION,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 3,
                keywords = listOf("home", "dashboard", "executive pulse", "life score", "balance score", "today", "timeline", "quick actions"),
                summary = "The Home screen gives you an instantaneous executive pulse on your life health, priority tasks, habit streaks, today's timeline, and next best action.",
                whatItIs = "The Home screen is the primary landing view of LifeMaxxing. It aggregates your daily execution data into intuitive visual cards: the Executive Life Score gauge, 3 Pillars summary, Today's Focus queue, Habit Quick-Check ribbon, Today's Timeline, and Life Coach recommendations.",
                whyItExists = "To eliminate decision fatigue. When you open the app, you should instantly know what to work on right now without having to dig through multiple menus or calculate deadlines yourself.",
                whenToUse = "Use the Dashboard throughout the day as your primary launchpad for marking tasks complete, ticking habits, and monitoring your daily progress.",
                sections = listOf(
                    GuideSection(
                        id = "dashboard_components",
                        title = "Key Dashboard Elements",
                        content = "• Executive Life Score: A composite 0-100 score measuring your overall life velocity, habit streaks, and area balance.\n• Priority Focus: The top high-priority tasks scheduled for today that require your immediate attention.\n• Habit Ribbon: Single-tap circular chips to check off your habits for today.\n• Next Best Action: An intelligent algorithmic suggestion highlighting the most impactful action you can take right now.\n• Today's Timeline: A synchronized chronological stream of tasks, schedule blocks, and scheduled reminders.",
                        options = listOf(
                            GuideOption("Executive Score Gauge", "Displays overall life health (0-100%) with status badge.", "0 - 100", "Calculated"),
                            GuideOption("Habit Check Chips", "Tap once to mark completed for today. Long press to view details.", "Done / Pending", "Pending"),
                            GuideOption("Quick Create FAB", "Floating button to instantly add tasks, habits, goals, events, or reminders.", "+ Button", "Enabled")
                        )
                    )
                ),
                proTips = listOf(
                    "Tapping on the Executive Score card navigates directly to deep Analytics.",
                    "Tap on any task card directly on the dashboard to open its quick edit sheet."
                ),
                relatedTopicIds = listOf("system_overview", "tasks_guide", "habits_guide", "coach_guide", "analytics_guide")
            ),

            // -------------------------------------------------------------
            // 3. TASKS
            // -------------------------------------------------------------
            GuideTopic(
                id = "tasks_guide",
                title = "Tasks & Action Items",
                subtitle = "Manage one-off execution items, priorities, due dates, and subtasks",
                category = GuideCategory.CORE_EXECUTION,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 4,
                keywords = listOf("tasks", "todo", "action items", "priority", "due date", "subtasks", "checklist", "overdue", "swipe gestures"),
                summary = "Tasks represent discrete, one-off actionable deliverables with deadlines, priority levels, subtask checklists, and optional linked reminders.",
                whatItIs = "A Task is a specific action item that has a defined end state (complete or incomplete). Tasks belong to a Life Area and can have high, medium, or low priority, a scheduled due date, nested checklist items, and an attached alarm reminder.",
                whyItExists = "To track and execute concrete work items cleanly, preventing things from falling through the cracks while feeding your execution analytics.",
                whenToUse = "Create a Task whenever you have a finite deliverable that needs to be completed once (e.g. 'Submit tax filing', 'Finish quarterly slide deck').",
                sections = listOf(
                    GuideSection(
                        id = "task_creation",
                        title = "Creating & Configuring a Task",
                        content = "You can create a task from the Tasks screen, the Dashboard Quick Create FAB, or from inside an Area Workspace.",
                        steps = listOf(
                            GuideStep(1, "Open Task Dialog", "Tap the '+' button or 'New Task' button."),
                            GuideStep(2, "Enter Title & Description", "Be specific and verb-oriented (e.g., 'Draft proposal draft v1')."),
                            GuideStep(3, "Assign Life Area", "Select the relevant life domain (e.g. Career, Health, Finances)."),
                            GuideStep(4, "Set Priority & Due Date", "Choose High (red), Medium (amber), or Low (blue) and pick a target date."),
                            GuideStep(5, "Add Subtasks & Reminder", "Optionally break the task down into sub-checkboxes and toggle a reminder alarm.")
                        ),
                        options = listOf(
                            GuideOption("Title", "The clear name of the task.", "Text", "Required"),
                            GuideOption("Life Area", "Which life domain this work belongs to.", "Area List", "First active area"),
                            GuideOption("Priority", "Urgency and strategic importance.", "High, Medium, Low", "Medium"),
                            GuideOption("Due Date", "When the task is expected to be finished.", "YYYY-MM-DD", "Contextual date"),
                            GuideOption("Subtasks", "Nested checklist steps for complex tasks.", "List of strings", "Empty")
                        )
                    ),
                    GuideSection(
                        id = "task_interactions",
                        title = "Gestures & Quick Actions",
                        content = "• Tap Checkbox: Toggles completion state.\n• Swipe Right: Quick-completes the task.\n• Swipe Left: Triggers quick-delete with confirmation.\n• Bell Icon: Quickly adds or modifies an audible reminder for this task.\n• Filter Bar: Filter tasks by Area, Status (Open/Done/All), Priority, and Date (Today/Upcoming/Overdue).",
                        calloutType = "tip",
                        calloutText = "You can disable or enable swipe gestures in Settings if you prefer strict tap-only interactions."
                    )
                ),
                proTips = listOf(
                    "Break large tasks (>2 hours) into smaller subtasks for higher momentum.",
                    "If a task is critical for today, attach an audible Reminder so you don't miss your execution window."
                ),
                commonMistakes = listOf(
                    "Using Tasks for daily habits. Recurring routines like 'Drink 2L Water' should be created as Habits instead of repetitive tasks."
                ),
                relatedTopicIds = listOf("habits_guide", "reminders_guide", "schedule_guide", "concept_task_vs_reminder", "concept_task_vs_habit")
            ),

            // -------------------------------------------------------------
            // 4. HABITS
            // -------------------------------------------------------------
            GuideTopic(
                id = "habits_guide",
                title = "Habits & Consistency Streaks",
                subtitle = "Build lasting routines, track daily check-ins, and build streaks",
                category = GuideCategory.CORE_EXECUTION,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 3,
                keywords = listOf("habits", "routines", "streaks", "consistency", "frequency", "daily check-in", "logs"),
                summary = "Habits track recurring behaviors that you perform on a daily or weekly cadence, calculating streaks and habit reliability scores.",
                whatItIs = "A Habit is a recurring behavioral routine that you want to practice consistently (e.g. 'Meditate 10 mins', 'Read 20 pages', 'Hit 10,000 steps'). Instead of disappearing when checked off, habits remain active and maintain a daily check-in history.",
                whyItExists = "Lasting life improvement comes from daily compounding routines rather than sporadic bursts of effort. Habits provide the framework for building automatic behaviors.",
                whenToUse = "Use Habits for any non-negotiable or recurring routine that you want to maintain over weeks, months, or years.",
                sections = listOf(
                    GuideSection(
                        id = "habit_frequencies",
                        title = "Habit Options & Target Frequencies",
                        content = "When creating a habit, you can define how often you intend to practice it:",
                        options = listOf(
                            GuideOption("Frequency", "Target cadence for the habit.", "Daily, 3x/week, 5x/week, Weekdays, Weekends", "Daily"),
                            GuideOption("Target Count / Unit", "Optional numerical target per session (e.g. 20 pages, 30 mins).", "Number + Unit", "1 time"),
                            GuideOption("Time of Day", "When you ideally perform it (Morning, Afternoon, Evening, Anytime).", "Time slot", "Anytime"),
                            GuideOption("Life Area", "Which life domain is fortified by this habit.", "Area List", "Required")
                        )
                    ),
                    GuideSection(
                        id = "streaks_and_scoring",
                        title = "Streaks and Habit Scoring",
                        content = "• Current Streak: Number of consecutive scheduled days you have successfully checked in.\n• Longest Streak: Your all-time personal best consecutive check-in record.\n• Reliability Rate: The percentage of days in the current analytics window (7D, 30D, etc.) where this habit was completed.\n• Past Logging: You can navigate to past days on the Calendar screen to back-fill or review past habit check-ins.",
                        calloutType = "rule",
                        calloutText = "Missing a day resets your Current Streak to 0, but your Longest Streak is permanently preserved."
                    )
                ),
                proTips = listOf(
                    "Stack habits with times of day (e.g. attach a Morning habit to your breakfast routine).",
                    "Keep target frequencies realistic. 3x/week consistently is far better than aiming for Daily and failing repeatedly."
                ),
                relatedTopicIds = listOf("tasks_guide", "calendar_guide", "analytics_guide", "concept_task_vs_habit")
            ),

            // -------------------------------------------------------------
            // 5. ACTIVITIES & FOCUS SESSIONS
            // -------------------------------------------------------------
            GuideTopic(
                id = "activities_guide",
                title = "Activities & Focus Time Tracking",
                subtitle = "Log focused effort, track deep work sessions, and measure invested time",
                category = GuideCategory.CORE_EXECUTION,
                difficulty = GuideDifficulty.INTERMEDIATE,
                readTimeMinutes = 3,
                keywords = listOf("activities", "focus", "time tracking", "deep work", "effort", "duration", "hours"),
                summary = "Activities allow you to log focused time blocks and effort dedicated to specific areas and goals, contributing directly to your Area Time Allocation metrics.",
                whatItIs = "An Activity is a record of time spent performing productive, focused, or restorative work (e.g., '90 min Deep Coding Session', '60 min Strength Training', '45 min Financial Review').",
                whyItExists = "Tasks measure what got done, but Activities measure how much actual time and focused energy was invested. This allows LifeMaxxing to compare your intended area balance percentages against your actual tracked time.",
                whenToUse = "Log an Activity after completing a deep work block, workout, reading session, or study period to capture precise time investment.",
                sections = listOf(
                    GuideSection(
                        id = "logging_activities",
                        title = "How to Log an Activity",
                        steps = listOf(
                            GuideStep(1, "Open Create Sheet", "Tap the '+' FAB and choose 'Activity'."),
                            GuideStep(2, "Select Life Area & Goal", "Attribute the effort to the correct domain and optional strategic goal."),
                            GuideStep(3, "Enter Duration", "Specify minutes or hours spent in focused execution."),
                            GuideStep(4, "Add Notes", "Briefly capture what was accomplished or discovered.")
                        )
                    )
                ),
                relatedTopicIds = listOf("tasks_guide", "analytics_guide", "schedule_guide", "concept_task_vs_habit")
            ),

            // -------------------------------------------------------------
            // 6. GOALS & MILESTONES
            // -------------------------------------------------------------
            GuideTopic(
                id = "goals_guide",
                title = "Goals & Strategic Milestones",
                subtitle = "Define measurable outcomes, target dates, and track goal velocity",
                category = GuideCategory.STRATEGY_AND_AREAS,
                difficulty = GuideDifficulty.INTERMEDIATE,
                readTimeMinutes = 4,
                keywords = listOf("goals", "milestones", "targets", "strategy", "deadlines", "progress", "achievements"),
                summary = "Goals represent medium-to-long term strategic outcomes that anchor your daily tasks, habits, and focus schedules.",
                whatItIs = "A Goal is a concrete target or milestone with a target completion date, importance rating (1 to 5 stars), progress percentage (0-100%), and linked Life Area (e.g., 'Publish Technical Book', 'Save $20,000 Emergency Fund').",
                whyItExists = "Without clear goals, daily task lists become reactive firefighting. Goals give strategic direction to your daily tasks and protect your calendar blocks.",
                whenToUse = "Create a Goal whenever you have a high-value milestone that spans across weeks or months and requires multiple tasks and habits to accomplish.",
                sections = listOf(
                    GuideSection(
                        id = "goal_fields",
                        title = "Goal Configuration Options",
                        options = listOf(
                            GuideOption("Title & Vision", "The clear milestone statement.", "Text", "Required"),
                            GuideOption("Target Date", "Target deadline for achieving the goal.", "YYYY-MM-DD", "Future date"),
                            GuideOption("Importance (1-5)", "Strategic weight. High importance goals receive priority alerts in Life Coach.", "1 to 5", "3"),
                            GuideOption("Progress (0-100%)", "Manual or milestone-based completion tracker.", "0 - 100%", "0%"),
                            GuideOption("Status", "Current operational state.", "Active, Completed, Paused", "Active"),
                            GuideOption("Life Area", "Which life pillar this goal expands.", "Area List", "Required")
                        )
                    ),
                    GuideSection(
                        id = "goal_velocity",
                        title = "Goal Velocity in Analytics",
                        content = "The Analytics engine continuously calculates Goal Velocity by comparing the effort you log (tasks, habits, focus blocks) against your goal's progress rate. If a high-importance goal has had zero activity for 14 days, the Life Coach automatically generates a 'Dormant Strategic Goal' alert.",
                        calloutType = "warning",
                        calloutText = "Ensure all active goals with 4 or 5 stars have at least one recurring habit or upcoming schedule block on your calendar."
                    )
                ),
                proTips = listOf(
                    "Limit active goals to no more than 3 per Life Area to prevent strategic dilution.",
                    "Review your goal progress sliders every Sunday during your weekly review."
                ),
                relatedTopicIds = listOf("areas_guide", "coach_guide", "analytics_guide", "concept_goal_vs_area_vs_task")
            ),

            // -------------------------------------------------------------
            // 7. LIFE AREAS & WORKSPACES
            // -------------------------------------------------------------
            GuideTopic(
                id = "areas_guide",
                title = "Life Areas & Dedicated Workspaces",
                subtitle = "Architect your life domains, set target weights, and balance your life",
                category = GuideCategory.STRATEGY_AND_AREAS,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 4,
                keywords = listOf("areas", "life areas", "domains", "workspaces", "weights", "balance", "color coding", "pillars"),
                summary = "Life Areas represent the enduring domains of your existence (Health, Career, Finance, Mind, Relationships). Each area has a target weight and dedicated workspace.",
                whatItIs = "Life Areas are the top-level categories that categorize all tasks, habits, goals, events, and reminders in LifeMaxxing. Unlike goals, areas never 'complete'—they are ongoing domains that require continuous nurturing.",
                whyItExists = "To prevent one area of life (like Work) from consuming 100% of your energy while your Health or Relationships silently decay. Target balance weights let you intentionally distribute your life energy.",
                whenToUse = "Set up your Life Areas during initial onboarding, and visit individual Area Workspaces whenever you want to deep-dive into a single life dimension.",
                sections = listOf(
                    GuideSection(
                        id = "target_weights",
                        title = "Target Balance Weights",
                        content = "Each Life Area is assigned an intended percentage weight (e.g. Career 35%, Health 25%, Mind 15%, Finances 15%, Relationships 10%). The sum of active area weights forms 100%.\n\nThe Analytics engine compares these intended weights against your actual logged tasks, habits, and time blocks, calculating your Life Balance Score.",
                        calloutType = "info",
                        calloutText = "You can adjust area weights anytime in More > Areas & Admin Workspace."
                    ),
                    GuideSection(
                        id = "area_workspaces",
                        title = "Area Workspaces",
                        content = "Tapping any Life Area card in More or Dashboard opens its dedicated Area Workspace. Here you can:\n• View the domain's individual Health Score (0-100%).\n• See all open tasks, active habits, and strategic goals belonging exclusively to this area.\n• Quickly create items pre-assigned to this area.",
                        steps = listOf(
                            GuideStep(1, "Open More Screen", "Navigate to More from the bottom bar."),
                            GuideStep(2, "Select Life Area", "Tap on any area chip (e.g. Health & Fitness)."),
                            GuideStep(3, "Manage Domain", "Review active goals, habits, and tasks focused entirely on that domain.")
                        )
                    )
                ),
                proTips = listOf(
                    "Keep active areas between 4 and 7. Having too many areas makes balancing difficult.",
                    "Use distinct colors and recognizable icons for each area for rapid visual scanning across the app."
                ),
                relatedTopicIds = listOf("goals_guide", "analytics_guide", "concept_goal_vs_area_vs_task")
            ),

            // -------------------------------------------------------------
            // 8. SCHEDULES & TIME BLOCKING
            // -------------------------------------------------------------
            GuideTopic(
                id = "schedule_guide",
                title = "Schedules & Time Blocking",
                subtitle = "Protect your calendar, block focus windows, and manage appointments",
                category = GuideCategory.TIME_AND_PLANNING,
                difficulty = GuideDifficulty.INTERMEDIATE,
                readTimeMinutes = 3,
                keywords = listOf("schedule", "events", "time blocking", "agenda", "calendar blocks", "appointments", "timeline"),
                summary = "Schedules and Calendar Events allow you to allocate specific start and end times to your day, turning intentions into committed calendar blocks.",
                whatItIs = "A Schedule Event is a calendar block with a fixed date, start time, end time, location/details, and assigned Life Area (e.g. '09:00 - 11:30 Deep Focus Work', '18:00 - 19:00 Gym Session').",
                whyItExists = "Tasks without dedicated time blocks rarely get done. Time blocking bridges the gap between your to-do list and the physical 24 hours available in a day.",
                whenToUse = "Use Schedules for meetings, appointments, fixed commitments, or dedicated deep work time blocks where you protect your focus.",
                sections = listOf(
                    GuideSection(
                        id = "event_creation",
                        title = "Creating a Schedule Event",
                        options = listOf(
                            GuideOption("Title", "Name of the meeting or focus block.", "Text", "Required"),
                            GuideOption("Date", "Day of the event.", "YYYY-MM-DD", "Contextual date"),
                            GuideOption("Start & End Time", "Time window for the event.", "HH:MM (12h/24h)", "Current time"),
                            GuideOption("Life Area", "Which life domain this block serves.", "Area List", "Required"),
                            GuideOption("Location / Notes", "Meeting link, room, or preparation notes.", "Text", "Optional")
                        )
                    )
                ),
                proTips = listOf(
                    "Block your most challenging tasks during your peak productive hours (visible in Analytics).",
                    "Leave 15-30 minute buffer blocks between intensive calendar events to prevent cognitive fatigue."
                ),
                relatedTopicIds = listOf("calendar_guide", "reminders_guide", "concept_schedule_vs_reminder")
            ),

            // -------------------------------------------------------------
            // 9. REMINDERS & ALARMS
            // -------------------------------------------------------------
            GuideTopic(
                id = "reminders_guide",
                title = "Reminders, Alarms & Notifications",
                subtitle = "Time-sensitive alerts, full-screen popups, snooze controls, and recurring alarms",
                category = GuideCategory.TIME_AND_PLANNING,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 5,
                keywords = listOf("reminders", "alarms", "notifications", "snooze", "recurring", "full screen", "sound", "vibration", "missed"),
                summary = "Reminders provide precise, punctual auditory and visual notifications for tasks and critical moments, complete with rich snooze and completion actions.",
                whatItIs = "A Reminder is an exact-time trigger that fires a system notification, sound alarm, vibration pattern, or full-screen wake-up alert on your Android device.",
                whyItExists = "To provide intrusive, fail-safe alerts for time-critical moments (e.g. taking medication, joining an urgent call, leaving for an appointment) that shouldn't rely on you remembering to open the app.",
                whenToUse = "Attach a Reminder whenever an action MUST occur at an exact hour and minute.",
                sections = listOf(
                    GuideSection(
                        id = "alarm_options_config",
                        title = "Per-Reminder Alarm Options & Alert Levels",
                        content = "Every reminder includes dedicated, customizable alarm controls:\n• Alarm Sound: Toggle sound on/off and choose from built-in system tones or custom imported audio files with instant Play/Stop preview buttons.\n• Vibration: Toggle vibration on/off and select from 9 distinct haptic patterns (Short, Medium, Long, Heartbeat, Pulse, Rapid, Double Beat, SOS, Escalating) with immediate live vibration preview on selection.\n• Snooze: Toggle snooze availability and choose your preferred snooze duration (5, 10, 15, 20, 25, or 30 minutes).\n• Alert Level: Choose between Normal (Heads-Up Notification) or High Alert (Full-Screen Wake-Up Alarm).",
                        options = listOf(
                            GuideOption("Alarm Sound", "Per-reminder audio toggle and tone selector with Play/Stop preview.", "System / Custom Tones", "Default Tone (On)"),
                            GuideOption("Vibration", "Per-reminder haptic toggle and pattern selector with live haptic preview.", "Short, Medium, Long, Heartbeat, Pulse, Rapid, Double Beat, SOS, Escalating", "Short (On)"),
                            GuideOption("Snooze", "Per-reminder snooze toggle and interval duration.", "5, 10, 15, 20, 25, 30 minutes", "5 minutes (On)"),
                            GuideOption("Alert Level", "Delivery urgency style when the reminder fires.", "Normal / High Alert (Full-Screen)", "Normal")
                        )
                    ),
                    GuideSection(
                        id = "reminder_actions",
                        title = "Notification Actions & Snooze Options",
                        content = "When a reminder triggers at its scheduled future time, you receive rich action buttons directly in the Android notification shade and in full-screen mode:\n\n• Complete: Instantly marks the reminder occurrence completed. If linked to a Task, you can also tap 'Complete + Task' to finish both at once.\n• Snooze: Delays the alarm by the reminder's configured snooze interval (5–30m) when Snooze is enabled.\n• Dismiss / Skip Occurrence: Silences the alarm or skips to the next scheduled recurrence.",
                        calloutType = "tip",
                        calloutText = "Past or overdue reminders never auto-fire when merely opening or refreshing the app—alarms only trigger at their scheduled future time."
                    ),
                    GuideSection(
                        id = "recurring_reminders",
                        title = "Recurring Reminders & Occurrence Lifecycle",
                        content = "Reminders can repeat:\n• Once\n• Daily\n• Weekdays (Mon-Fri)\n• Weekends (Sat-Sun)\n• Weekly, Monthly, or Yearly\n• Custom Days of the Week (M, T, W, T, F, S, S)\n\nEach occurrence has its own lifecycle state: Scheduled, Completed, Snoozed, or Missed.",
                        options = listOf(
                            GuideOption("Scheduled", "Scheduled to trigger at target future time.", "Default", "Scheduled"),
                            GuideOption("Completed", "User acknowledged and marked finished.", "Action", "-"),
                            GuideOption("Snoozed", "Delayed by the configured snooze duration.", "Action", "-"),
                            GuideOption("Missed", "Time has passed without acknowledgement.", "Automatic", "-")
                        )
                    )
                ),
                proTips = listOf(
                    "Test your custom notification audio and volume in Settings to ensure alarms are audible.",
                    "Grant Android 13+ Notification Permissions and Battery Optimization exemptions for uninterrupted alarms."
                ),
                relatedTopicIds = listOf("settings_guide", "tasks_guide", "concept_task_vs_reminder", "concept_schedule_vs_reminder")
            ),

            // -------------------------------------------------------------
            // 10. CALENDAR & CONTEXTUAL PLANNING
            // -------------------------------------------------------------
            GuideTopic(
                id = "calendar_guide",
                title = "Calendar & Multi-Stream Agenda",
                subtitle = "Unified daily agenda combining tasks, habits, events, reminders, and notes",
                category = GuideCategory.TIME_AND_PLANNING,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 3,
                keywords = listOf("calendar", "agenda", "contextual date", "date picker", "heatmap", "timeline", "day view"),
                summary = "The Calendar screen unifies all your life streams onto a single visual timeline for any selected day, with monthly activity heatmaps.",
                whatItIs = "A comprehensive multi-stream view that displays all Tasks, Habits, Calendar Blocks, Reminders, and Daily Journal entries scheduled for any selected date.",
                whyItExists = "To give you complete situational awareness for any specific day in the past, present, or future without switching between separate screens.",
                whenToUse = "Use the Calendar for weekly planning, reviewing upcoming days, or inspecting past execution history.",
                sections = listOf(
                    GuideSection(
                        id = "contextual_date",
                        title = "The Contextual Date Feature",
                        content = "When you select a date on the Calendar (e.g. next Wednesday), that date becomes the active Contextual Date. If you tap Quick Create (+) from that view, new tasks, reminders, and events are automatically pre-filled with that exact date, saving you manual date-entry steps.",
                        calloutType = "info",
                        calloutText = "The selected date is highlighted with an active badge across the top bar."
                    )
                ),
                relatedTopicIds = listOf("schedule_guide", "tasks_guide", "journal_guide")
            ),

            // -------------------------------------------------------------
            // 11. JOURNAL & NOTES
            // -------------------------------------------------------------
            GuideTopic(
                id = "journal_guide",
                title = "Journal, Reflections & Daily Notes",
                subtitle = "Capture thoughts, record daily mood, and log evening reflections",
                category = GuideCategory.REVIEW_AND_INTELLIGENCE,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 3,
                keywords = listOf("journal", "notes", "reflections", "daily notes", "thoughts", "mood", "evening review"),
                summary = "Journal entries allow you to anchor thoughts, retrospective insights, and freeform notes to specific dates.",
                whatItIs = "A private, distraction-free journaling tool built directly into your life operating system. Entries are date-stamped and searchable.",
                whyItExists = "Unexamined productivity leads to burnout. Capturing reflections (energy levels, roadblocks, gratitude, lessons learned) provides essential context to your numerical analytics.",
                whenToUse = "Write an entry during your evening wind-down routine or whenever you have a creative breakthrough or challenge you need to unpack.",
                sections = listOf(
                    GuideSection(
                        id = "journal_workflow",
                        title = "Recommended 3-Question Evening Prompt",
                        content = "1. What went exceptionally well today?\n2. Where did I encounter distractions or obstacles?\n3. What is my single most important focus for tomorrow?",
                        calloutType = "tip",
                        calloutText = "You can view all past journal entries in chronological order or search keywords across your entire history."
                    )
                ),
                relatedTopicIds = listOf("coach_guide", "analytics_guide", "calendar_guide")
            ),

            // -------------------------------------------------------------
            // 12. LIFE COACH & HELPFUL SUGGESTIONS
            // -------------------------------------------------------------
            GuideTopic(
                id = "coach_guide",
                title = "Life Coach & Helpful Suggestions",
                subtitle = "Automatic tips, life balance alerts, and next best action guidance",
                category = GuideCategory.REVIEW_AND_INTELLIGENCE,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 4,
                keywords = listOf("coach", "life coach", "insights", "suggestions", "gaps", "next best action", "burnout", "balance alert"),
                summary = "The Life Coach continuously looks at your tasks and habits to detect neglected areas, paused goals, overdue items, and helpful next steps.",
                whatItIs = "A helpful guide that reviews your activity in real-time, offering clear warnings, positive streak highlights, and actionable tips.",
                whyItExists = "To act as an impartial personal guide that highlights blind spots before they turn into major setbacks.",
                whenToUse = "Check the Life Coach tab during your morning plan and weekly review.",
                sections = listOf(
                    GuideSection(
                        id = "diagnostic_rules",
                        title = "Standard Guidance & Alerts",
                        content = "• Neglected Area Alert: Triggered when an active Life Area has had zero task or habit check-ins in the past 7 days.\n• Paused Goal Alert: Triggered when a high-priority goal has no scheduled time blocks or active tasks.\n• Habit Consistency Warning: Triggered when a habit's check-in rate drops noticeably compared to its usual average.\n• Overdue Task Alert: Triggered when multiple open tasks have passed their due dates.\n• High Life Balance: Positive tip shown when all active areas are receiving their intended focus.",
                        calloutType = "rule",
                        calloutText = "Guidance alerts update dynamically as you complete tasks and check in habits."
                    )
                ),
                relatedTopicIds = listOf("analytics_guide", "goals_guide", "areas_guide")
            ),

            // -------------------------------------------------------------
            // 13. ANALYTICS & LIFE INSIGHTS
            // -------------------------------------------------------------
            GuideTopic(
                id = "analytics_guide",
                title = "Analytics & Life Insights",
                subtitle = "Clear charts, planned vs completed tasks, peak hours, and life balance",
                category = GuideCategory.REVIEW_AND_INTELLIGENCE,
                difficulty = GuideDifficulty.INTERMEDIATE,
                readTimeMinutes = 5,
                keywords = listOf("analytics", "metrics", "life score", "pillars", "workload", "peak hours", "effort vs progress", "life balance"),
                summary = "The Analytics screen provides clear insights into how you spend your time, which goals are on track, and what areas need your attention.",
                whatItIs = "A personal dashboard showing your Overall Life Score, 3 Core Pillars, Planned vs Done Tasks, Goal Progress, Life Balance across areas, and Peak Productive Hours.",
                whyItExists = "To replace guesswork with clear numbers so you always know what you are doing, what is improving, and what needs adjustment.",
                whenToUse = "Use weekly and monthly to review your progress and plan upcoming weeks.",
                sections = listOf(
                    GuideSection(
                        id = "time_windows",
                        title = "Time Period Filter",
                        content = "You can filter your analytics across 8 distinct time horizons:\n• Today: Immediate intraday performance.\n• 7 Days: Current weekly review.\n• 14 Days: 2-week comparison.\n• 30 Days: Monthly summary.\n• 90 Days: Quarterly review.\n• 6 Months: 6-month progress.\n• 1 Year: Annual review.\n• All Time: Complete history."
                    ),
                    GuideSection(
                        id = "key_metrics",
                        title = "Key Metrics Explained",
                        content = "• Overall Life Score (0-100): Combines task completion, habit consistency, and life balance into one easy score.\n• Planned vs Completed: Compares how many tasks you planned with how many you finished to help you manage your workload.\n• On-Time Rate: The percentage of tasks completed on or before their due dates.\n• Average Delay: The average delay in days for completed tasks.\n• Peak Productive Hours: Shows which part of the day (Morning, Afternoon, Evening, Night) you complete the most tasks."
                    )
                ),
                proTips = listOf(
                    "Tap on any card in Analytics to view individual tasks, habits, and goals behind the numbers.",
                    "If you see a large number of overdue tasks, try planning fewer items per day to stay on schedule."
                ),
                relatedTopicIds = listOf("coach_guide", "areas_guide", "concept_analytics_metrics")
            ),

            // -------------------------------------------------------------
            // 14. SEARCH, FILTERS & MULTI-MODE SORTING
            // -------------------------------------------------------------
            GuideTopic(
                id = "search_filter_sort_guide",
                title = "Search, Filters & Multi-Mode Sorting",
                subtitle = "Locate any item instantly and organize lists by custom criteria",
                category = GuideCategory.CORE_EXECUTION,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 3,
                keywords = listOf("search", "filters", "sorting", "query", "find", "organize", "alphabetical", "priority sort"),
                summary = "LifeMaxxing includes comprehensive filtering by Area, Priority, Status, and Date, plus multi-criteria sorting across all entity screens.",
                whatItIs = "Universal search and organization tools available on Tasks, Reminders, Habits, Goals, Schedule, and the User Guide.",
                whyItExists = "As your personal database grows to hundreds of items, finding specific information and focusing on subsets of data must be instant.",
                whenToUse = "Whenever you want to view a focused list (e.g. 'Show only High Priority tasks in Career due Today').",
                sections = listOf(
                    GuideSection(
                        id = "filter_options",
                        title = "Standard Filter Dimensions",
                        content = "• Area Filter: Filter by 'All Areas' or isolate any single Life Area.\n• Status Filter: Switch between Open, Done, or All.\n• Priority Filter: Show only High, Medium, Low, or All priorities.\n• Date Filter: Quick toggle between Today, Upcoming, and Overdue.\n• Sort Options: Sort by Due Date, Priority (High-to-Low), Title (A-Z), Category, or Custom Order with Ascending/Descending direction toggles."
                    )
                ),
                relatedTopicIds = listOf("tasks_guide", "reminders_guide", "concept_filter_vs_search_vs_sort")
            ),

            // -------------------------------------------------------------
            // 15. DATASETS & PROFILE ISOLATION
            // -------------------------------------------------------------
            GuideTopic(
                id = "datasets_guide",
                title = "Datasets & Multi-Profile Isolation",
                subtitle = "Manage separate life profiles, create sandboxes, and switch environments",
                category = GuideCategory.DATA_AND_SYSTEM,
                difficulty = GuideDifficulty.INTERMEDIATE,
                readTimeMinutes = 4,
                keywords = listOf("datasets", "profiles", "isolation", "sandbox", "switch dataset", "duplicate", "reset", "starter plan"),
                summary = "Datasets provide complete, isolated silos for your data. Switch between Personal, Work, Academic, or Simulation profiles with zero cross-contamination.",
                whatItIs = "A Dataset is a self-contained database sandbox. Every Task, Habit, Goal, Area, Event, Reminder, and Journal entry belongs strictly to its parent Dataset.",
                whyItExists = "To allow users to separate distinct life contexts (e.g., Personal Life vs Corporate Work) or experiment in a simulation sandbox without polluting their real life history.",
                whenToUse = "Create a new Dataset when starting a distinct life chapter, managing a separate business entity, or testing new routines.",
                sections = listOf(
                    GuideSection(
                        id = "dataset_management",
                        title = "Dataset Operations (in More > Data)",
                        content = "• Switch Active Dataset: Instant single-tap switching in More > Data & Export Management.\n• Create New Dataset: Creates a clean blank slate.\n• Duplicate Current Dataset: Creates a snapshot copy of all existing items.\n• Rename / Delete: Safely rename or delete datasets (the active dataset cannot be deleted until you switch to another).\n• Load 6-Month Realistic Plan: Pre-loads a comprehensive, battle-tested system template with balanced areas, goals, habits, and tasks.\n• Reset All Data: Clears the current dataset back to factory state.",
                        calloutType = "warning",
                        calloutText = "Resetting or deleting a dataset is permanent. Always export a JSON backup beforehand."
                    )
                ),
                relatedTopicIds = listOf("import_export_guide", "concept_dataset_isolation")
            ),

            // -------------------------------------------------------------
            // 16. IMPORT, EXPORT & BACKUPS
            // -------------------------------------------------------------
            GuideTopic(
                id = "import_export_guide",
                title = "Import, Export & Data Portability",
                subtitle = "Full JSON backups, CSV exports, Executive HTML reports, and validation",
                category = GuideCategory.DATA_AND_SYSTEM,
                difficulty = GuideDifficulty.INTERMEDIATE,
                readTimeMinutes = 4,
                keywords = listOf("import", "export", "backup", "json", "csv", "executive report", "share", "restore", "portability"),
                summary = "You have 100% ownership of your data with seamless offline JSON backups, CSV spreadsheet exports, and formatted executive reports.",
                whatItIs = "A robust data interchange engine located in More > Data & Export Management. It allows full backup creation, CSV spreadsheet analysis in Excel/Google Sheets, and comprehensive import validation.",
                whyItExists = "Your life data belongs to you. Offline-first local storage ensures total privacy, while easy export guarantees zero platform lock-in.",
                whenToUse = "Perform a weekly JSON export to keep a safe backup on Google Drive, or export CSV files for external analysis.",
                sections = listOf(
                    GuideSection(
                        id = "export_formats",
                        title = "Export Formats Explained",
                        content = "• Full Dataset JSON: Complete, lossless structural snapshot containing all areas, tasks, habits, habit logs, goals, events, reminders, and journal entries.\n• CSV Spreadsheet: Tabular data format ideal for opening in Microsoft Excel or Google Sheets for custom formula crunching.\n• Executive Life Report: Formatted Markdown/HTML report summarizing your Life Scores, Pillar status, and active strategic goals for personal archiving.\n• System Share Sheet: Tap 'Share File' to instantly send backups to Google Drive, Email, or Messaging apps."
                    ),
                    GuideSection(
                        id = "import_modes",
                        title = "Import Modes & Pre-Validation",
                        content = "When importing a JSON or CSV file, LifeMaxxing runs an automatic Structural Pre-Validation check and lets you choose between three import modes:\n\n1. Replace Current Dataset: Clears the active dataset and replaces it with the imported data.\n2. Create as New Dataset: Imports the data into a brand new isolated dataset with a custom name.\n3. Merge into Current Dataset: Safely merges imported items into your existing dataset without erasing current records.",
                        calloutType = "info",
                        calloutText = "Invalid JSON or corrupt CSV structures will display a clear diagnostic report before making any changes to your database."
                    )
                ),
                relatedTopicIds = listOf("datasets_guide", "settings_guide")
            ),

            // -------------------------------------------------------------
            // 17. SYSTEM SETTINGS, THEMES & AUDIO
            // -------------------------------------------------------------
            GuideTopic(
                id = "settings_guide",
                title = "Settings, Themes, Audio & Haptics",
                subtitle = "Dark/Light modes, 12h/24h time format, custom audio, vibration, and volume",
                category = GuideCategory.DATA_AND_SYSTEM,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 4,
                keywords = listOf("settings", "theme", "dark mode", "light mode", "time format", "am pm", "24 hour", "audio", "sound", "vibration", "volume"),
                summary = "Configure the visual aesthetics, time display standards, and alarm sound engine in More > System Settings & Themes.",
                whatItIs = "The centralized configuration hub for personalizing your application experience.",
                whyItExists = "To let you tailor visual contrast, time standards, and audible alarm urgency to your personal preferences.",
                whenToUse = "Configure your preferences when first setting up the app or adjusting alarm volume.",
                sections = listOf(
                    GuideSection(
                        id = "appearance_settings",
                        title = "Appearance & Interface Options",
                        options = listOf(
                            GuideOption("Theme Mode", "Switch between Dark Mode, Light Mode, or Follow System.", "Dark, Light, System", "Dark"),
                            GuideOption("Time Format", "Toggle between 12-Hour AM/PM and 24-Hour Military format.", "12h (AM/PM) / 24h", "12h"),
                            GuideOption("Swipe Gestures", "Enable or disable swipe actions on task and reminder list items.", "On / Off", "On")
                        )
                    ),
                    GuideSection(
                        id = "audio_settings",
                        title = "Audio, Alarms, Volume & Sound Library",
                        options = listOf(
                            GuideOption("Alarm & Reminder Volume", "Choose between Default Volume (uses system alarm stream level) or Custom Volume with a dedicated 0–100% slider.", "Default Volume / Custom Volume (0–100%)", "Default Volume"),
                            GuideOption("Sound Profiles & Custom Library", "Choose Default Notification, Alarm Clock, Ringtone, or upload/manage custom audio files (.mp3, .wav, .ogg, .m4a) with Play/Stop preview.", "Built-in / Custom Library", "Default Notification"),
                            GuideOption("Audio Playback Duration", "Set max alarm ringing duration before auto-stopping.", "10s, 30s, 1m, 5m, Loop", "30s"),
                            GuideOption("Haptic Vibration", "Global master toggle for haptic vibration during alarms.", "Enabled / Disabled", "Enabled"),
                            GuideOption("Send Instant Test Notification Now", "Fires an immediate test notification and alarm sound to verify volume and haptics.", "Action Button", "-")
                        )
                    )
                ),
                proTips = listOf(
                    "Always tap 'Test Notification Now' after selecting a custom sound to ensure system volume is calibrated."
                ),
                relatedTopicIds = listOf("reminders_guide", "data_and_system")
            ),

            // -------------------------------------------------------------
            // 18. CONCEPTS & COMPARISONS: GOAL vs AREA vs TASK
            // -------------------------------------------------------------
            GuideTopic(
                id = "concept_goal_vs_area_vs_task",
                title = "Concept: Goal vs Area vs Task",
                subtitle = "Clear architectural boundaries between domains, milestones, and actions",
                category = GuideCategory.CONCEPTS_COMPARISONS,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 3,
                keywords = listOf("concept", "comparison", "goal vs area", "task vs goal", "architecture", "difference", "clarification"),
                summary = "Understand the fundamental distinction between ongoing life domains (Areas), finite strategic milestones (Goals), and immediate action items (Tasks).",
                whatItIs = "A conceptual framework to ensure you categorize your life intentions into the correct structure.",
                whyItExists = "Confusing these three leads to messy databases, unclear priorities, and failed execution.",
                whenToUse = "Refer to this whenever you are unsure whether an idea should be created as a Task, a Goal, or a Life Area.",
                comparisonTable = ComparisonTable(
                    title = "Goal vs Area vs Task Comparison",
                    itemAName = "Dimension",
                    itemBName = "Life Area | Strategic Goal | Tactical Task",
                    rows = listOf(
                        ComparisonRow("Time Horizon", "Permanent / Lifelong", "Weeks to Months (Finite)", "Hours to Days (Immediate)"),
                        ComparisonRow("Completion State", "Never completes (nurtured)", "Completes at 100% progress", "Checked off once"),
                        ComparisonRow("Example", "Health & Fitness", "Run Half-Marathon by Dec", "Buy running shoes"),
                        ComparisonRow("Hierarchy", "Top-level parent container", "Child of Area", "Child of Area & linked to Goal")
                    )
                ),
                practicalExample = """
                    CORRECT HIERARCHY:
                    • Life Area: Career & Business (Ongoing Domain)
                      └── Strategic Goal: Launch SaaS Product v1 by November (Finite Milestone)
                            ├── Habit: Code 2 hours daily (Recurring Discipline)
                            ├── Task: Design database schema (Discrete Action Item)
                            └── Schedule: Mon-Fri 08:00 - 10:00 AM (Protected Calendar Block)
                """.trimIndent(),
                relatedTopicIds = listOf("system_overview", "areas_guide", "goals_guide", "tasks_guide")
            ),

            // -------------------------------------------------------------
            // 19. CONCEPTS & COMPARISONS: TASK vs REMINDER
            // -------------------------------------------------------------
            GuideTopic(
                id = "concept_task_vs_reminder",
                title = "Concept: Task vs Reminder",
                subtitle = "When to use an action deliverable vs a time-specific alarm trigger",
                category = GuideCategory.CONCEPTS_COMPARISONS,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 3,
                keywords = listOf("concept", "comparison", "task vs reminder", "alarm vs todo", "notifications", "difference"),
                summary = "Tasks represent what needs to be done. Reminders represent the exact alarm trigger that notifies you when to do it.",
                whatItIs = "Clarification on how action tracking (Tasks) and audible alert triggers (Reminders) collaborate.",
                whyItExists = "Some tasks do not need an alarm, while some alarms (like taking medication) do not require a heavy task checklist.",
                whenToUse = "Consult when deciding whether to add a task, set a standalone reminder, or link both together.",
                comparisonTable = ComparisonTable(
                    title = "Task vs Reminder Comparison",
                    itemAName = "Aspect",
                    itemBName = "Task | Reminder",
                    rows = listOf(
                        ComparisonRow("Primary Purpose", "Tracks deliverables, subtasks, notes, priority", "Fires exact-time audible sound & notification"),
                        ComparisonRow("Time Sensitivity", "Due by end of day or date", "Must trigger at exact hour:minute"),
                        ComparisonRow("Snooze Capability", "Reschedule due date", "Snooze 5m, 10m, 1h, tomorrow"),
                        ComparisonRow("Best Practice", "Use for work deliverables", "Use for time-critical moments & alarms")
                    )
                ),
                proTips = listOf(
                    "You can easily attach a Reminder to any Task by tapping the Bell icon on the task card."
                ),
                relatedTopicIds = listOf("tasks_guide", "reminders_guide", "concept_schedule_vs_reminder")
            ),

            // -------------------------------------------------------------
            // 20. CONCEPTS & COMPARISONS: TASK vs HABIT vs ACTIVITY
            // -------------------------------------------------------------
            GuideTopic(
                id = "concept_task_vs_habit_vs_activity",
                title = "Concept: Task vs Habit vs Activity",
                subtitle = "The three forms of execution: One-off, Recurring Cadence, and Time Investment",
                category = GuideCategory.CONCEPTS_COMPARISONS,
                difficulty = GuideDifficulty.INTERMEDIATE,
                readTimeMinutes = 3,
                keywords = listOf("concept", "comparison", "task vs habit", "habit vs activity", "execution", "difference"),
                summary = "Distinguish between finite tasks, recurring discipline streaks (habits), and logged duration blocks (activities).",
                whatItIs = "A breakdown of the three execution entities in LifeMaxxing.",
                whyItExists = "To ensure your daily actions are tracked using the model that best incentivizes long-term consistency.",
                whenToUse = "Review when creating new routines or tracking work sessions.",
                comparisonTable = ComparisonTable(
                    title = "Task vs Habit vs Activity Comparison",
                    itemAName = "Aspect",
                    itemBName = "Task | Habit | Activity",
                    rows = listOf(
                        ComparisonRow("Nature", "One-off deliverable", "Recurring daily routine", "Logged duration block"),
                        ComparisonRow("Success Metric", "Done / Incomplete", "Streak & Consistency %", "Hours / Minutes logged"),
                        ComparisonRow("Analytics Impact", "Task Velocity & On-Time Rate", "Habit Pillar Score", "Area Time Allocation %"),
                        ComparisonRow("Example", "Write chapter 1", "Write 500 words daily", "Logged 90 min deep work")
                    )
                ),
                relatedTopicIds = listOf("tasks_guide", "habits_guide", "activities_guide")
            ),

            // -------------------------------------------------------------
            // 21. CONCEPTS & COMPARISONS: SCHEDULE vs REMINDER
            // -------------------------------------------------------------
            GuideTopic(
                id = "concept_schedule_vs_reminder",
                title = "Concept: Schedule vs Reminder",
                subtitle = "Calendar time blocking vs audible notification triggers",
                category = GuideCategory.CONCEPTS_COMPARISONS,
                difficulty = GuideDifficulty.INTERMEDIATE,
                readTimeMinutes = 3,
                keywords = listOf("concept", "comparison", "schedule vs reminder", "calendar vs alarm", "time blocking"),
                summary = "Schedules reserve duration blocks on your day's timeline, while Reminders fire intrusive alarms at specific moments.",
                whatItIs = "Understanding the difference between spatial calendar planning (Schedules) and temporal alarms (Reminders).",
                whyItExists = "A 2-hour meeting needs a Schedule block, whereas a prompt to dial into that meeting at 08:58 needs a Reminder.",
                whenToUse = "Deciding whether to place a block on your calendar or schedule an alarm alert.",
                comparisonTable = ComparisonTable(
                    title = "Schedule vs Reminder Comparison",
                    itemAName = "Feature",
                    itemBName = "Schedule Event | Reminder Alarm",
                    rows = listOf(
                        ComparisonRow("Time Representation", "Span of time (Start Time to End Time)", "Single point in time (Trigger Time)"),
                        ComparisonRow("Calendar View", "Draws visual block on daily timeline", "Displays as timestamped alarm badge"),
                        ComparisonRow("Audible Alarm", "Visual on calendar", "Plays audio chime & vibration popup"),
                        ComparisonRow("Best Used For", "Meetings, workouts, deep work blocks", "Punctual triggers, alarms, pills, reminders")
                    )
                ),
                relatedTopicIds = listOf("schedule_guide", "reminders_guide", "calendar_guide")
            ),

            // -------------------------------------------------------------
            // 22. CONCEPTS: HOW ANALYTICS SCORES ARE CALCULATED
            // -------------------------------------------------------------
            GuideTopic(
                id = "concept_analytics_metrics",
                title = "Concept: How Analytics Scores Are Calculated",
                subtitle = "Clear explanations and calculations behind your life scores",
                category = GuideCategory.CONCEPTS_COMPARISONS,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 4,
                keywords = listOf("analytics", "formulas", "math", "life score", "balance formula", "workload", "calculations"),
                summary = "A simple breakdown of how LifeMaxxing calculates your Life Score, habit consistency, and life area balance.",
                whatItIs = "A transparent guide showing how each score in Analytics is computed from your daily activities.",
                whyItExists = "To provide total transparency so you understand exactly how your tasks and habits impact your scores.",
                whenToUse = "Read this if you want to understand how to keep your life scores high and well-balanced.",
                sections = listOf(
                    GuideSection(
                        id = "formula_breakdowns",
                        title = "Core Score Calculations",
                        content = "1. Overall Life Score:\nScore = (Task Completion * 0.35) + (Habit Consistency * 0.35) + (Life Balance * 0.30)\n\n2. Task Completion Rate:\nRate = (Completed Tasks / Total Scheduled Tasks) * On-Time Factor\n\n3. Habit Consistency:\nConsistency = Average of check-in rates across all active habits in the selected period\n\n4. Life Balance:\nBalance = 100 - (Total difference between your intended area priority % and actual tracked effort %)\n\n5. Planned vs Done Workload:\nDifference = Planned Tasks - Completed Tasks",
                        calloutType = "info",
                        calloutText = "All metrics are computed strictly locally on your device without sending any data to external servers."
                    )
                ),
                relatedTopicIds = listOf("analytics_guide", "coach_guide", "system_overview")
            ),

            // -------------------------------------------------------------
            // 23. GLOBAL HASHTAG SYSTEM & SECONDARY CLASSIFICATION
            // -------------------------------------------------------------
            GuideTopic(
                id = "hashtags_guide",
                title = "Tags & Secondary Classification",
                subtitle = "Tags and items across all life pillars with full filter and sort",
                category = GuideCategory.CORE_EXECUTION,
                difficulty = GuideDifficulty.BEGINNER,
                readTimeMinutes = 3,
                keywords = listOf("hashtags", "tags", "filters", "sort", "classification", "normalization", "directory", "cross-pillar", "chips"),
                summary = "Tags provide a flexible, user-defined secondary classification system across Tasks, Goals, Habits, Events, Reminders, and Journal Reflections.",
                whatItIs = "While Life Areas represent major high-level life pillars (e.g. Health, Career, Music), Tags offer lightweight, user-defined cross-pillar labels (e.g. #deepwork, #q3, #finance, #urgent, #coding) that allow instant filtering across all entity types.",
                whyItExists = "Areas group broad domains, but users often need project-level, context-level, or status-level tags that cut across multiple areas. Tags bridge this gap without cluttering area categories.",
                whenToUse = "Add tags when creating or editing any entity using the built-in Tags input field, or search, filter, and sort tags and items in the dedicated Tags screen.",
                sections = listOf(
                    GuideSection(
                        id = "hashtags_vs_areas",
                        title = "Areas vs. Tags Distinction",
                        content = "• Areas = Major high-level categories with target balance weights (e.g. Health & Fitness, AI Architecture).\n• Tags = Flexible secondary user-defined filters (e.g. #deepwork, #high-impact, #finance).\n• Multi-Selection = A single entity belongs to 1 primary Area, but can have multiple Tags.",
                        calloutType = "info",
                        calloutText = "Tags automatically normalize (# prefix removal, space to hyphen conversion, case-folding) to prevent duplicate tags."
                    ),
                    GuideSection(
                        id = "hashtags_usage",
                        title = "Tags Screen, Filtering, Sorting & Drilldown",
                        content = "• Search, Filter & Sort = Filter tags by entity type, life area, or item count, and sort by total items, tag name, or category counts.\n• Cross-Pillar Drilldown = Tap any tag to see, filter, and sort all linked Tasks, Goals, Habits, Events, Reminders, and Notes in one view.\n• Multi-Select Actions = Long-press any tag to enter Selection Mode. From here, you can select multiple tags to delete, change their color, or export them. When exactly one tag is selected, you can use the 'Rename' action to safely rename it across all associated tasks, goals, habits, reminders, and notes simultaneously.\n• Dataset Sync = Tags respect active dataset switching, JSON/CSV import & export, and local database persistence."
                    )
                ),
                proTips = listOf(
                    "Use tags like #deepwork or #quick-win to filter tasks by mental energy required.",
                    "Type '#' followed by tag name in the picker or journal text to auto-add tags."
                ),
                commonMistakes = listOf(
                    "Creating Areas for temporary tags instead of using Hashtags."
                ),
                relatedTopicIds = listOf("system_overview", "tasks_guide", "goals_guide", "journal_guide")
            )
        )
    }

    /**
     * Search across all manual chapters by title, subtitle, category, summary, keywords,
     * whatItIs, whyItExists, howToUseIt, proTips, commonMistakes, examples, sections, options, and tables.
     * Case-insensitive, partial matching. If the search query or token appears anywhere, returns the chapter.
     */
    fun searchTopics(query: String): List<GuideTopic> {
        val trimmed = query.trim().lowercase()
        if (trimmed.isBlank()) return topics

        val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }

        return topics.mapNotNull { topic ->
            var score = 0

            val titleLower = topic.title.lowercase()
            val subtitleLower = topic.subtitle.lowercase()
            val catTitleLower = topic.category.title.lowercase()
            val summaryLower = topic.summary.lowercase()
            val keywordsLower = topic.keywords.map { it.lowercase() }
            val whatLower = topic.whatItIs.lowercase()
            val whyLower = topic.whyItExists.lowercase()
            val howLower = topic.whenToUse.lowercase()
            val proTipsLower = topic.proTips.map { it.lowercase() }
            val mistakesLower = topic.commonMistakes.map { it.lowercase() }
            val exampleLower = topic.practicalExample?.lowercase() ?: ""

            // Exact full query boost
            if (titleLower.contains(trimmed)) score += 50
            if (subtitleLower.contains(trimmed)) score += 30
            if (summaryLower.contains(trimmed)) score += 25
            if (whatLower.contains(trimmed) || whyLower.contains(trimmed) || howLower.contains(trimmed)) score += 20

            for (token in tokens) {
                if (titleLower.contains(token)) score += 30
                if (subtitleLower.contains(token)) score += 20
                if (catTitleLower.contains(token)) score += 15
                if (keywordsLower.any { it.contains(token) }) score += 20
                if (summaryLower.contains(token)) score += 15
                if (whatLower.contains(token)) score += 10
                if (whyLower.contains(token)) score += 10
                if (howLower.contains(token)) score += 10
                if (exampleLower.contains(token)) score += 8
                if (proTipsLower.any { it.contains(token) }) score += 10
                if (mistakesLower.any { it.contains(token) }) score += 10

                // Check sections, steps, callouts, and options
                for (sec in topic.sections) {
                    if (sec.title.lowercase().contains(token)) score += 12
                    if (sec.content.lowercase().contains(token)) score += 8
                    sec.calloutText?.let { ctText ->
                        if (ctText.lowercase().contains(token)) score += 8
                    }
                    for (step in sec.steps) {
                        if (step.title.lowercase().contains(token)) score += 10
                        if (step.instruction.lowercase().contains(token)) score += 8
                        if (step.tip?.lowercase()?.contains(token) == true) score += 6
                    }
                    for (opt in sec.options) {
                        if (opt.name.lowercase().contains(token)) score += 15
                        if (opt.description.lowercase().contains(token)) score += 8
                        if (opt.possibleValues?.lowercase()?.contains(token) == true) score += 6
                    }
                }

                // Check comparison table
                topic.comparisonTable?.let { ct ->
                    if (ct.title.lowercase().contains(token)) score += 10
                    if (ct.itemAName.lowercase().contains(token) || ct.itemBName.lowercase().contains(token)) score += 8
                    for (row in ct.rows) {
                        if (row.featureOrAspect.lowercase().contains(token)) score += 8
                        if (row.itemA.lowercase().contains(token) || row.itemB.lowercase().contains(token)) score += 6
                    }
                }
            }

            if (score > 0) Pair(topic, score) else null
        }.sortedByDescending { it.second }.map { it.first }
    }

    fun getTopicById(id: String): GuideTopic? {
        return topics.find { it.id == id }
    }

    fun getTopicsByCategory(category: GuideCategory): List<GuideTopic> {
        return topics.filter { it.category == category }
    }

    fun getRelatedTopics(topic: GuideTopic): List<GuideTopic> {
        return topic.relatedTopicIds.mapNotNull { getTopicById(it) }
    }
}
