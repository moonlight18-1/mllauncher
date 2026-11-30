package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppIconCache
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.model.DrawerFilter
import com.example.ui.LauncherUiState
import com.example.ui.components.AppGridTile
import com.example.ui.components.AppIconGraphic
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawerScreen(
    uiState: LauncherUiState,
    iconCache: AppIconCache,
    onClose: () -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onLongPressApp: (AppItem) -> Unit,
    onUpdateQuery: (String) -> Unit,
    onSelectFilter: (DrawerFilter) -> Unit,
    onToggleDrawerLayout: (Boolean) -> Unit,
    onOpenSettings: () -> Unit
) {
    BackHandler { onClose() }

    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val gridState = rememberLazyGridState()
    val listState = rememberLazyListState()

    val baseList = remember(
        uiState.visibleApps,
        uiState.homeKeys,
        uiState.dockKeys,
        uiState.recentApps,
        uiState.drawerFilter,
        uiState.drawerQuery
    ) {
        val filteredByTab = when (uiState.drawerFilter) {
            DrawerFilter.ALL -> uiState.visibleApps
            DrawerFilter.PINNED -> uiState.visibleApps.filter {
                it.componentKey in uiState.homeKeys || it.componentKey in uiState.dockKeys
            }
            DrawerFilter.RECENT -> uiState.recentApps
            DrawerFilter.GAMES -> uiState.visibleApps.filter { it.category == AppCategory.GAMES }
            DrawerFilter.SOCIAL -> uiState.visibleApps.filter { it.category == AppCategory.SOCIAL }
            DrawerFilter.MEDIA -> uiState.visibleApps.filter { it.category == AppCategory.MEDIA }
            DrawerFilter.TOOLS -> uiState.visibleApps.filter { it.category == AppCategory.TOOLS }
        }
        val query = uiState.drawerQuery.trim()
        if (query.isEmpty()) {
            filteredByTab
        } else {
            filteredByTab.filter {
                it.displayName.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
            }
        }
    }

    val availableLetters = remember(baseList) {
        baseList.map { it.indexChar }.distinct().sortedWith { a, b ->
            when {
                a == '#' && b != '#' -> -1
                b == '#' && a != '#' -> 1
                else -> a.compareTo(b)
            }
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.90f),
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                // Header Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("drawer_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.home_label)
                        )
                    }
                    Text(
                        text = stringResource(R.string.all_apps_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { onToggleDrawerLayout(!uiState.settings.drawerAsList) },
                        modifier = Modifier.testTag("drawer_layout_toggle")
                    ) {
                        Icon(
                            imageVector = if (uiState.settings.drawerAsList) {
                                Icons.Rounded.GridView
                            } else {
                                Icons.AutoMirrored.Rounded.ViewList
                            },
                            contentDescription = stringResource(R.string.drawer_list_title)
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("drawer_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.settings_title)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Search Box
                OutlinedTextField(
                    value = uiState.drawerQuery,
                    onValueChange = onUpdateQuery,
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.filter_apps_hint, uiState.visibleApps.size)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (uiState.drawerQuery.isNotEmpty()) {
                            IconButton(onClick = { onUpdateQuery("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.cancel))
                            }
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("drawer_search_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Smart Category & Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(DrawerFilter.entries) { filter ->
                        FilterChip(
                            selected = uiState.drawerFilter == filter,
                            onClick = { onSelectFilter(filter) },
                            label = { Text(stringResource(filter.labelRes)) },
                            modifier = Modifier.testTag("drawer_filter_${filter.name.lowercase()}")
                        )
                    }
                }

                // Recently Used Strip
                if (uiState.drawerFilter == DrawerFilter.ALL &&
                    uiState.drawerQuery.isBlank() &&
                    uiState.recentApps.isNotEmpty()
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.recent_section),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(
                            items = uiState.recentApps.take(6),
                            key = { "recent_${it.componentKey}" },
                            contentType = { "recent_app" }
                        ) { app ->
                            AppGridTile(
                                app = app,
                                iconCache = iconCache,
                                iconShape = uiState.settings.iconShape,
                                showLabel = true,
                                iconSize = 48.dp,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onLongPressApp(app) },
                                modifier = Modifier.width(68.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Apps Area + A-Z Quick Index
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        if (baseList.isEmpty()) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = stringResource(R.string.no_search_results),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else if (uiState.settings.drawerAsList) {
                            LazyColumn(
                                state = listState,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                contentPadding = PaddingValues(bottom = 18.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(
                                    items = baseList,
                                    key = { "list_${it.componentKey}" },
                                    contentType = { "list_app" }
                                ) { app ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .combinedClickable(
                                                onClick = { onLaunchApp(app) },
                                                onLongClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    onLongPressApp(app)
                                                }
                                            )
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        AppIconGraphic(
                                            app = app,
                                            iconCache = iconCache,
                                            iconShape = uiState.settings.iconShape,
                                            size = 44.dp
                                        )
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = app.displayName,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = app.packageName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                state = gridState,
                                columns = GridCells.Fixed(uiState.settings.gridColumns),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(bottom = 18.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(
                                    items = baseList,
                                    key = { "grid_${it.componentKey}" },
                                    contentType = { "grid_app" }
                                ) { app ->
                                    AppGridTile(
                                        app = app,
                                        iconCache = iconCache,
                                        iconShape = uiState.settings.iconShape,
                                        showLabel = true,
                                        onClick = { onLaunchApp(app) },
                                        onLongClick = { onLongPressApp(app) }
                                    )
                                }
                            }
                        }
                    }

                    // A-Z Fast Scroller Rail
                    if (availableLetters.size > 3 && uiState.drawerFilter == DrawerFilter.ALL) {
                        AlphabetIndexRail(
                            letters = availableLetters,
                            onSelectLetter = { ch ->
                                val idx = baseList.indexOfFirst { it.indexChar == ch }
                                if (idx >= 0) {
                                    scope.launch {
                                        if (uiState.settings.drawerAsList) {
                                            listState.scrollToItem(idx)
                                        } else {
                                            gridState.scrollToItem(idx)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(start = 4.dp, top = 6.dp, bottom = 18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlphabetIndexRail(
    letters: List<Char>,
    onSelectLetter: (Char) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = modifier.width(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 6.dp)
                .pointerInput(letters) {
                    detectVerticalDragGestures { change, _ ->
                        change.consume()
                        val fraction = (change.position.y / size.height.toFloat()).coerceIn(0f, 0.999f)
                        val index = (fraction * letters.size).toInt().coerceIn(0, letters.lastIndex)
                        onSelectLetter(letters[index])
                    }
                }
        ) {
            letters.forEach { letter ->
                Text(
                    text = letter.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onSelectLetter(letter) }
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}
