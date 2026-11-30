package com.example

import android.app.LocaleManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.LauncherOverlay
import com.example.ui.LauncherViewModel
import com.example.ui.components.AddToFolderDialog
import com.example.ui.components.AppContextMenuSheet
import com.example.ui.components.CreateFolderDialog
import com.example.ui.components.FolderOverlayDialog
import com.example.ui.components.LauncherBackdrop
import com.example.ui.components.RenameAppDialog
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.HomeWorkspaceScreen
import com.example.ui.screens.LauncherSettingsScreen
import com.example.ui.screens.SearchOverlayScreen
import com.example.ui.theme.MLLauncherTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val baseContext = LocalContext.current
            val baseConfig = LocalConfiguration.current

            LaunchedEffect(uiState.settings.darkTheme) {
                val style = if (uiState.settings.darkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            val localizedPair = remember(uiState.settings.language, baseConfig) {
                buildLocalizedContext(baseContext, baseConfig, uiState.settings.language)
            }

            CompositionLocalProvider(
                LocalContext provides localizedPair.first,
                LocalConfiguration provides localizedPair.second
            ) {
                MLLauncherTheme(
                    darkTheme = uiState.settings.darkTheme,
                    accentTheme = uiState.settings.accentTheme
                ) {
                    MLLauncherRoot(
                        viewModel = viewModel,
                        onSyncSystemLocale = { lang -> syncAndroid13AppLocale(lang) }
                    )
                }
            }
        }
    }

    private fun buildLocalizedContext(
        baseContext: Context,
        baseConfig: Configuration,
        language: AppLanguage
    ): Pair<Context, Configuration> {
        if (language == AppLanguage.SYSTEM) {
            return baseContext to baseConfig
        }
        val targetLocale = language.toLocale()
        Locale.setDefault(targetLocale)
        val newConfig = Configuration(baseConfig).apply {
            setLocale(targetLocale)
            setLayoutDirection(targetLocale)
        }
        val localizedContext = baseContext.createConfigurationContext(newConfig)
        return localizedContext to newConfig
    }

    private fun syncAndroid13AppLocale(language: AppLanguage) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                val localeManager = getSystemService(LocaleManager::class.java)
                localeManager?.applicationLocales = if (language == AppLanguage.SYSTEM) {
                    LocaleList.getEmptyLocaleList()
                } else {
                    LocaleList.forLanguageTags(language.code)
                }
            } catch (_: Exception) {
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemStatus()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.setOverlay(LauncherOverlay.HOME)
            viewModel.closeFolder()
            viewModel.dismissAppMenu()
        }
    }
}

@Composable
private fun MLLauncherRoot(
    viewModel: LauncherViewModel,
    onSyncSystemLocale: (AppLanguage) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemStatus()
    }

    val requestDefaultHome: () -> Unit = {
        try {
            roleLauncher.launch(viewModel.createDefaultHomeIntent())
        } catch (_: Exception) {
            viewModel.openSystemSettings(Settings.ACTION_HOME_SETTINGS)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LauncherBackdrop(
            mode = uiState.settings.backdropMode,
            darkTheme = uiState.settings.darkTheme
        )

        HomeWorkspaceScreen(
            uiState = uiState,
            iconCache = viewModel.iconCache,
            onLaunchApp = viewModel::launchApp,
            onLongPressApp = viewModel::openAppMenu,
            onOpenFolder = { folder -> viewModel.openFolder(folder.id) },
            onOpenCreateFolder = { viewModel.openCreateFolderDialog() },
            onOpenDrawer = { viewModel.setOverlay(LauncherOverlay.DRAWER) },
            onOpenSearch = { viewModel.setOverlay(LauncherOverlay.SEARCH) },
            onOpenSettings = { viewModel.setOverlay(LauncherOverlay.SETTINGS) },
            onSwipeDownHome = viewModel::handleSwipeDownGesture,
            onDoubleTapHome = viewModel::handleDoubleTapGesture,
            onOpenClock = viewModel::openClock,
            onOpenCalendar = viewModel::openCalendar,
            onRequestDefaultHome = requestDefaultHome,
            onToggleTorch = viewModel::toggleTorch,
            onOpenSystemSettings = viewModel::openSystemSettings,
            onUpdateQuickNote = viewModel::updateQuickNote,
            onSelectFocusPreset = viewModel::selectFocusPreset,
            onToggleFocusTimer = viewModel::toggleFocusTimer,
            onResetFocusTimer = viewModel::resetFocusTimer
        )

        AnimatedVisibility(
            visible = uiState.overlay == LauncherOverlay.DRAWER,
            enter = fadeIn() + slideInVertically(
                animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f),
                initialOffsetY = { it / 4 }
            ),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 4 })
        ) {
            AppDrawerScreen(
                uiState = uiState,
                iconCache = viewModel.iconCache,
                onClose = { viewModel.setOverlay(LauncherOverlay.HOME) },
                onLaunchApp = viewModel::launchApp,
                onLongPressApp = viewModel::openAppMenu,
                onUpdateQuery = viewModel::updateDrawerQuery,
                onSelectFilter = viewModel::updateDrawerFilter,
                onToggleDrawerLayout = viewModel::setDrawerAsList,
                onOpenSettings = { viewModel.setOverlay(LauncherOverlay.SETTINGS) }
            )
        }

        AnimatedVisibility(
            visible = uiState.overlay == LauncherOverlay.SEARCH,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 8 }),
            exit = fadeOut()
        ) {
            SearchOverlayScreen(
                uiState = uiState,
                iconCache = viewModel.iconCache,
                onClose = { viewModel.setOverlay(LauncherOverlay.HOME) },
                onUpdateQuery = viewModel::updateSearchQuery,
                onLaunchApp = viewModel::launchApp,
                onLongPressApp = viewModel::openAppMenu,
                onSearchWeb = viewModel::searchWeb
            )
        }

        AnimatedVisibility(
            visible = uiState.overlay == LauncherOverlay.SETTINGS,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 6 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 6 })
        ) {
            LauncherSettingsScreen(
                uiState = uiState,
                iconCache = viewModel.iconCache,
                onClose = { viewModel.setOverlay(LauncherOverlay.HOME) },
                onRequestDefaultHome = requestDefaultHome,
                onOpenSystemHomeSettings = {
                    viewModel.openSystemSettings(Settings.ACTION_HOME_SETTINGS)
                },
                onSelectLanguage = { lang ->
                    viewModel.setLanguage(lang)
                    onSyncSystemLocale(lang)
                },
                onSelectBackdrop = viewModel::setBackdropMode,
                onSelectAccent = viewModel::setAccentTheme,
                onSelectIconShape = viewModel::setIconShape,
                onSelectIconSize = viewModel::setIconSize,
                onSetGridColumns = viewModel::setGridColumns,
                onSetDrawerAsList = viewModel::setDrawerAsList,
                onSetUse24HourClock = viewModel::setUse24HourClock,
                onSetShowHomeLabels = viewModel::setShowHomeLabels,
                onSetShowSearchBar = viewModel::setShowSearchBar,
                onSetShowBatteryChip = viewModel::setShowBatteryChip,
                onSetShowGreeting = viewModel::setShowGreeting,
                onSelectSwipeDownAction = viewModel::setSwipeDownAction,
                onSelectDoubleTapAction = viewModel::setDoubleTapAction,
                onSetDarkTheme = viewModel::setDarkTheme,
                onUnhideApp = viewModel::toggleHideApp,
                onOpenCreateFolder = { viewModel.openCreateFolderDialog() },
                onResetLayout = viewModel::resetHomeLayout
            )
        }

        // Folder Modal
        val openedFolder = uiState.openedFolderId?.let { id ->
            uiState.folders.firstOrNull { it.id == id }
        }
        if (openedFolder != null) {
            FolderOverlayDialog(
                folder = openedFolder,
                iconCache = viewModel.iconCache,
                iconShape = uiState.settings.iconShape,
                onDismiss = viewModel::closeFolder,
                onLaunchApp = viewModel::launchApp,
                onRemoveApp = { app -> viewModel.removeAppFromFolder(openedFolder.id, app) },
                onRenameFolder = { newName -> viewModel.renameFolder(openedFolder.id, newName) },
                onDeleteFolder = { viewModel.deleteFolder(openedFolder.id) }
            )
        }

        // Long-press App Context Sheet
        uiState.activeMenuApp?.let { app ->
            AppContextMenuSheet(
                app = app,
                iconCache = viewModel.iconCache,
                iconShape = uiState.settings.iconShape,
                isPinnedHome = app.componentKey in uiState.homeKeys,
                isPinnedDock = app.componentKey in uiState.dockKeys,
                isHidden = app.componentKey in uiState.hiddenKeys,
                onDismiss = viewModel::dismissAppMenu,
                onOpen = { viewModel.launchApp(app) },
                onToggleHome = { viewModel.toggleHomePin(app) },
                onMoveEarlier = { viewModel.moveHomeApp(app, -1) },
                onMoveLater = { viewModel.moveHomeApp(app, 1) },
                onToggleDock = { viewModel.toggleDockPin(app) },
                onAddToFolder = { viewModel.openAddToFolderDialog(app) },
                onRename = { viewModel.openRenameDialog(app) },
                onToggleHide = { viewModel.toggleHideApp(app) },
                onAppInfo = { viewModel.openAppInfo(app) },
                onUninstall = { viewModel.uninstallApp(app) }
            )
        }

        // Rename App Dialog
        uiState.renameTargetApp?.let { app ->
            RenameAppDialog(
                app = app,
                onDismiss = viewModel::dismissRenameDialog,
                onSave = { newLabel -> viewModel.saveCustomLabel(app, newLabel) }
            )
        }

        // Add To Folder Dialog
        uiState.folderAddTargetApp?.let { app ->
            AddToFolderDialog(
                app = app,
                folders = uiState.folders,
                onDismiss = viewModel::dismissAddToFolderDialog,
                onSelectFolder = { folder -> viewModel.addAppToFolder(folder.id, app) },
                onCreateNewFolder = { viewModel.openCreateFolderDialog(app.componentKey) }
            )
        }

        // Create Folder Dialog
        if (uiState.showCreateFolderDialog) {
            CreateFolderDialog(
                onDismiss = viewModel::dismissCreateFolderDialog,
                onCreate = { name ->
                    viewModel.createFolder(name, uiState.createFolderInitialAppKey)
                }
            )
        }
    }
}
