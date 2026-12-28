package com.example.ui.designsystem.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.example.ui.designsystem.components.screenColumn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Domain
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.designsystem.components.AppTopBar
import com.example.ui.designsystem.components.AppTopBarActionButton
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

enum class AppThemeMode {
    SYSTEM, LIGHT, DARK
}

/**
 * Settings / More View
 * Features: Workspace/Domain selectors, theme toggle, dataset management (Import data & Export data).
 */
@Composable
fun DesignSystemSettingsView(
    currentThemeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    selectedDomain: String,
    domains: List<String>,
    onDomainSelected: (String) -> Unit,
    datasetsCount: Int,
    onManageDatasetsClick: () -> Unit,
    onImportDataClick: () -> Unit,
    onExportDataClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = "Settings",
                actions = {
                    AppTopBarActionButton(
                        icon = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        onClick = {}
                    )
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .screenColumn()
                .padding(top = innerPadding.calculateTopPadding())
                .testTag("settings_lazy_column"),
            contentPadding = PaddingValues(
                start = AppThemeTokens.Spacing.Gutter,
                end = AppThemeTokens.Spacing.Gutter,
                top = AppThemeTokens.Spacing.SpaceMD,
                bottom = AppThemeTokens.Grid.DockClearance + innerPadding.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceLG)
        ) {
            // Theme Section
            item {
                SectionHeader(title = "App theme", icon = Icons.Outlined.Palette)
                Spacer(modifier = Modifier.height(8.dp))
                ThemeSelectorCard(
                    currentTheme = currentThemeMode,
                    onThemeChange = onThemeModeChange
                )
            }

            // Domain Workspace Selector Section
            item {
                SectionHeader(title = "Domain", icon = Icons.Outlined.Domain)
                Spacer(modifier = Modifier.height(8.dp))
                DomainSelectorCard(
                    selectedDomain = selectedDomain,
                    domains = domains,
                    onDomainSelected = onDomainSelected
                )
            }

            // Datasets & Data IO Section
            item {
                SectionHeader(title = "Datasets", icon = Icons.Outlined.Storage)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Manage Datasets Item
                    SettingsActionCard(
                        title = "Datasets",
                        subtitle = "$datasetsCount datasets available",
                        icon = Icons.Outlined.Storage,
                        onClick = onManageDatasetsClick
                    )

                    // Import data and Export data placed directly one after another with meaningful icons
                    SettingsActionCard(
                        title = "Import data",
                        subtitle = "Import JSON or CSV",
                        icon = Icons.Outlined.Upload,
                        onClick = onImportDataClick
                    )

                    SettingsActionCard(
                        title = "Export data",
                        subtitle = "Save a JSON or CSV file",
                        icon = Icons.Outlined.Download,
                        onClick = onExportDataClick
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ThemeSelectorCard(
    currentTheme: AppThemeMode,
    onThemeChange: (AppThemeMode) -> Unit
) {
    val cardShape = AppThemeTokens.Shape.ExtraLarge

    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = AppThemeTokens.Elevation.Level1),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = AppThemeTokens.Control.Stroke,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = cardShape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemeOptionButton(
                title = "Light",
                icon = Icons.Outlined.LightMode,
                isSelected = currentTheme == AppThemeMode.LIGHT,
                onClick = { onThemeChange(AppThemeMode.LIGHT) },
                modifier = Modifier.weight(1f)
            )
            ThemeOptionButton(
                title = "Dark",
                icon = Icons.Outlined.DarkMode,
                isSelected = currentTheme == AppThemeMode.DARK,
                onClick = { onThemeChange(AppThemeMode.DARK) },
                modifier = Modifier.weight(1f)
            )
            ThemeOptionButton(
                title = "System",
                icon = Icons.Outlined.Palette,
                isSelected = currentTheme == AppThemeMode.SYSTEM,
                onClick = { onThemeChange(AppThemeMode.SYSTEM) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ThemeOptionButton(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .heightIn(min = AppThemeTokens.Control.TouchTarget)
            .minimumInteractiveComponentSize()
            .clip(AppThemeTokens.Shape.Medium)
            .background(bg)
            .border(
                width = 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent,
                shape = AppThemeTokens.Shape.Medium
            )
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = tint
            )
        }
    }
}

@Composable
private fun DomainSelectorCard(
    selectedDomain: String,
    domains: List<String>,
    onDomainSelected: (String) -> Unit
) {
    val cardShape = AppThemeTokens.Shape.ExtraLarge

    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = AppThemeTokens.Elevation.Level1),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = AppThemeTokens.Control.Stroke,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = cardShape
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .padding(AppThemeTokens.Spacing.SpaceMD)
        ) {
            domains.forEach { domain ->
                val isSelected = domain == selectedDomain

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = AppThemeTokens.Control.TouchTarget)
                        .minimumInteractiveComponentSize()
                        .clip(AppThemeTokens.Shape.Small)
                        .selectable(
                            selected = isSelected,
                            role = Role.RadioButton,
                            onClick = { onDomainSelected(domain) }
                        )
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = domain,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val cardShape = AppThemeTokens.Shape.Large

    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = AppThemeTokens.Elevation.Level1),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = AppThemeTokens.Control.Stroke,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = cardShape
            )
            .clip(cardShape)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppThemeTokens.Spacing.SpaceMD),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "DesignSystemSettingsView - Light", showBackground = true)
@Composable
private fun SettingsViewLightPreview() {
    LifeMaxxingTheme(darkTheme = false) {
        DesignSystemSettingsView(
            currentThemeMode = AppThemeMode.LIGHT,
            onThemeModeChange = {},
            selectedDomain = "All",
            domains = listOf("All", "Career", "Health", "Finance", "Personal"),
            onDomainSelected = {},
            datasetsCount = 3,
            onManageDatasetsClick = {},
            onImportDataClick = {},
            onExportDataClick = {}
        )
    }
}

@Preview(name = "DesignSystemSettingsView - Dark", showBackground = true)
@Composable
private fun SettingsViewDarkPreview() {
    LifeMaxxingTheme(darkTheme = true) {
        DesignSystemSettingsView(
            currentThemeMode = AppThemeMode.DARK,
            onThemeModeChange = {},
            selectedDomain = "Health",
            domains = listOf("All", "Career", "Health", "Finance", "Personal"),
            onDomainSelected = {},
            datasetsCount = 3,
            onManageDatasetsClick = {},
            onImportDataClick = {},
            onExportDataClick = {}
        )
    }
}
