package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.Language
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
import com.example.model.AppLanguage
import com.example.model.BackdropMode
import com.example.model.DoubleTapAction
import com.example.model.IconShapeMode
import com.example.model.IconSizeMode
import com.example.model.SwipeDownAction
import com.example.ui.LauncherUiState
import com.example.ui.components.AppIconGraphic

@Composable
fun LauncherSettingsScreen(
    uiState: LauncherUiState,
    iconCache: AppIconCache,
    onClose: () -> Unit,
    onRequestDefaultHome: () -> Unit,
    onOpenSystemHomeSettings: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectBackdrop: (BackdropMode) -> Unit,
    onSelectAccent: (AccentTheme) -> Unit,
    onSelectIconShape: (IconShapeMode) -> Unit,
    onSelectIconSize: (IconSizeMode) -> Unit,
    onSetGridColumns: (Int) -> Unit,
    onSetDrawerAsList: (Boolean) -> Unit,
    onSetUse24HourClock: (Boolean) -> Unit,
    onSetShowHomeLabels: (Boolean) -> Unit,
    onSetShowSearchBar: (Boolean) -> Unit,
    onSetShowBatteryChip: (Boolean) -> Unit,
    onSetShowGreeting: (Boolean) -> Unit,
    onSelectSwipeDownAction: (SwipeDownAction) -> Unit,
    onSelectDoubleTapAction: (DoubleTapAction) -> Unit,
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
                                contentDescription = stringResource(R.string.home_label)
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
                    SettingsSectionCard(title = stringResource(R.string.section_system_role)) {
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

                // Multi-Language Switcher (7 Languages)
                item {
                    SettingsSectionCard(title = stringResource(R.string.section_language)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.language_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AppLanguage.entries) { lang ->
                                val label = if (lang == AppLanguage.SYSTEM) {
                                    stringResource(R.string.lang_system)
                                } else {
                                    lang.nativeLabel
                                }
                                FilterChip(
                                    selected = uiState.settings.language == lang,
                                    onClick = { onSelectLanguage(lang) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("language_chip_${lang.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                // Appearance & Theme
                item {
                    SettingsSectionCard(title = stringResource(R.string.section_appearance)) {
                        ToggleRow(
                            title = stringResource(R.string.dark_theme_title),
                            subtitle = stringResource(R.string.dark_theme_sub),
                            checked = uiState.settings.darkTheme,
                            onCheckedChange = onSetDarkTheme
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                        Text(
                            text = stringResource(R.string.backdrop_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(BackdropMode.entries) { mode ->
                                FilterChip(
                                    selected = uiState.settings.backdropMode == mode,
                                    onClick = { onSelectBackdrop(mode) },
                                    label = { Text(stringResource(mode.labelRes)) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.accent_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AccentTheme.entries) { accent ->
                                FilterChip(
                                    selected = uiState.settings.accentTheme == accent,
                                    onClick = { onSelectAccent(accent) },
                                    label = { Text(stringResource(accent.labelRes)) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.icon_shape_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconShapeMode.entries.forEach { shape ->
                                FilterChip(
                                    selected = uiState.settings.iconShape == shape,
                                    onClick = { onSelectIconShape(shape) },
                                    label = { Text(stringResource(shape.labelRes)) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.icon_size_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconSizeMode.entries.forEach { sizeMode ->
                                FilterChip(
                                    selected = uiState.settings.iconSize == sizeMode,
                                    onClick = { onSelectIconSize(sizeMode) },
                                    label = { Text(stringResource(sizeMode.labelRes)) }
                                )
                            }
                        }
                    }
                }

                // Home & Drawer Layout
                item {
                    SettingsSectionCard(title = stringResource(R.string.section_layout)) {
                        Text(
                            text = stringResource(R.string.grid_columns_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(4, 5).forEach { cols ->
                                FilterChip(
                                    selected = uiState.settings.gridColumns == cols,
                                    onClick = { onSetGridColumns(cols) },
                                    label = { Text(stringResource(R.string.columns_format, cols)) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        ToggleRow(
                            title = stringResource(R.string.drawer_list_title),
                            subtitle = stringResource(R.string.drawer_list_sub),
                            checked = uiState.settings.drawerAsList,
                            onCheckedChange = onSetDrawerAsList
                        )
                        ToggleRow(
                            title = stringResource(R.string.clock_24h_title),
                            subtitle = stringResource(R.string.clock_24h_sub),
                            checked = uiState.settings.use24HourClock,
                            onCheckedChange = onSetUse24HourClock
                        )
                        ToggleRow(
                            title = stringResource(R.string.show_greeting_title),
                            subtitle = stringResource(R.string.show_greeting_sub),
                            checked = uiState.settings.showGreeting,
                            onCheckedChange = onSetShowGreeting
                        )
                        ToggleRow(
                            title = stringResource(R.string.show_labels_title),
                            subtitle = stringResource(R.string.show_labels_sub),
                            checked = uiState.settings.showHomeLabels,
                            onCheckedChange = onSetShowHomeLabels
                        )
                        ToggleRow(
                            title = stringResource(R.string.show_search_title),
                            subtitle = stringResource(R.string.show_search_sub),
                            checked = uiState.settings.showSearchBar,
                            onCheckedChange = onSetShowSearchBar
                        )
                        ToggleRow(
                            title = stringResource(R.string.show_battery_title),
                            subtitle = stringResource(R.string.show_battery_sub),
                            checked = uiState.settings.showBatteryChip,
                            onCheckedChange = onSetShowBatteryChip
                        )
                    }
                }

                // Gestures
                item {
                    SettingsSectionCard(title = stringResource(R.string.section_gestures)) {
                        Text(
                            text = stringResource(R.string.swipe_down_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SwipeDownAction.entries) { action ->
                                FilterChip(
                                    selected = uiState.settings.swipeDownAction == action,
                                    onClick = { onSelectSwipeDownAction(action) },
                                    label = { Text(stringResource(action.labelRes)) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.double_tap_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(DoubleTapAction.entries) { action ->
                                FilterChip(
                                    selected = uiState.settings.doubleTapAction == action,
                                    onClick = { onSelectDoubleTapAction(action) },
                                    label = { Text(stringResource(action.labelRes)) }
                                )
                            }
                        }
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
                                            Text(stringResource(R.string.unhide))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Workspace Actions & Version
                item {
                    SettingsSectionCard(title = stringResource(R.string.section_about)) {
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
                                Text(stringResource(R.string.new_folder_button))
                            }
                            OutlinedButton(
                                onClick = { showResetConfirm = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.reset))
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.about_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(R.string.about_desc),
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
            text = { Text(stringResource(R.string.reset_layout_desc)) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetLayout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.reset))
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
