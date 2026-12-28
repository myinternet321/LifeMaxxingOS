package com.example.ui.components.library.atomic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppCircularIconButton
import com.example.ui.components.AppCompactButton
import com.example.ui.components.CompactInteractiveTarget
import com.example.ui.components.CircularButtonStyle
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .defaultMinSize(minHeight = AppThemeTokens.Control.InputHeight),
            shape = AppShapes.Control,
            colors = ButtonDefaults.buttonColors(
                containerColor = s.primary,
                contentColor = s.onPrimary,
                disabledContainerColor = s.primary.copy(alpha = 0.45f),
                disabledContentColor = s.onPrimary.copy(alpha = 0.85f)
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, style = typo.body, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tonal: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .defaultMinSize(minHeight = AppThemeTokens.Control.InputHeight),
            shape = AppShapes.Control,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (tonal) s.primarySoft else s.surface2,
                contentColor = if (tonal) s.primaryInk else s.ink,
                disabledContainerColor = s.surface2.copy(alpha = 0.5f),
                disabledContentColor = s.muted
            ),
            border = if (tonal) null else BorderStroke(1.dp, s.border),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, style = typo.body, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun OutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .defaultMinSize(minHeight = AppThemeTokens.Control.InputHeight),
            shape = AppShapes.Control,
            colors = ButtonDefaults.buttonColors(
                containerColor = s.surface,
                contentColor = s.ink,
                disabledContainerColor = s.surface,
                disabledContentColor = s.muted
            ),
            border = BorderStroke(1.dp, if (enabled) s.borderStrong else s.border),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, style = typo.body, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun CompactOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    CompactInteractiveTarget(onClick = onClick, modifier = modifier, enabled = enabled) {
        Row(
            modifier = Modifier
                .heightIn(min = 32.dp)
                .clip(AppShapes.Pill)
                .background(if (enabled) s.surface2 else s.surface2.copy(alpha = 0.5f))
                .border(1.dp, if (enabled) s.border else s.border.copy(alpha = 0.5f), AppShapes.Pill)
                .padding(horizontal = 10.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    leadingIcon,
                    contentDescription = null,
                    tint = if (enabled) s.ink2 else s.muted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text,
                color = if (enabled) s.ink2 else s.muted,
                style = typo.description.copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: Boolean = false
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    CompactInteractiveTarget(onClick = onClick, modifier = modifier, enabled = enabled) {
        Box(
            modifier = Modifier
                .heightIn(min = 28.dp)
                .clip(AppShapes.Chip)
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            Text(
                text = text,
                style = typo.description.copy(fontWeight = FontWeight.SemiBold),
                color = when {
                    !enabled -> s.muted.copy(alpha = 0.45f)
                    accent -> s.primaryInk
                    else -> s.muted
                },
                maxLines = 1
            )
        }
    }
}

@Composable
fun IconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color? = null,
    size: Dp = AppThemeTokens.Control.IconButton
) {
    val s = AppThemeTokens.semantic
    CompactInteractiveTarget(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        contentDescription = contentDescription
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(AppShapes.Control),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = (tint ?: s.ink2).copy(alpha = if (enabled) 1f else 0.45f),
                modifier = Modifier.size(AppThemeTokens.Control.Icon)
            )
        }
    }
}

@Composable
fun CircularIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: CircularButtonStyle = CircularButtonStyle.Tinted,
    showDot: Boolean = false,
    size: Dp = AppThemeTokens.Control.IconButton
) {
    AppCircularIconButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        style = style,
        showDot = showDot,
        size = size,
        shape = com.example.ui.components.IconButtonShape.Circle
    )
}

@Composable
fun FloatingActionButton(
    icon: ImageVector = Icons.Default.Add,
    contentDescription: String = "Create",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = AppThemeTokens.Control.Fab
) {
    val s = AppThemeTokens.semantic
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
            .size(size)
            .aspectRatio(1f)
            .then(
                if (!s.isDark) Modifier.shadow(6.dp, CircleShape, ambientColor = s.primary, spotColor = s.primary)
                else Modifier
            )
            .clip(CircleShape)
            .background(s.primary)
            .border(3.dp, s.surface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = s.onPrimary, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
fun DestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = Icons.Default.Delete
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .defaultMinSize(minHeight = AppThemeTokens.Control.InputHeight),
            shape = AppShapes.Control,
            colors = ButtonDefaults.buttonColors(
                containerColor = s.lateBg,
                contentColor = s.lateInk,
                disabledContainerColor = s.lateBg.copy(alpha = 0.45f),
                disabledContentColor = s.lateInk.copy(alpha = 0.45f)
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, style = typo.body, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun CompactButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    AppCompactButton(label = text, onClick = onClick, modifier = modifier, icon = icon)
}

@Composable
fun LoadingButton(
    text: String,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val interactive = enabled && !loading
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onClick,
            enabled = interactive,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .defaultMinSize(minHeight = AppThemeTokens.Control.InputHeight),
            shape = AppShapes.Control,
            colors = ButtonDefaults.buttonColors(
                containerColor = s.primary,
                contentColor = s.onPrimary,
                disabledContainerColor = s.primary.copy(alpha = 0.6f),
                disabledContentColor = s.onPrimary
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = s.onPrimary
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = typo.body, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ButtonsPreviewLight() {
    LifeMaxxingTheme(darkTheme = false) {
        Column(Modifier.background(AppThemeTokens.semantic.bg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton("Save", onClick = {})
                SecondaryButton("Cancel", onClick = {})
                OutlinedButton("Edit", onClick = {})
            }
            CompactOutlinedButton("View all", onClick = {})
            CompactOutlinedButton("Disabled", onClick = {}, enabled = false)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                DestructiveButton("Delete", onClick = {})
                CompactButton("Check in", onClick = {}, icon = Icons.Default.Check)
                LoadingButton("Saving", loading = true, onClick = {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularIconButton(Icons.Default.Notifications, "Reminders", onClick = {}, showDot = true)
                FloatingActionButton(onClick = {})
                TextButton("View all", onClick = {})
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ButtonsPreviewDark() {
    LifeMaxxingTheme(darkTheme = true) {
        Column(Modifier.background(AppThemeTokens.semantic.bg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton("Save", onClick = {})
                SecondaryButton("Cancel", onClick = {})
                DestructiveButton("Delete", onClick = {})
            }
            CompactOutlinedButton("View all", onClick = {})
            CompactOutlinedButton("Disabled", onClick = {}, enabled = false)
        }
    }
}
