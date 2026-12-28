package com.example.ui.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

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
    val containerColor = MaterialTheme.colorScheme.surface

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
                .screenColumn()
                .heightIn(min = AppThemeTokens.Control.AppBar)
                .padding(horizontal = AppThemeTokens.Spacing.Gutter),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(if (onNavigationClick != null) AppThemeTokens.Control.TouchTarget else 36.dp)
                    .clip(if (onNavigationClick != null) AppThemeTokens.Shape.Control else CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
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
                    contentDescription = if (onNavigationClick != null) "Navigation" else null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(AppThemeTokens.Control.Icon)
                )
            }

            Spacer(modifier = Modifier.width(AppThemeTokens.Spacing.SpaceMD))

            // Screen Title
            Text(
                text = title,
                style = com.example.ui.theme.AppThemeTypography.typography.headTitle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
                    .testTag("app_top_bar_title")
            )

            // Right: Actions
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                actions()

                if (avatarText.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(AppThemeTokens.Spacing.SpaceSM))

                    Box(
                        modifier = Modifier
                            .size(if (onAvatarClick != null) AppThemeTokens.Control.TouchTarget else 32.dp)
                            .clip(AppThemeTokens.Shape.Control)
                            .background(AppThemeTokens.semantic.surface2)
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .then(if (onAvatarClick != null) Modifier.clickable(role = Role.Button, onClick = onAvatarClick) else Modifier)
                            .testTag("app_top_bar_avatar"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = avatarText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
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
            .size(AppThemeTokens.Control.TouchTarget)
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
            modifier = Modifier.size(AppThemeTokens.Control.Icon)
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
