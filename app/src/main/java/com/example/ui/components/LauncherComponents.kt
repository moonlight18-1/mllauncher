package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Launch
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AppIconCache
import com.example.model.AppItem
import com.example.model.BackdropMode
import com.example.model.IconShapeMode
import com.example.ui.ResolvedFolder

@Composable
fun iconShapeFor(mode: IconShapeMode): Shape = when (mode) {
    IconShapeMode.SQUIRCLE -> RoundedCornerShape(18.dp)
    IconShapeMode.CIRCLE -> CircleShape
    IconShapeMode.ROUNDED -> RoundedCornerShape(12.dp)
}

@Composable
fun LauncherBackdrop(
    mode: BackdropMode,
    darkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (mode) {
            BackdropMode.AURORA -> {
                Image(
                    painter = painterResource(id = R.drawable.img_ml_aurora_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = if (darkTheme) {
                                    listOf(
                                        Color(0x66070B12),
                                        Color(0x22070B12),
                                        Color(0x99070B12)
                                    )
                                } else {
                                    listOf(
                                        Color(0xCCEEF2FF),
                                        Color(0x99E2E8F0),
                                        Color(0xCCE0F2FE)
                                    )
                                }
                            )
                        )
                )
            }
            BackdropMode.OBSIDIAN -> {
                val colors = if (darkTheme) {
                    listOf(Color(0xFF05070C), Color(0xFF0B1323), Color(0xFF060911))
                } else {
                    listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0), Color(0xFFF1F5F9))
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(colors))
                )
            }
            BackdropMode.MIDNIGHT_GOLD -> {
                val colors = if (darkTheme) {
                    listOf(Color(0xFF0E0B14), Color(0xFF191426), Color(0xFF1B1510))
                } else {
                    listOf(Color(0xFFFEF9EF), Color(0xFFFDE8D7), Color(0xFFF8FAFC))
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(colors))
                )
            }
            BackdropMode.SYSTEM_WALLPAPER -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (darkTheme) Color(0x40000000) else Color(0x20FFFFFF)
                        )
                )
            }
        }
    }
}

@Composable
fun AppIconGraphic(
    app: AppItem,
    iconCache: AppIconCache,
    iconShape: IconShapeMode,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    val animatedSize by animateDpAsState(targetValue = size, label = "iconSize")
    var bitmap by remember(app.componentKey) {
        mutableStateOf<ImageBitmap?>(iconCache.getCached(app.componentKey))
    }

    LaunchedEffect(app.componentKey) {
        if (bitmap == null) {
            bitmap = iconCache.loadIcon(app.packageName, app.activityName)
        }
    }

    val shape = iconShapeFor(iconShape)
    Surface(
        modifier = modifier.size(animatedSize),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = app.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
            )
        } else {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = app.displayName,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(animatedSize * 0.52f)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppGridTile(
    app: AppItem,
    iconCache: AppIconCache,
    iconShape: IconShapeMode,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 54.dp
) {
    val haptics = LocalHapticFeedback.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            )
            .padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        AppIconGraphic(
            app = app,
            iconCache = iconCache,
            iconShape = iconShape,
            size = iconSize
        )
        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderTile(
    folder: ResolvedFolder,
    iconCache: AppIconCache,
    iconShape: IconShapeMode,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 54.dp
) {
    val haptics = LocalHapticFeedback.current
    val shape = iconShapeFor(iconShape)
    val animatedSize by animateDpAsState(targetValue = iconSize, label = "folderSize")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            )
            .padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier.size(animatedSize),
            shape = shape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
        ) {
            val previewApps = folder.apps.take(4)
            if (previewApps.isEmpty()) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = folder.name,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(7.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        previewApps.getOrNull(0)?.let { app ->
                            AppIconGraphic(
                                app = app,
                                iconCache = iconCache,
                                iconShape = IconShapeMode.ROUNDED,
                                size = 18.dp,
                                modifier = Modifier.weight(1f)
                            )
                        } ?: Spacer(modifier = Modifier.weight(1f))
                        previewApps.getOrNull(1)?.let { app ->
                            AppIconGraphic(
                                app = app,
                                iconCache = iconCache,
                                iconShape = IconShapeMode.ROUNDED,
                                size = 18.dp,
                                modifier = Modifier.weight(1f)
                            )
                        } ?: Spacer(modifier = Modifier.weight(1f))
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        previewApps.getOrNull(2)?.let { app ->
                            AppIconGraphic(
                                app = app,
                                iconCache = iconCache,
                                iconShape = IconShapeMode.ROUNDED,
                                size = 18.dp,
                                modifier = Modifier.weight(1f)
                            )
                        } ?: Spacer(modifier = Modifier.weight(1f))
                        previewApps.getOrNull(3)?.let { app ->
                            AppIconGraphic(
                                app = app,
                                iconCache = iconCache,
                                iconShape = IconShapeMode.ROUNDED,
                                size = 18.dp,
                                modifier = Modifier.weight(1f)
                            )
                        } ?: Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = folder.name,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContextMenuSheet(
    app: AppItem,
    iconCache: AppIconCache,
    iconShape: IconShapeMode,
    isPinnedHome: Boolean,
    isPinnedDock: Boolean,
    isHidden: Boolean,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onToggleHome: () -> Unit,
    onMoveEarlier: () -> Unit,
    onMoveLater: () -> Unit,
    onToggleDock: () -> Unit,
    onAddToFolder: () -> Unit,
    onRename: () -> Unit,
    onToggleHide: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                AppIconGraphic(
                    app = app,
                    iconCache = iconCache,
                    iconShape = iconShape,
                    size = 48.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onOpen,
                    modifier = Modifier.testTag("sheet_open_app_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Launch,
                        contentDescription = stringResource(R.string.action_open),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            SheetActionRow(
                icon = if (isPinnedHome) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                label = stringResource(if (isPinnedHome) R.string.action_unpin_home else R.string.action_pin_home),
                onClick = onToggleHome,
                testTag = "action_toggle_home"
            )
            if (isPinnedHome) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    OutlinedButton(
                        onClick = onMoveEarlier,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_move_earlier),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onMoveLater,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.action_move_later),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
            SheetActionRow(
                icon = if (isPinnedDock) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                label = stringResource(if (isPinnedDock) R.string.action_unpin_dock else R.string.action_pin_dock),
                onClick = onToggleDock,
                testTag = "action_toggle_dock"
            )
            SheetActionRow(
                icon = Icons.Outlined.CreateNewFolder,
                label = stringResource(R.string.action_add_to_folder),
                onClick = onAddToFolder,
                testTag = "action_add_folder"
            )
            SheetActionRow(
                icon = Icons.Outlined.DriveFileRenameOutline,
                label = stringResource(R.string.action_rename),
                onClick = onRename,
                testTag = "action_rename_app"
            )
            SheetActionRow(
                icon = Icons.Outlined.VisibilityOff,
                label = stringResource(if (isHidden) R.string.action_unhide else R.string.action_hide),
                onClick = onToggleHide,
                testTag = "action_hide_app"
            )
            SheetActionRow(
                icon = Icons.Outlined.Info,
                label = stringResource(R.string.action_app_info),
                onClick = onAppInfo,
                testTag = "action_app_info"
            )
            SheetActionRow(
                icon = Icons.Outlined.Delete,
                label = stringResource(R.string.action_uninstall),
                tint = MaterialTheme.colorScheme.error,
                onClick = onUninstall,
                testTag = "action_uninstall_app"
            )
        }
    }
}

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = tint,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun FolderOverlayDialog(
    folder: ResolvedFolder,
    iconCache: AppIconCache,
    iconShape: IconShapeMode,
    onDismiss: () -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onRemoveApp: (AppItem) -> Unit,
    onRenameFolder: (String) -> Unit,
    onDeleteFolder: () -> Unit
) {
    var editingName by remember(folder.id) { mutableStateOf(false) }
    var nameInput by remember(folder.id, folder.name) { mutableStateOf(folder.name) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (editingName) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = {
                            onRenameFolder(nameInput)
                            editingName = false
                        }) {
                            Text(stringResource(R.string.save))
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = folder.name,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { editingName = true }
                        )
                        IconButton(onClick = onDeleteFolder) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.delete),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cancel)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (folder.apps.isEmpty()) {
                    Text(
                        text = stringResource(R.string.folder_empty_tip),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(240.dp)
                    ) {
                        items(folder.apps, key = { it.componentKey }) { app ->
                            AppGridTile(
                                app = app,
                                iconCache = iconCache,
                                iconShape = iconShape,
                                showLabel = true,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onRemoveApp(app) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.folder_remove_tip),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun RenameAppDialog(
    app: AppItem,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember(app.componentKey) { mutableStateOf(app.displayName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_rename)) },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.app_label_hint)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = { onSave("") }) {
                    Text(stringResource(R.string.restore_original_label, app.label))
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(text) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
fun AddToFolderDialog(
    app: AppItem,
    folders: List<ResolvedFolder>,
    onDismiss: () -> Unit,
    onSelectFolder: (ResolvedFolder) -> Unit,
    onCreateNewFolder: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_to_folder_title, app.displayName)) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (folders.isEmpty()) {
                    Text(
                        text = stringResource(R.string.no_folders_yet),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(modifier = Modifier.height(180.dp)) {
                        items(folders, key = { it.id }) { folder ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectFolder(folder) }
                                    .padding(horizontal = 10.dp, vertical = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Folder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = folder.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${folder.apps.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onCreateNewFolder,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.CreateNewFolder, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.create_folder_title))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
fun CreateFolderDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var folderName by remember { mutableStateOf("") }
    val defaultFolder = stringResource(R.string.folder_label)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.create_folder_title)) },
        text = {
            OutlinedTextField(
                value = folderName,
                onValueChange = { folderName = it },
                singleLine = true,
                placeholder = { Text(stringResource(R.string.folder_name_hint)) },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onCreate(folderName.ifBlank { defaultFolder }) }
            ) {
                Text(stringResource(R.string.create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
