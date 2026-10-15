package com.example.ui.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

/**
 * AppTopBar
 * - Fixed header with blurred surface background (SurfaceContainer/85 with backdrop effect).
 * - Left side: Circular icon avatar container (36.dp, 10% primary tint) + Screen Title.
 * - Right side: Action icon buttons (≥44.dp - 48.dp min touch target) and user avatar badge (32.dp).
 */
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector = Icons.Outlined.CheckCircle,
    avatarText: String = "LM",
    onNavigationClick: (() -> Unit)? = null,
    onAvatarClick: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f)

    Surface(
        color = containerColor,
        modifier = modifier
            .fillMaxWidth()
            .testTag("app_top_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topInset)
                .height(64.dp)
                .padding(horizontal = AppThemeTokens.Spacing.Gutter),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Circular icon avatar container (36.dp, 10% primary tint)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
                        shape = CircleShape
                    )
                    .then(
                        if (onNavigationClick != null) {
                            Modifier.clickable(
                                role = Role.Button,
                                onClick = onNavigationClick
                            )
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = navigationIcon,
                    contentDescription = "App Icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(AppThemeTokens.Spacing.SpaceMD))

            // Screen Title
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .testTag("app_top_bar_title")
            )

            // Right: Actions
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                actions()

                if (avatarText.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(AppThemeTokens.Spacing.SpaceSM))

                    // User avatar badge (32.dp)
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(
                                width = 1.5.dp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.35f),
                                shape = CircleShape
                            )
                            .clickable(
                                role = Role.Button,
                                onClick = { onAvatarClick?.invoke() }
                            )
                            .testTag("app_top_bar_avatar"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = avatarText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppTopBarActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Preview(name = "AppTopBar - Light", showBackground = true)
@Composable
private fun AppTopBarLightPreview() {
    LifeMaxxingTheme(darkTheme = false) {
        AppTopBar(
            title = "Tasks",
            actions = {
                AppTopBarActionButton(
                    icon = Icons.Outlined.Search,
                    contentDescription = "Search",
                    onClick = {}
                )
                AppTopBarActionButton(
                    icon = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    onClick = {}
                )
            }
        )
    }
}

@Preview(name = "AppTopBar - Dark", showBackground = true)
@Composable
private fun AppTopBarDarkPreview() {
    LifeMaxxingTheme(darkTheme = true) {
        AppTopBar(
            title = "Tasks",
            actions = {
                AppTopBarActionButton(
                    icon = Icons.Outlined.Search,
                    contentDescription = "Search",
                    onClick = {}
                )
                AppTopBarActionButton(
                    icon = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    onClick = {}
                )
            }
        )
    }
}
