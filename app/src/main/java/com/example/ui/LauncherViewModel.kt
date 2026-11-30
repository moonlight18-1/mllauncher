package com.example.ui

import android.app.Application
import android.content.Intent
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AppIconCache
import com.example.data.AppRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.PersistedLauncherState
import com.example.model.AccentTheme
import com.example.model.AppItem
import com.example.model.AppLanguage
import com.example.model.BackdropMode
import com.example.model.DeviceTelemetry
import com.example.model.DoubleTapAction
import com.example.model.DrawerFilter
import com.example.model.IconShapeMode
import com.example.model.IconSizeMode
import com.example.model.LauncherOverlay
import com.example.model.LauncherSettings
import com.example.model.MathEvaluator
import com.example.model.SwipeDownAction
import com.example.model.UnitConverter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

data class ResolvedFolder(
    val id: String,
    val name: String,
    val apps: List<AppItem>
)

data class FocusTimerState(
    val durationMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false
) {
    val formatted: String
        get() {
            val mins = remainingSeconds / 60
            val secs = remainingSeconds % 60
            return String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
        }
    val isActiveOrPaused: Boolean
        get() = isRunning || remainingSeconds != durationMinutes * 60
}

data class LauncherUiState(
    val isLoading: Boolean = true,
    val overlay: LauncherOverlay = LauncherOverlay.HOME,
    val settings: LauncherSettings = LauncherSettings(),
    val allApps: List<AppItem> = emptyList(),
    val visibleApps: List<AppItem> = emptyList(),
    val homeApps: List<AppItem> = emptyList(),
    val dockApps: List<AppItem> = emptyList(),
    val folders: List<ResolvedFolder> = emptyList(),
    val recentApps: List<AppItem> = emptyList(),
    val topUsedApps: List<Pair<AppItem, Int>> = emptyList(),
    val hiddenApps: List<AppItem> = emptyList(),
    val homeKeys: Set<String> = emptySet(),
    val dockKeys: Set<String> = emptySet(),
    val hiddenKeys: Set<String> = emptySet(),
    val drawerFilter: DrawerFilter = DrawerFilter.ALL,
    val drawerQuery: String = "",
    val searchQuery: String = "",
    val mathResult: String? = null,
    val unitResult: String? = null,
    val searchResults: List<AppItem> = emptyList(),
    val quickNote: String = "",
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val focusTimer: FocusTimerState = FocusTimerState(),
    val isDefaultHome: Boolean = false,
    val timeText: String = "09:41",
    val amPmText: String = "AM",
    val dateText: String = "Monday, Nov 30",
    @StringRes val greetingResId: Int = R.string.greeting_morning,
    val activeMenuApp: AppItem? = null,
    val renameTargetApp: AppItem? = null,
    val folderAddTargetApp: AppItem? = null,
    val openedFolderId: String? = null,
    val showCreateFolderDialog: Boolean = false,
    val createFolderInitialAppKey: String? = null
)

private data class ClockSnapshot(
    val epochMillis: Long = System.currentTimeMillis()
)

private data class TransientUiState(
    val overlay: LauncherOverlay = LauncherOverlay.HOME,
    val drawerFilter: DrawerFilter = DrawerFilter.ALL,
    val drawerQuery: String = "",
    val searchQuery: String = "",
    val isDefaultHome: Boolean = false,
    val activeMenuAppKey: String? = null,
    val renameTargetAppKey: String? = null,
    val folderAddTargetAppKey: String? = null,
    val openedFolderId: String? = null,
    val showCreateFolderDialog: Boolean = false,
    val createFolderInitialAppKey: String? = null
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    val iconCache = AppIconCache(application)
    private val appRepository = AppRepository(application, iconCache)
    private val prefsRepository = LauncherPreferencesRepository(application)

    private val rawInstalledApps = MutableStateFlow<List<AppItem>>(emptyList())
    private val appsLoaded = MutableStateFlow(false)
    private val transientState = MutableStateFlow(TransientUiState())
    private val telemetryState = MutableStateFlow(DeviceTelemetry())
    private val clockState = MutableStateFlow(ClockSnapshot())
    private val focusTimerState = MutableStateFlow(FocusTimerState())

    private var focusTimerJob: Job? = null

    val uiState: StateFlow<LauncherUiState> = combine(
        rawInstalledApps,
        appsLoaded,
        prefsRepository.stateFlow,
        transientState,
        telemetryState,
        clockState,
        focusTimerState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val installed = values[0] as List<AppItem>
        val loaded = values[1] as Boolean
        val persisted = values[2] as PersistedLauncherState
        val transient = values[3] as TransientUiState
        val telemetry = values[4] as DeviceTelemetry
        val clock = values[5] as ClockSnapshot
        val focus = values[6] as FocusTimerState

        buildUiState(installed, loaded, persisted, transient, telemetry, clock, focus)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState()
    )

    init {
        refreshApps()
        refreshSystemStatus()
        observePackages()
        observeBattery()
        observeTorch()
        startClockTicker()
    }

    private fun buildUiState(
        installed: List<AppItem>,
        loaded: Boolean,
        persisted: PersistedLauncherState,
        transient: TransientUiState,
        telemetry: DeviceTelemetry,
        clock: ClockSnapshot,
        focus: FocusTimerState
    ): LauncherUiState {
        val mergedApps = installed.map { app ->
            val custom = persisted.customLabels[app.componentKey]
            if (custom != null) app.copy(customLabel = custom) else app
        }.sortedBy { it.displayName.lowercase() }

        val appMap = mergedApps.associateBy { it.componentKey }
        val hiddenSet = persisted.hiddenKeys

        val visibleApps = mergedApps.filter { it.componentKey !in hiddenSet }
        val hiddenApps = mergedApps.filter { it.componentKey in hiddenSet }

        val dockApps = persisted.dockKeys.mapNotNull { appMap[it] }.filter { it.componentKey !in hiddenSet }
        val homeApps = persisted.homeKeys.mapNotNull { appMap[it] }.filter { it.componentKey !in hiddenSet }

        val folders = persisted.folders.mapNotNull { folder ->
            val resolved = folder.appKeys.mapNotNull { appMap[it] }.filter { it.componentKey !in hiddenSet }
            if (resolved.isEmpty() && folder.appKeys.isNotEmpty()) {
                null
            } else {
                ResolvedFolder(id = folder.id, name = folder.name, apps = resolved)
            }
        }

        val recentApps = persisted.recentKeys.mapNotNull { appMap[it] }.filter { it.componentKey !in hiddenSet }

        val topUsedApps = persisted.launchCounts.entries
            .sortedByDescending { it.value }
            .mapNotNull { (key, count) ->
                val item = appMap[key]
                if (item != null && item.componentKey !in hiddenSet && count > 0) item to count else null
            }
            .take(5)

        val searchQuery = transient.searchQuery.trim()
        val mathResult = if (searchQuery.isNotEmpty()) MathEvaluator.evaluate(searchQuery) else null
        val unitResult = if (searchQuery.isNotEmpty() && mathResult == null) {
            UnitConverter.evaluate(searchQuery)
        } else {
            null
        }
        val searchResults = if (searchQuery.isEmpty()) {
            recentApps.take(8)
        } else {
            visibleApps.filter {
                it.displayName.contains(searchQuery, ignoreCase = true) ||
                    it.packageName.contains(searchQuery, ignoreCase = true)
            }
        }

        val activeLocale = persisted.settings.language.toLocale()
        val now = Date(clock.epochMillis)
        val timePattern = if (persisted.settings.use24HourClock) "HH:mm" else "h:mm"
        val timeText = SimpleDateFormat(timePattern, activeLocale).format(now)
        val amPmText = if (persisted.settings.use24HourClock) "" else {
            SimpleDateFormat("a", activeLocale).format(now)
        }
        val dateText = SimpleDateFormat("EEEE, MMM d", activeLocale).format(now)

        val hour = Calendar.getInstance().apply { timeInMillis = clock.epochMillis }.get(Calendar.HOUR_OF_DAY)
        val greetingRes = when (hour) {
            in 5..11 -> R.string.greeting_morning
            in 12..17 -> R.string.greeting_afternoon
            in 18..22 -> R.string.greeting_evening
            else -> R.string.greeting_night
        }

        return LauncherUiState(
            isLoading = !loaded,
            overlay = transient.overlay,
            settings = persisted.settings,
            allApps = mergedApps,
            visibleApps = visibleApps,
            homeApps = homeApps,
            dockApps = dockApps,
            folders = folders,
            recentApps = recentApps,
            topUsedApps = topUsedApps,
            hiddenApps = hiddenApps,
            homeKeys = persisted.homeKeys.toSet(),
            dockKeys = persisted.dockKeys.toSet(),
            hiddenKeys = hiddenSet,
            drawerFilter = transient.drawerFilter,
            drawerQuery = transient.drawerQuery,
            searchQuery = transient.searchQuery,
            mathResult = mathResult,
            unitResult = unitResult,
            searchResults = searchResults,
            quickNote = persisted.quickNote,
            telemetry = telemetry,
            focusTimer = focus,
            isDefaultHome = transient.isDefaultHome,
            timeText = timeText,
            amPmText = amPmText,
            dateText = dateText,
            greetingResId = greetingRes,
            activeMenuApp = transient.activeMenuAppKey?.let { appMap[it] },
            renameTargetApp = transient.renameTargetAppKey?.let { appMap[it] },
            folderAddTargetApp = transient.folderAddTargetAppKey?.let { appMap[it] },
            openedFolderId = transient.openedFolderId,
            showCreateFolderDialog = transient.showCreateFolderDialog,
            createFolderInitialAppKey = transient.createFolderInitialAppKey
        )
    }

    private fun refreshApps() {
        viewModelScope.launch {
            val loadedApps = appRepository.loadInstalledApps()
            rawInstalledApps.value = loadedApps
            appsLoaded.value = true
            prefsRepository.seedDefaultsIfNeeded(loadedApps)
            iconCache.prewarmIcons(loadedApps, limit = 36)
        }
    }

    private fun observePackages() {
        viewModelScope.launch {
            appRepository.observePackageChanges().collect {
                refreshApps()
            }
        }
    }

    private fun observeBattery() {
        viewModelScope.launch {
            appRepository.observeBatteryState().collect { battery ->
                telemetryState.value = telemetryState.value.copy(
                    batteryPercent = battery.percent,
                    isCharging = battery.isCharging
                )
            }
        }
    }

    private fun observeTorch() {
        viewModelScope.launch {
            appRepository.observeTorchState().collect { (available, on) ->
                telemetryState.value = telemetryState.value.copy(
                    isTorchAvailable = available,
                    isTorchOn = on
                )
            }
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                clockState.value = ClockSnapshot(System.currentTimeMillis())
                delay(10_000L)
            }
        }
    }

    fun selectFocusPreset(minutes: Int) {
        focusTimerJob?.cancel()
        focusTimerState.value = FocusTimerState(
            durationMinutes = minutes,
            remainingSeconds = minutes * 60,
            isRunning = false
        )
    }

    fun toggleFocusTimer() {
        val current = focusTimerState.value
        if (current.isRunning) {
            focusTimerJob?.cancel()
            focusTimerState.value = current.copy(isRunning = false)
        } else {
            val startSecs = if (current.remainingSeconds <= 0) current.durationMinutes * 60 else current.remainingSeconds
            focusTimerState.value = current.copy(remainingSeconds = startSecs, isRunning = true)
            focusTimerJob?.cancel()
            focusTimerJob = viewModelScope.launch {
                while (isActive && focusTimerState.value.remainingSeconds > 0) {
                    delay(1_000L)
                    val next = (focusTimerState.value.remainingSeconds - 1).coerceAtLeast(0)
                    focusTimerState.value = focusTimerState.value.copy(
                        remainingSeconds = next,
                        isRunning = next > 0
                    )
                }
            }
        }
    }

    fun resetFocusTimer() {
        focusTimerJob?.cancel()
        val mins = focusTimerState.value.durationMinutes
        focusTimerState.value = FocusTimerState(
            durationMinutes = mins,
            remainingSeconds = mins * 60,
            isRunning = false
        )
    }

    fun refreshSystemStatus() {
        clockState.value = ClockSnapshot(System.currentTimeMillis())
        val (ram, storage) = appRepository.readMemoryAndStorage()
        val defaultHome = appRepository.isDefaultHomeLauncher()
        telemetryState.value = telemetryState.value.copy(
            ramUsedMb = ram.first,
            ramTotalMb = ram.second,
            storageUsedGb = storage.first,
            storageTotalGb = storage.second
        )
        transientState.value = transientState.value.copy(isDefaultHome = defaultHome)
    }

    fun setOverlay(overlay: LauncherOverlay) {
        transientState.value = transientState.value.copy(
            overlay = overlay,
            searchQuery = if (overlay != LauncherOverlay.SEARCH) "" else transientState.value.searchQuery,
            drawerQuery = if (overlay != LauncherOverlay.DRAWER) "" else transientState.value.drawerQuery
        )
        if (overlay == LauncherOverlay.HOME || overlay == LauncherOverlay.SETTINGS) {
            refreshSystemStatus()
        }
    }

    fun handleSwipeDownGesture() {
        when (uiState.value.settings.swipeDownAction) {
            SwipeDownAction.SEARCH -> setOverlay(LauncherOverlay.SEARCH)
            SwipeDownAction.NOTIFICATIONS -> {
                if (!appRepository.expandNotificationsShade()) {
                    setOverlay(LauncherOverlay.SEARCH)
                }
            }
            SwipeDownAction.NONE -> Unit
        }
    }

    fun handleDoubleTapGesture() {
        when (uiState.value.settings.doubleTapAction) {
            DoubleTapAction.DRAWER -> setOverlay(LauncherOverlay.DRAWER)
            DoubleTapAction.SEARCH -> setOverlay(LauncherOverlay.SEARCH)
            DoubleTapAction.FLASHLIGHT -> toggleTorch()
            DoubleTapAction.SETTINGS -> setOverlay(LauncherOverlay.SETTINGS)
            DoubleTapAction.NONE -> Unit
        }
    }

    fun updateDrawerFilter(filter: DrawerFilter) {
        transientState.value = transientState.value.copy(drawerFilter = filter)
    }

    fun updateDrawerQuery(query: String) {
        transientState.value = transientState.value.copy(drawerQuery = query)
    }

    fun updateSearchQuery(query: String) {
        transientState.value = transientState.value.copy(searchQuery = query)
    }

    fun launchApp(app: AppItem) {
        val launched = appRepository.launchApp(app)
        if (launched) {
            viewModelScope.launch {
                prefsRepository.recordAppLaunch(app.componentKey)
            }
            transientState.value = transientState.value.copy(
                overlay = LauncherOverlay.HOME,
                openedFolderId = null,
                searchQuery = "",
                drawerQuery = ""
            )
        }
    }

    fun searchWeb(query: String) {
        appRepository.searchWeb(query)
        transientState.value = transientState.value.copy(
            overlay = LauncherOverlay.HOME,
            searchQuery = ""
        )
    }

    fun openClock() = appRepository.openClockApp()
    fun openCalendar() = appRepository.openCalendarApp()
    fun openSystemSettings(action: String = Settings.ACTION_SETTINGS) = appRepository.openSystemSettings(action)
    fun createDefaultHomeIntent(): Intent = appRepository.createDefaultHomeIntent()

    fun toggleTorch() {
        appRepository.toggleTorch(telemetryState.value.isTorchOn)
    }

    fun openAppMenu(app: AppItem) {
        transientState.value = transientState.value.copy(activeMenuAppKey = app.componentKey)
    }

    fun dismissAppMenu() {
        transientState.value = transientState.value.copy(activeMenuAppKey = null)
    }

    fun openRenameDialog(app: AppItem) {
        transientState.value = transientState.value.copy(
            activeMenuAppKey = null,
            renameTargetAppKey = app.componentKey
        )
    }

    fun dismissRenameDialog() {
        transientState.value = transientState.value.copy(renameTargetAppKey = null)
    }

    fun openAddToFolderDialog(app: AppItem) {
        transientState.value = transientState.value.copy(
            activeMenuAppKey = null,
            folderAddTargetAppKey = app.componentKey
        )
    }

    fun dismissAddToFolderDialog() {
        transientState.value = transientState.value.copy(folderAddTargetAppKey = null)
    }

    fun openCreateFolderDialog(initialAppKey: String? = null) {
        transientState.value = transientState.value.copy(
            activeMenuAppKey = null,
            folderAddTargetAppKey = null,
            showCreateFolderDialog = true,
            createFolderInitialAppKey = initialAppKey
        )
    }

    fun dismissCreateFolderDialog() {
        transientState.value = transientState.value.copy(
            showCreateFolderDialog = false,
            createFolderInitialAppKey = null
        )
    }

    fun openFolder(folderId: String) {
        transientState.value = transientState.value.copy(openedFolderId = folderId)
    }

    fun closeFolder() {
        transientState.value = transientState.value.copy(openedFolderId = null)
    }

    fun toggleHomePin(app: AppItem) {
        dismissAppMenu()
        viewModelScope.launch { prefsRepository.toggleHomePin(app.componentKey) }
    }

    fun moveHomeApp(app: AppItem, delta: Int) {
        dismissAppMenu()
        viewModelScope.launch { prefsRepository.moveHomeApp(app.componentKey, delta) }
    }

    fun toggleDockPin(app: AppItem) {
        dismissAppMenu()
        viewModelScope.launch { prefsRepository.toggleDockPin(app.componentKey) }
    }

    fun toggleHideApp(app: AppItem) {
        dismissAppMenu()
        viewModelScope.launch { prefsRepository.toggleHideApp(app.componentKey) }
    }

    fun saveCustomLabel(app: AppItem, newLabel: String) {
        dismissRenameDialog()
        viewModelScope.launch { prefsRepository.setCustomLabel(app.componentKey, newLabel) }
    }

    fun createFolder(name: String, initialAppKey: String?) {
        dismissCreateFolderDialog()
        viewModelScope.launch { prefsRepository.createFolder(name, initialAppKey) }
    }

    fun addAppToFolder(folderId: String, app: AppItem) {
        dismissAddToFolderDialog()
        viewModelScope.launch { prefsRepository.addAppToFolder(folderId, app.componentKey) }
    }

    fun removeAppFromFolder(folderId: String, app: AppItem) {
        viewModelScope.launch { prefsRepository.removeAppFromFolder(folderId, app.componentKey) }
    }

    fun renameFolder(folderId: String, newName: String) {
        viewModelScope.launch { prefsRepository.renameFolder(folderId, newName) }
    }

    fun deleteFolder(folderId: String) {
        closeFolder()
        viewModelScope.launch { prefsRepository.deleteFolder(folderId) }
    }

    fun openAppInfo(app: AppItem) {
        dismissAppMenu()
        appRepository.openAppInfo(app.packageName)
    }

    fun uninstallApp(app: AppItem) {
        dismissAppMenu()
        appRepository.uninstallApp(app.packageName)
    }

    fun updateQuickNote(note: String) {
        viewModelScope.launch { prefsRepository.updateQuickNote(note) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(language = language) } }
    }

    fun setBackdropMode(mode: BackdropMode) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(backdropMode = mode) } }
    }

    fun setAccentTheme(accent: AccentTheme) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(accentTheme = accent) } }
    }

    fun setIconShape(shape: IconShapeMode) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(iconShape = shape) } }
    }

    fun setIconSize(size: IconSizeMode) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(iconSize = size) } }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(gridColumns = columns) } }
    }

    fun setDrawerAsList(asList: Boolean) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(drawerAsList = asList) } }
    }

    fun setUse24HourClock(use24h: Boolean) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(use24HourClock = use24h) } }
    }

    fun setShowHomeLabels(show: Boolean) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(showHomeLabels = show) } }
    }

    fun setShowSearchBar(show: Boolean) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(showSearchBar = show) } }
    }

    fun setShowBatteryChip(show: Boolean) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(showBatteryChip = show) } }
    }

    fun setShowGreeting(show: Boolean) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(showGreeting = show) } }
    }

    fun setSwipeDownAction(action: SwipeDownAction) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(swipeDownAction = action) } }
    }

    fun setDoubleTapAction(action: DoubleTapAction) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(doubleTapAction = action) } }
    }

    fun setDarkTheme(dark: Boolean) {
        viewModelScope.launch { prefsRepository.updateSettings { it.copy(darkTheme = dark) } }
    }

    fun resetHomeLayout() {
        viewModelScope.launch { prefsRepository.resetHomeLayout(rawInstalledApps.value) }
    }
}
