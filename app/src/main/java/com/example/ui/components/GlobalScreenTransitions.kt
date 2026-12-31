package com.example.ui.components

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.togetherWith
import com.example.ui.viewmodel.LifeMaxxingViewModel

/**
 * GLOBAL SCREEN TRANSITION & ANIMATION STANDARD
 * 
 * Centralized motion specifications for the entire LifeMaxxing OS application.
 * All screens, full-screen forms, sub-screens, and contextual bars inherit
 * these unified timing, easing, and direction rules.
 */
object GlobalScreenTransitions {

    // Centralized Duration Constants (ms)
    const val PAGE_TRANSITION_DURATION = 280
    const val PAGE_FADE_IN_DURATION = 280
    const val PAGE_FADE_OUT_DURATION = 200
    
    const val FORM_ENTER_DURATION = 300
    const val FORM_EXIT_DURATION = 260

    const val TAB_CROSSFADE_IN_DURATION = 220
    const val TAB_CROSSFADE_OUT_DURATION = 160

    const val CONTEXTUAL_BAR_DURATION = 280

    // Centralized Easing Curves
    val StandardEasing = FastOutSlowInEasing
    val HeaderEnter = fadeIn(tween(PAGE_FADE_IN_DURATION, easing = StandardEasing))
    val HeaderExit = fadeOut(tween(PAGE_FADE_OUT_DURATION, easing = StandardEasing))
    val EmphasizedDecelerateEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccelerateEasing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    // Root-level bottom navigation destinations that use cross-fade tab transitions
    val ROOT_BOTTOM_NAV_DESTINATIONS = setOf(
        "dashboard",
        "calendar",
        "tasks",
        "reminders",
        "more"
    )

    /**
     * Standard Global Navigation Transition Specification:
     * - Root Tab Switch: Smooth Cross-fade
     * - Forward Navigation (deeper page): RIGHT-IN (New page enters from Right; previous exits Left with parallax)
     * - Backward Navigation (Back button/gesture): RIGHT-OUT (Current page exits to Right; previous enters from Left)
     */
    fun getScreenTransitionSpec(
        scope: AnimatedContentTransitionScope<String>,
        navDirection: LifeMaxxingViewModel.NavDirection
    ): ContentTransform {
        return if (navDirection == LifeMaxxingViewModel.NavDirection.FORWARD) {
            forwardSlideTransition()
        } else {
            backwardSlideTransition()
        }
    }

    /**
     * Forward Slide Transition: RIGHT-IN
     */
    fun forwardSlideTransition(): ContentTransform {
        val enter = slideInHorizontally(
            animationSpec = tween(durationMillis = PAGE_TRANSITION_DURATION, easing = StandardEasing)
        ) { fullWidth -> fullWidth } + fadeIn(
            animationSpec = tween(durationMillis = PAGE_FADE_IN_DURATION, easing = StandardEasing)
        )

        val exit = slideOutHorizontally(
            animationSpec = tween(durationMillis = PAGE_TRANSITION_DURATION, easing = StandardEasing)
        ) { fullWidth -> -fullWidth / 4 } + fadeOut(
            animationSpec = tween(durationMillis = PAGE_FADE_OUT_DURATION, easing = StandardEasing)
        )

        return enter.togetherWith(exit)
    }

    /**
     * Backward Slide Transition: RIGHT-OUT
     */
    fun backwardSlideTransition(): ContentTransform {
        val enter = slideInHorizontally(
            animationSpec = tween(durationMillis = PAGE_TRANSITION_DURATION, easing = StandardEasing)
        ) { fullWidth -> -fullWidth / 4 } + fadeIn(
            animationSpec = tween(durationMillis = PAGE_FADE_IN_DURATION, easing = StandardEasing)
        )

        val exit = slideOutHorizontally(
            animationSpec = tween(durationMillis = PAGE_TRANSITION_DURATION, easing = StandardEasing)
        ) { fullWidth -> fullWidth } + fadeOut(
            animationSpec = tween(durationMillis = PAGE_FADE_OUT_DURATION, easing = StandardEasing)
        )

        return enter.togetherWith(exit)
    }

    /**
     * Root Bottom Navigation Destination Cross-fade
     */
    fun rootTabCrossfade(): ContentTransform {
        val enter = fadeIn(
            animationSpec = tween(durationMillis = TAB_CROSSFADE_IN_DURATION, easing = StandardEasing)
        )
        val exit = fadeOut(
            animationSpec = tween(durationMillis = TAB_CROSSFADE_OUT_DURATION, easing = StandardEasing)
        )
        return enter.togetherWith(exit)
    }

    /**
     * Sub-Screen Horizontal Transition Spec (for within-screen navigation such as Guide Topic, Tag Detail, Sub-forms)
     */
    fun subScreenTransitionSpec(isForward: Boolean): ContentTransform {
        return if (isForward) {
            forwardSlideTransition()
        } else {
            backwardSlideTransition()
        }
    }

    /**
     * Unified Tab Horizontal Slide Spec for all segmented & swipeable tab screens
     * (Tasks, Reminders, Calendar, Analytics, Data).
     */
    fun tabSlideTransitionSpec(isForward: Boolean): ContentTransform {
        val enter = slideInHorizontally(
            animationSpec = tween(durationMillis = 260, easing = StandardEasing)
        ) { fullWidth -> if (isForward) fullWidth / 2 else -fullWidth / 2 } + fadeIn(
            animationSpec = tween(durationMillis = 220, easing = StandardEasing)
        )

        val exit = slideOutHorizontally(
            animationSpec = tween(durationMillis = 260, easing = StandardEasing)
        ) { fullWidth -> if (isForward) -fullWidth / 3 else fullWidth / 3 } + fadeOut(
            animationSpec = tween(durationMillis = 180, easing = StandardEasing)
        )

        return ContentTransform(
            targetContentEnter = enter,
            initialContentExit = exit,
            sizeTransform = SizeTransform(clip = true)
        )
    }

    /**
     * Full-Screen Form / Creation Page Enter Transition: BOTTOM-IN
     */
    val FullScreenFormEnterTransition: EnterTransition = slideInVertically(
        initialOffsetY = { fullHeight -> fullHeight },
        animationSpec = tween(durationMillis = FORM_ENTER_DURATION, easing = StandardEasing)
    ) + fadeIn(
        animationSpec = tween(durationMillis = FORM_ENTER_DURATION, easing = StandardEasing)
    )

    /**
     * Full-Screen Form / Creation Page Exit Transition: BOTTOM-OUT
     */
    val FullScreenFormExitTransition: ExitTransition = slideOutVertically(
        targetOffsetY = { fullHeight -> fullHeight },
        animationSpec = tween(durationMillis = FORM_EXIT_DURATION, easing = StandardEasing)
    ) + fadeOut(
        animationSpec = tween(durationMillis = FORM_EXIT_DURATION, easing = StandardEasing)
    )

    /**
     * Contextual Multi-Select Bar and Bottom Nav Bar Enter Transition
     */
    val BottomBarEnterTransition: EnterTransition = slideInVertically(
        initialOffsetY = { fullHeight -> fullHeight },
        animationSpec = tween(durationMillis = CONTEXTUAL_BAR_DURATION, easing = StandardEasing)
    ) + fadeIn(
        animationSpec = tween(durationMillis = CONTEXTUAL_BAR_DURATION, easing = StandardEasing)
    )

    /**
     * Contextual Multi-Select Bar and Bottom Nav Bar Exit Transition
     */
    val BottomBarExitTransition: ExitTransition = slideOutVertically(
        targetOffsetY = { fullHeight -> fullHeight },
        animationSpec = tween(durationMillis = CONTEXTUAL_BAR_DURATION, easing = StandardEasing)
    ) + fadeOut(
        animationSpec = tween(durationMillis = CONTEXTUAL_BAR_DURATION, easing = StandardEasing)
    )
}
