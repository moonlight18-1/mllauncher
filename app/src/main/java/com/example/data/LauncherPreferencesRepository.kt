package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentTheme
import com.example.model.AppFolder
import com.example.model.AppItem
import com.example.model.AppLanguage
import com.example.model.BackdropMode
import com.example.model.DoubleTapAction
import com.example.model.IconShapeMode
import com.example.model.IconSizeMode
import com.example.model.LauncherSettings
import com.example.model.SwipeDownAction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ml_launcher_prefs"
)

data class PersistedLauncherState(
    val hasSeededDefaults: Boolean = false,
    val dockKeys: List<String> = emptyList(),
    val homeKeys: List<String> = emptyList(),
    val folders: List<AppFolder> = emptyList(),
    val hiddenKeys: Set<String> = emptySet(),
    val customLabels: Map<String, String> = emptyMap(),
    val launchCounts: Map<String, Int> = emptyMap(),
    val recentKeys: List<String> = emptyList(),
    val quickNote: String = "",
    val settings: LauncherSettings = LauncherSettings()
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val HAS_SEEDED = booleanPreferencesKey("has_seeded_defaults")
        val DOCK_KEYS = stringPreferencesKey("dock_keys_json")
        val HOME_KEYS = stringPreferencesKey("home_keys_json")
        val FOLDERS_JSON = stringPreferencesKey("folders_json")
        val HIDDEN_KEYS = stringPreferencesKey("hidden_keys_json")
        val CUSTOM_LABELS = stringPreferencesKey("custom_labels_json")
        val LAUNCH_COUNTS = stringPreferencesKey("launch_counts_json")
        val RECENT_KEYS = stringPreferencesKey("recent_keys_json")
        val QUICK_NOTE = stringPreferencesKey("quick_note")

        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val BACKDROP_MODE = stringPreferencesKey("backdrop_mode")
        val ACCENT_THEME = stringPreferencesKey("accent_theme")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_SIZE = stringPreferencesKey("icon_size")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val DRAWER_AS_LIST = booleanPreferencesKey("drawer_as_list")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val SHOW_HOME_LABELS = booleanPreferencesKey("show_home_labels")
        val SHOW_SEARCH_BAR = booleanPreferencesKey("show_search_bar")
        val SHOW_BATTERY_CHIP = booleanPreferencesKey("show_battery_chip")
        val SHOW_GREETING = booleanPreferencesKey("show_greeting")
        val SWIPE_DOWN_ACTION = stringPreferencesKey("swipe_down_action")
        val DOUBLE_TAP_ACTION = stringPreferencesKey("double_tap_action")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    val stateFlow: Flow<PersistedLauncherState> = context.launcherDataStore.data.map { prefs ->
        PersistedLauncherState(
            hasSeededDefaults = prefs[Keys.HAS_SEEDED] ?: false,
            dockKeys = decodeStringList(prefs[Keys.DOCK_KEYS]),
            homeKeys = decodeStringList(prefs[Keys.HOME_KEYS]),
            folders = decodeFolders(prefs[Keys.FOLDERS_JSON]),
            hiddenKeys = decodeStringList(prefs[Keys.HIDDEN_KEYS]).toSet(),
            customLabels = decodeStringMap(prefs[Keys.CUSTOM_LABELS]),
            launchCounts = decodeIntMap(prefs[Keys.LAUNCH_COUNTS]),
            recentKeys = decodeStringList(prefs[Keys.RECENT_KEYS]),
            quickNote = prefs[Keys.QUICK_NOTE] ?: "",
            settings = extractSettings(prefs)
        )
    }

    private fun extractSettings(prefs: Preferences): LauncherSettings = LauncherSettings(
        language = enumValueOrDefault(prefs[Keys.APP_LANGUAGE], AppLanguage.SYSTEM),
        backdropMode = enumValueOrDefault(prefs[Keys.BACKDROP_MODE], BackdropMode.AURORA),
        accentTheme = enumValueOrDefault(prefs[Keys.ACCENT_THEME], AccentTheme.CYAN),
        iconShape = enumValueOrDefault(prefs[Keys.ICON_SHAPE], IconShapeMode.SQUIRCLE),
        iconSize = enumValueOrDefault(prefs[Keys.ICON_SIZE], IconSizeMode.STANDARD),
        gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(4, 5),
        drawerAsList = prefs[Keys.DRAWER_AS_LIST] ?: false,
        use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: false,
        showHomeLabels = prefs[Keys.SHOW_HOME_LABELS] ?: true,
        showSearchBar = prefs[Keys.SHOW_SEARCH_BAR] ?: true,
        showBatteryChip = prefs[Keys.SHOW_BATTERY_CHIP] ?: true,
        showGreeting = prefs[Keys.SHOW_GREETING] ?: true,
        swipeDownAction = enumValueOrDefault(prefs[Keys.SWIPE_DOWN_ACTION], SwipeDownAction.SEARCH),
        doubleTapAction = enumValueOrDefault(prefs[Keys.DOUBLE_TAP_ACTION], DoubleTapAction.DRAWER),
        darkTheme = prefs[Keys.DARK_THEME] ?: true
    )

    suspend fun seedDefaultsIfNeeded(installedApps: List<AppItem>) {
        if (installedApps.isEmpty()) return
        context.launcherDataStore.edit { prefs ->
            if (prefs[Keys.HAS_SEEDED] == true) return@edit

            val dockPicked = mutableListOf<AppItem>()
            for (hint in listOf("dialer|phone", "messaging|mms|messages", "chrome|browser", "camera", "settings")) {
                val tokens = hint.split("|")
                val match = installedApps.firstOrNull { app ->
                    app !in dockPicked && tokens.any { token ->
                        app.packageName.lowercase().contains(token) || app.label.lowercase().contains(token)
                    }
                }
                if (match != null) dockPicked.add(match)
            }
            for (app in installedApps) {
                if (dockPicked.size >= 4) break
                if (app !in dockPicked) dockPicked.add(app)
            }

            val dockKeys = dockPicked.take(4).map { it.componentKey }
            val homeCandidates = installedApps
                .filter { it.componentKey !in dockKeys }
                .take(8)
                .map { it.componentKey }

            prefs[Keys.HAS_SEEDED] = true
            prefs[Keys.DOCK_KEYS] = encodeStringList(dockKeys)
            prefs[Keys.HOME_KEYS] = encodeStringList(homeCandidates)
        }
    }

    suspend fun recordAppLaunch(componentKey: String) {
        context.launcherDataStore.edit { prefs ->
            val currentRecent = decodeStringList(prefs[Keys.RECENT_KEYS]).toMutableList()
            currentRecent.remove(componentKey)
            currentRecent.add(0, componentKey)
            prefs[Keys.RECENT_KEYS] = encodeStringList(currentRecent.take(12))

            val counts = decodeIntMap(prefs[Keys.LAUNCH_COUNTS]).toMutableMap()
            counts[componentKey] = (counts[componentKey] ?: 0) + 1
            prefs[Keys.LAUNCH_COUNTS] = encodeIntMap(counts)
        }
    }

    suspend fun toggleHomePin(componentKey: String) {
        context.launcherDataStore.edit { prefs ->
            val list = decodeStringList(prefs[Keys.HOME_KEYS]).toMutableList()
            if (list.contains(componentKey)) list.remove(componentKey) else list.add(componentKey)
            prefs[Keys.HOME_KEYS] = encodeStringList(list)
        }
    }

    suspend fun moveHomeApp(componentKey: String, delta: Int) {
        context.launcherDataStore.edit { prefs ->
            val list = decodeStringList(prefs[Keys.HOME_KEYS]).toMutableList()
            val index = list.indexOf(componentKey)
            if (index >= 0) {
                val target = (index + delta).coerceIn(0, list.lastIndex)
                if (target != index) {
                    val item = list.removeAt(index)
                    list.add(target, item)
                    prefs[Keys.HOME_KEYS] = encodeStringList(list)
                }
            }
        }
    }

    suspend fun toggleDockPin(componentKey: String) {
        context.launcherDataStore.edit { prefs ->
            val list = decodeStringList(prefs[Keys.DOCK_KEYS]).toMutableList()
            if (list.contains(componentKey)) {
                list.remove(componentKey)
            } else {
                if (list.size >= 5) list.removeAt(0)
                list.add(componentKey)
            }
            prefs[Keys.DOCK_KEYS] = encodeStringList(list)
        }
    }

    suspend fun toggleHideApp(componentKey: String) {
        context.launcherDataStore.edit { prefs ->
            val hidden = decodeStringList(prefs[Keys.HIDDEN_KEYS]).toMutableSet()
            if (hidden.contains(componentKey)) {
                hidden.remove(componentKey)
            } else {
                hidden.add(componentKey)
                val home = decodeStringList(prefs[Keys.HOME_KEYS]).toMutableList()
                home.remove(componentKey)
                prefs[Keys.HOME_KEYS] = encodeStringList(home)

                val dock = decodeStringList(prefs[Keys.DOCK_KEYS]).toMutableList()
                dock.remove(componentKey)
                prefs[Keys.DOCK_KEYS] = encodeStringList(dock)
            }
            prefs[Keys.HIDDEN_KEYS] = encodeStringList(hidden.toList())
        }
    }

    suspend fun setCustomLabel(componentKey: String, newLabel: String?) {
        context.launcherDataStore.edit { prefs ->
            val map = decodeStringMap(prefs[Keys.CUSTOM_LABELS]).toMutableMap()
            val trimmed = newLabel?.trim()
            if (trimmed.isNullOrEmpty()) {
                map.remove(componentKey)
            } else {
                map[componentKey] = trimmed
            }
            prefs[Keys.CUSTOM_LABELS] = encodeStringMap(map)
        }
    }

    suspend fun createFolder(name: String, initialAppKey: String?) {
        val cleanName = name.trim().ifEmpty { "Folder" }
        context.launcherDataStore.edit { prefs ->
            val folders = decodeFolders(prefs[Keys.FOLDERS_JSON]).toMutableList()
            val apps = if (initialAppKey != null) listOf(initialAppKey) else emptyList()
            folders.add(AppFolder(id = UUID.randomUUID().toString(), name = cleanName, appKeys = apps))
            prefs[Keys.FOLDERS_JSON] = encodeFolders(folders)
        }
    }

    suspend fun addAppToFolder(folderId: String, componentKey: String) {
        context.launcherDataStore.edit { prefs ->
            val folders = decodeFolders(prefs[Keys.FOLDERS_JSON]).map { folder ->
                if (folder.id == folderId && componentKey !in folder.appKeys) {
                    folder.copy(appKeys = folder.appKeys + componentKey)
                } else {
                    folder
                }
            }
            prefs[Keys.FOLDERS_JSON] = encodeFolders(folders)
        }
    }

    suspend fun removeAppFromFolder(folderId: String, componentKey: String) {
        context.launcherDataStore.edit { prefs ->
            val folders = decodeFolders(prefs[Keys.FOLDERS_JSON]).mapNotNull { folder ->
                if (folder.id == folderId) {
                    val updated = folder.appKeys - componentKey
                    if (updated.isEmpty()) null else folder.copy(appKeys = updated)
                } else {
                    folder
                }
            }
            prefs[Keys.FOLDERS_JSON] = encodeFolders(folders)
        }
    }

    suspend fun renameFolder(folderId: String, newName: String) {
        val clean = newName.trim().ifEmpty { return }
        context.launcherDataStore.edit { prefs ->
            val folders = decodeFolders(prefs[Keys.FOLDERS_JSON]).map { folder ->
                if (folder.id == folderId) folder.copy(name = clean) else folder
            }
            prefs[Keys.FOLDERS_JSON] = encodeFolders(folders)
        }
    }

    suspend fun deleteFolder(folderId: String) {
        context.launcherDataStore.edit { prefs ->
            val folders = decodeFolders(prefs[Keys.FOLDERS_JSON]).filterNot { it.id == folderId }
            prefs[Keys.FOLDERS_JSON] = encodeFolders(folders)
        }
    }

    suspend fun updateQuickNote(note: String) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.QUICK_NOTE] = note
        }
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.launcherDataStore.edit { prefs ->
            val updated = transform(extractSettings(prefs))
            prefs[Keys.APP_LANGUAGE] = updated.language.name
            prefs[Keys.BACKDROP_MODE] = updated.backdropMode.name
            prefs[Keys.ACCENT_THEME] = updated.accentTheme.name
            prefs[Keys.ICON_SHAPE] = updated.iconShape.name
            prefs[Keys.ICON_SIZE] = updated.iconSize.name
            prefs[Keys.GRID_COLUMNS] = updated.gridColumns.coerceIn(4, 5)
            prefs[Keys.DRAWER_AS_LIST] = updated.drawerAsList
            prefs[Keys.USE_24H_CLOCK] = updated.use24HourClock
            prefs[Keys.SHOW_HOME_LABELS] = updated.showHomeLabels
            prefs[Keys.SHOW_SEARCH_BAR] = updated.showSearchBar
            prefs[Keys.SHOW_BATTERY_CHIP] = updated.showBatteryChip
            prefs[Keys.SHOW_GREETING] = updated.showGreeting
            prefs[Keys.SWIPE_DOWN_ACTION] = updated.swipeDownAction.name
            prefs[Keys.DOUBLE_TAP_ACTION] = updated.doubleTapAction.name
            prefs[Keys.DARK_THEME] = updated.darkTheme
        }
    }

    suspend fun resetHomeLayout(installedApps: List<AppItem>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEDED] = false
            prefs.remove(Keys.HOME_KEYS)
            prefs.remove(Keys.DOCK_KEYS)
            prefs.remove(Keys.FOLDERS_JSON)
        }
        seedDefaultsIfNeeded(installedApps)
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return try {
            enumValueOf<T>(raw)
        } catch (_: Exception) {
            default
        }
    }

    private fun encodeStringList(list: List<String>): String = JSONArray(list).toString()

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { idx -> arr.getString(idx) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeStringMap(map: Map<String, String>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val out = mutableMapOf<String, String>()
            obj.keys().forEach { key -> out[key] = obj.getString(key) }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeIntMap(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeIntMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val out = mutableMapOf<String, Int>()
            obj.keys().forEach { key -> out[key] = obj.getInt(key) }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeFolders(folders: List<AppFolder>): String {
        val arr = JSONArray()
        folders.forEach { f ->
            val obj = JSONObject()
            obj.put("id", f.id)
            obj.put("name", f.name)
            obj.put("apps", JSONArray(f.appKeys))
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeFolders(raw: String?): List<AppFolder> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                val appsArr = obj.optJSONArray("apps") ?: JSONArray()
                val keys = List(appsArr.length()) { j -> appsArr.getString(j) }
                AppFolder(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    appKeys = keys
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
