package com.example.ui.screens

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppIconCache
import com.example.model.AccentTheme
import com.example.model.AppItem
import com.example.model.BackdropMode
import com.example.model.IconShapeMode
import com.example.ui.LauncherUiState
import com.example.ui.components.AppIconGraphic

@Composable
fun LauncherSettingsScreen(
    uiState: LauncherUiState,
    iconCache: AppIconCache,
    onClose: () -> Unit,
    onRequestDefaultHome: () -> Unit,
    onOpenSystemHomeSettings: () -> Unit,
    onSelectBackdrop: (BackdropMode) -> Unit,
    onSelectAccent: (AccentTheme) -> Unit,
    onSelectIconShape: (IconShapeMode) -> Unit,
    onSetGridColumns: (Int) -> Unit,
    onSetDrawerAsList: (Boolean) -> Unit,
    onSetUse24HourClock: (Boolean) -> Unit,
    onSetShowHomeLabels: (Boolean) -> Unit,
    onSetShowSearchBar: (Boolean) -> Unit,
    onSetShowBatteryChip: (Boolean) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onUnhideApp: (AppItem) -> Unit,
    onOpenCreateFolder: () -> Unit,
    onResetLayout: () -> Unit
) {
    BackHandler { onClose() }

    var showResetConfirm by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }

                // Default Launcher Card
                item {
                    SettingsSectionCard(title = "System Role") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (uiState.isDefaultHome) Icons.Rounded.CheckCircle else Icons.Outlined.Home,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.default_launcher_title),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = stringResource(
                                        if (uiState.isDefaultHome) R.string.default_launcher_active
                                        else R.string.default_launcher_inactive
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (!uiState.isDefaultHome) {
                                Button(
                                    onClick = onRequestDefaultHome,
                                    modifier = Modifier.testTag("settings_set_default_button")
                                ) {
                                    Text(stringResource(R.string.set_default_action))
                                }
                            }
                            OutlinedButton(onClick = onOpenSystemHomeSettings) {
                                Text(stringResource(R.string.manage_default_action))
                            }
                        }
                    }
                }

                // Appearance & Theme
                item {
                    SettingsSectionCard(title = "Appearance & Backdrop") {
                        ToggleRow(
                            title = "Dark Studio Theme",
                            subtitle = "Obsidian contrast or light glass palette",
                            checked = uiState.settings.darkTheme,
                            onCheckedChange = onSetDarkTheme
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                        Text(
                            text = "Home Backdrop",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(BackdropMode.entries) { mode ->
                                FilterChip(
                                    selected = uiState.settings.backdropMode == mode,
                                    onClick = { onSelectBackdrop(mode) },
                                    label = { Text(mode.title) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Accent Palette",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AccentTheme.entries) { accent ->
                                FilterChip(
                                    selected = uiState.settings.accentTheme == accent,
                                    onClick = { onSelectAccent(accent) },
                                    label = { Text(accent.title) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Icon Geometry",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconShapeMode.entries.forEach { shape ->
                                FilterChip(
                                    selected = uiState.settings.iconShape == shape,
                                    onClick = { onSelectIconShape(shape) },
                                    label = { Text(shape.title) }
                                )
                            }
                        }
                    }
                }

                // Home & Drawer Layout
                item {
                    SettingsSectionCard(title = "Home & App Drawer") {
                        Text(
                            text = "Grid Columns",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(4, 5).forEach { cols ->
                                FilterChip(
                                    selected = uiState.settings.gridColumns == cols,
                                    onClick = { onSetGridColumns(cols) },
                                    label = { Text("$cols Columns") }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        ToggleRow(
                            title = "Alphabetical List Drawer",
                            subtitle = "Show apps in a compact vertical list instead of grid",
                            checked = uiState.settings.drawerAsList,
                            onCheckedChange = onSetDrawerAsList
                        )
                        ToggleRow(
                            title = "24-Hour Clock",
                            subtitle = "Display home time in 24h format",
                            checked = uiState.settings.use24HourClock,
                            onCheckedChange = onSetUse24HourClock
                        )
                        ToggleRow(
                            title = "Show Home App Labels",
                            subtitle = "Display app titles under pinned icons",
                            checked = uiState.settings.showHomeLabels,
                            onCheckedChange = onSetShowHomeLabels
                        )
                        ToggleRow(
                            title = "Show Quick Search Bar",
                            subtitle = "Display search pill above the home dock",
                            checked = uiState.settings.showSearchBar,
                            onCheckedChange = onSetShowSearchBar
                        )
                        ToggleRow(
                            title = "Show Battery Indicator",
                            subtitle = "Display live battery badge in home top bar",
                            checked = uiState.settings.showBatteryChip,
                            onCheckedChange = onSetShowBatteryChip
                        )
                    }
                }

                // Hidden Apps
                item {
                    SettingsSectionCard(title = "${stringResource(R.string.hidden_apps_title)} (${uiState.hiddenApps.size})") {
                        if (uiState.hiddenApps.isEmpty()) {
                            Text(
                                text = stringResource(R.string.no_hidden_apps),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                uiState.hiddenApps.forEach { app ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        AppIconGraphic(
                                            app = app,
                                            iconCache = iconCache,
                                            iconShape = uiState.settings.iconShape,
                                            size = 38.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = app.displayName,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(onClick = { onUnhideApp(app) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Visibility,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Unhide")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Workspace Actions & Version
                item {
                    SettingsSectionCard(title = "Workspace & About") {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onOpenCreateFolder,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.CreateNewFolder, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("New Folder")
                            }
                            OutlinedButton(
                                onClick = { showResetConfirm = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reset")
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "ML Launcher 1.0 (v1.0.0)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Built with Jetpack Compose & Material 3. Local-first privacy: no tracking, zero ads, instant app launch.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(stringResource(R.string.reset_layout)) },
            text = { Text("This will restore the default Home pinned apps and Dock, and remove Home folders. Installed apps are untouched.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetLayout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
