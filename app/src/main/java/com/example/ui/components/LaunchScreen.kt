package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import kotlinx.coroutines.delay

/**
 * Branded cold-start launch screen overlay for LifeMaxxing OS.
 * Plays once on app launch, respects reduced-motion preferences, and can be tapped to skip.
 */
@Composable
fun LifeMaxxingLaunchOverlay(
    visible: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val context = LocalContext.current
    val reducedMotion = remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }

    val badgeScale = remember { Animatable(if (reducedMotion) 1f else 0.86f) }
    val contentAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val progressAnim = remember { Animatable(0f) }

    LaunchedEffect(visible) {
        if (!visible) return@LaunchedEffect
        if (reducedMotion) {
            progressAnim.snapTo(1f)
            delay(350)
            onFinished()
        } else {
            badgeScale.animateTo(1f, animationSpec = tween(380, easing = FastOutSlowInEasing))
            contentAlpha.animateTo(1f, animationSpec = tween(260, easing = FastOutSlowInEasing))
            progressAnim.animateTo(1f, animationSpec = tween(520, easing = FastOutSlowInEasing))
            delay(120)
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(if (reducedMotion) 0 else 280)),
        modifier = modifier
    ) {
        val bgModifier = if (s.isDark) {
            Modifier.background(s.bg)
        } else {
            Modifier.background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFEEF4FF), s.bg, Color(0xFFFFFFFF))
                )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(bgModifier)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onFinished
                ),
            contentAlignment = Alignment.Center
        ) {
            // Subtle concentric halo behind the emblem
            Box(
                modifier = Modifier
                    .size(210.dp)
                    .scale(badgeScale.value)
                    .clip(CircleShape)
                    .background(s.primary.copy(alpha = if (s.isDark) 0.10f else 0.07f))
            )
            Box(
                modifier = Modifier
                    .size(144.dp)
                    .scale(badgeScale.value)
                    .clip(CircleShape)
                    .background(s.primary.copy(alpha = if (s.isDark) 0.16f else 0.11f))
            )

            Column(
                modifier = Modifier.padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = s.primary,
                    border = BorderStroke(2.dp, s.primarySoft.copy(alpha = 0.6f)),
                    shadowElevation = if (s.isDark) 0.dp else 8.dp,
                    modifier = Modifier
                        .size(84.dp)
                        .scale(badgeScale.value)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = LucideIcons.Sparkles,
                            contentDescription = "LifeMaxxing OS",
                            tint = s.onPrimary,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "LifeMaxxing OS",
                    style = typo.screenTitle.copy(
                        fontSize = 24.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = s.ink,
                    modifier = Modifier.alpha(contentAlpha.value)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Clarity · Focus · Momentum",
                    style = typo.supportingText.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = s.muted,
                    modifier = Modifier.alpha(contentAlpha.value)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Sleek animated progress bar pill
                Box(
                    modifier = Modifier
                        .width(124.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(s.borderStrong)
                        .alpha(contentAlpha.value)
                ) {
                    Box(
                        modifier = Modifier
                            .width(124.dp * progressAnim.value)
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(s.primary)
                    )
                }
            }
        }
    }
}
