package com.zakir786lrk.etfileexplorer.core.prefs

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.zakir786lrk.etfileexplorer.core.model.BookmarkItem
import com.zakir786lrk.etfileexplorer.core.model.FolderPreference
import com.zakir786lrk.etfileexplorer.core.model.HistoryItem
import com.zakir786lrk.etfileexplorer.core.model.IconScale
import com.zakir786lrk.etfileexplorer.core.model.SortField
import com.zakir786lrk.etfileexplorer.core.model.SortOrder
import com.zakir786lrk.etfileexplorer.core.model.ViewMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(val label: String) {
    SYSTEM("Follow system"),
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED("AMOLED black")
}

enum class AccentPreset(val label: String, val colorHex: Long) {
    ES_BLUE("ES Blue", 0xFF2196F3),
    CYAN("Cyan", 0xFF00ACC1),
    EMERALD("Emerald", 0xFF2E7D32),
    INDIGO("Indigo", 0xFF5C6BC0),
    AMBER("Amber", 0xFFEF8C00),
    CORAL("Coral", 0xFFE53935)
}

data class SettingsSnapshot(
    val themeMode: ThemeMode = ThemeMode.AMOLED,
    val useDynamicColor: Boolean = true,
    val accentPreset: AccentPreset = AccentPreset.ES_BLUE,
    val showHiddenFiles: Boolean = false,
    val rootExplorerEnabled: Boolean = false,
    val shizukuEnabled: Boolean = false,
    val safTreeUris: List<String> = emptyList(),
    val defaultOpenWith: Map<String, String> = emptyMap(),
    val useTrash: Boolean = true,
    val foldersFirst: Boolean = true,
    val defaultViewMode: ViewMode = ViewMode.LIST,
    val defaultIconScale: IconScale = IconScale.MEDIUM,
    val defaultSortField: SortField = SortField.NAME,
    val defaultSortOrder: SortOrder = SortOrder.ASC,
    val bookmarks: List<BookmarkItem> = emptyList(),
    val pinnedToTopPaths: Set<String> = emptySet(),
    val history: List<HistoryItem> = emptyList(),
    val folderPrefs: Map<String, FolderPreference> = emptyMap(),
    val folderColors: Map<String, Long> = emptyMap(),
    val lastDiskSnapshot: Map<String, Long> = emptyMap(),
    val collapsedHomeSections: Set<String> = emptySet()
)

class AppPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("et_file_explorer_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _state = MutableStateFlow(loadSnapshot())
    val state: StateFlow<SettingsSnapshot> = _state.asStateFlow()

    private inline fun <reified T> readJson(key: String, default: T): T {
        val raw = prefs.getString(key, null) ?: return default
        return runCatching {
            val type = object : TypeToken<T>() {}.type
            gson.fromJson<T>(raw, type) ?: default
        }.getOrDefault(default)
    }

    private fun loadSnapshot(): SettingsSnapshot {
        return SettingsSnapshot(
            themeMode = runCatching {
                ThemeMode.valueOf(prefs.getString(KEY_THEME_MODE, ThemeMode.AMOLED.name)!!)
            }.getOrDefault(ThemeMode.AMOLED),
            useDynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, true),
            accentPreset = runCatching {
                AccentPreset.valueOf(prefs.getString(KEY_ACCENT, AccentPreset.ES_BLUE.name)!!)
            }.getOrDefault(AccentPreset.ES_BLUE),
            showHiddenFiles = prefs.getBoolean(KEY_SHOW_HIDDEN, false),
            rootExplorerEnabled = prefs.getBoolean(KEY_ROOT_EXPLORER, false),
            shizukuEnabled = prefs.getBoolean(KEY_SHIZUKU, false),
            safTreeUris = readJson(KEY_SAF_URIS, emptyList()),
            defaultOpenWith = readJson(KEY_DEFAULT_OPEN_WITH, emptyMap()),
            useTrash = prefs.getBoolean(KEY_USE_TRASH, true),
            foldersFirst = prefs.getBoolean(KEY_FOLDERS_FIRST, true),
            defaultViewMode = runCatching {
                ViewMode.valueOf(prefs.getString(KEY_VIEW_MODE, ViewMode.LIST.name)!!)
            }.getOrDefault(ViewMode.LIST),
            defaultIconScale = runCatching {
                IconScale.valueOf(prefs.getString(KEY_ICON_SCALE, IconScale.MEDIUM.name)!!)
            }.getOrDefault(IconScale.MEDIUM),
            defaultSortField = runCatching {
                SortField.valueOf(prefs.getString(KEY_SORT_FIELD, SortField.NAME.name)!!)
            }.getOrDefault(SortField.NAME),
            defaultSortOrder = runCatching {
                SortOrder.valueOf(prefs.getString(KEY_SORT_ORDER, SortOrder.ASC.name)!!)
            }.getOrDefault(SortOrder.ASC),
            bookmarks = readJson(KEY_BOOKMARKS, emptyList()),
            pinnedToTopPaths = readJson(KEY_PINNED_TOP, emptySet()),
            history = readJson(KEY_HISTORY, emptyList()),
            folderPrefs = readJson(KEY_FOLDER_PREFS, emptyMap()),
            folderColors = readJson(KEY_FOLDER_COLORS, emptyMap()),
            lastDiskSnapshot = readJson(KEY_DISK_SNAPSHOT, emptyMap()),
            collapsedHomeSections = readJson(KEY_COLLAPSED, emptySet())
        )
    }

    private fun update(transform: (SettingsSnapshot) -> SettingsSnapshot) {
        val next = transform(_state.value)
        _state.value = next
        persist(next)
    }

    private fun persist(snapshot: SettingsSnapshot) {
        prefs.edit()
            .putString(KEY_THEME_MODE, snapshot.themeMode.name)
            .putBoolean(KEY_DYNAMIC_COLOR, snapshot.useDynamicColor)
            .putString(KEY_ACCENT, snapshot.accentPreset.name)
            .putBoolean(KEY_SHOW_HIDDEN, snapshot.showHiddenFiles)
            .putBoolean(KEY_ROOT_EXPLORER, snapshot.rootExplorerEnabled)
            .putBoolean(KEY_SHIZUKU, snapshot.shizukuEnabled)
            .putString(KEY_SAF_URIS, gson.toJson(snapshot.safTreeUris))
            .putString(KEY_DEFAULT_OPEN_WITH, gson.toJson(snapshot.defaultOpenWith))
            .putBoolean(KEY_USE_TRASH, snapshot.useTrash)
            .putBoolean(KEY_FOLDERS_FIRST, snapshot.foldersFirst)
            .putString(KEY_VIEW_MODE, snapshot.defaultViewMode.name)
            .putString(KEY_ICON_SCALE, snapshot.defaultIconScale.name)
            .putString(KEY_SORT_FIELD, snapshot.defaultSortField.name)
            .putString(KEY_SORT_ORDER, snapshot.defaultSortOrder.name)
            .putString(KEY_BOOKMARKS, gson.toJson(snapshot.bookmarks))
            .putString(KEY_PINNED_TOP, gson.toJson(snapshot.pinnedToTopPaths))
            .putString(KEY_HISTORY, gson.toJson(snapshot.history))
            .putString(KEY_FOLDER_PREFS, gson.toJson(snapshot.folderPrefs))
            .putString(KEY_FOLDER_COLORS, gson.toJson(snapshot.folderColors))
            .putString(KEY_DISK_SNAPSHOT, gson.toJson(snapshot.lastDiskSnapshot))
            .putString(KEY_COLLAPSED, gson.toJson(snapshot.collapsedHomeSections))
            .apply()
    }

    fun setThemeMode(mode: ThemeMode) = update { it.copy(themeMode = mode) }
    fun setUseDynamicColor(enabled: Boolean) = update { it.copy(useDynamicColor = enabled) }
    fun setAccentPreset(preset: AccentPreset) = update { it.copy(accentPreset = preset) }
    fun setShowHiddenFiles(show: Boolean) = update { it.copy(showHiddenFiles = show) }
    fun toggleHiddenFiles() = update { it.copy(showHiddenFiles = !it.showHiddenFiles) }
    fun setRootExplorerEnabled(enabled: Boolean) = update { it.copy(rootExplorerEnabled = enabled) }
    fun setShizukuEnabled(enabled: Boolean) = update { it.copy(shizukuEnabled = enabled) }
    fun addSafTreeUri(uriString: String) = update { snap ->
        if (uriString in snap.safTreeUris) snap else snap.copy(safTreeUris = snap.safTreeUris + uriString)
    }
    fun setDefaultOpenWith(mimeKey: String, component: String) = update { snap ->
        val next = snap.defaultOpenWith.toMutableMap()
        next[mimeKey] = component
        snap.copy(defaultOpenWith = next)
    }
    fun setUseTrash(enabled: Boolean) = update { it.copy(useTrash = enabled) }
    fun setFoldersFirst(enabled: Boolean) = update { it.copy(foldersFirst = enabled) }
    fun setDefaultViewMode(mode: ViewMode) = update { it.copy(defaultViewMode = mode) }
    fun setDefaultIconScale(scale: IconScale) = update { it.copy(defaultIconScale = scale) }
    fun setDefaultSort(field: SortField, order: SortOrder) =
        update { it.copy(defaultSortField = field, defaultSortOrder = order) }

    fun setFolderPreference(path: String, pref: FolderPreference, applyToAll: Boolean) = update {
        if (applyToAll) {
            it.copy(
                defaultViewMode = pref.viewMode ?: it.defaultViewMode,
                defaultIconScale = pref.iconScale ?: it.defaultIconScale,
                defaultSortField = pref.sortField ?: it.defaultSortField,
                defaultSortOrder = pref.sortOrder ?: it.defaultSortOrder,
                folderPrefs = emptyMap()
            )
        } else {
            val nextMap = it.folderPrefs.toMutableMap()
            nextMap[path] = pref
            it.copy(folderPrefs = nextMap)
        }
    }

    fun setFolderColor(path: String, colorHex: Long?) = update {
        val nextMap = it.folderColors.toMutableMap()
        if (colorHex == null) nextMap.remove(path) else nextMap[path] = colorHex
        it.copy(folderColors = nextMap)
    }

    fun toggleBookmark(title: String, path: String) = update {
        val exists = it.bookmarks.any { b -> b.path == path }
        val next = if (exists) it.bookmarks.filterNot { b -> b.path == path }
        else it.bookmarks + BookmarkItem(title = title, path = path)
        it.copy(bookmarks = next)
    }

    fun addBookmarks(items: List<Pair<String, String>>) = update { snap ->
        val next = snap.bookmarks.toMutableList()
        items.forEach { (title, path) ->
            if (next.none { it.path == path }) {
                next.add(BookmarkItem(title = title, path = path))
            }
        }
        snap.copy(bookmarks = next)
    }

    fun removeBookmark(path: String) = update {
        it.copy(bookmarks = it.bookmarks.filterNot { b -> b.path == path })
    }

    fun togglePinToTop(paths: Collection<String>) = update { snap ->
        val allPinned = paths.all { it in snap.pinnedToTopPaths }
        val next = snap.pinnedToTopPaths.toMutableSet()
        if (allPinned) next.removeAll(paths.toSet()) else next.addAll(paths)
        snap.copy(pinnedToTopPaths = next)
    }

    fun saveDiskSnapshot(sizes: Map<String, Long>) = update {
        it.copy(lastDiskSnapshot = sizes)
    }

    fun toggleHomeSection(sectionKey: String) = update { snap ->
        val next = snap.collapsedHomeSections.toMutableSet()
        if (!next.add(sectionKey)) next.remove(sectionKey)
        snap.copy(collapsedHomeSections = next)
    }

    fun recordHistory(path: String, name: String, isDirectory: Boolean, extension: String) = update { snap ->
        val filtered = snap.history.filterNot { it.path == path }
        val item = HistoryItem(path, name, isDirectory, extension, System.currentTimeMillis())
        snap.copy(history = (listOf(item) + filtered).take(60))
    }

    fun clearHistory() = update { it.copy(history = emptyList()) }

    fun exportToJson(): String = gson.toJson(_state.value)

    fun importFromJson(json: String): Result<Unit> = runCatching {
        val restored = gson.fromJson(json, SettingsSnapshot::class.java)
            ?: error("Invalid settings file")
        _state.value = restored
        persist(restored)
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color"
        private const val KEY_ACCENT = "accent"
        private const val KEY_SHOW_HIDDEN = "show_hidden"
        private const val KEY_ROOT_EXPLORER = "root_explorer"
        private const val KEY_SHIZUKU = "shizuku_enabled"
        private const val KEY_SAF_URIS = "saf_tree_uris"
        private const val KEY_DEFAULT_OPEN_WITH = "default_open_with"
        private const val KEY_USE_TRASH = "use_trash"
        private const val KEY_FOLDERS_FIRST = "folders_first"
        private const val KEY_VIEW_MODE = "view_mode"
        private const val KEY_ICON_SCALE = "icon_scale"
        private const val KEY_SORT_FIELD = "sort_field"
        private const val KEY_SORT_ORDER = "sort_order"
        private const val KEY_BOOKMARKS = "bookmarks"
        private const val KEY_PINNED_TOP = "pinned_top"
        private const val KEY_HISTORY = "history"
        private const val KEY_FOLDER_PREFS = "folder_prefs"
        private const val KEY_FOLDER_COLORS = "folder_colors"
        private const val KEY_DISK_SNAPSHOT = "disk_snapshot"
        private const val KEY_COLLAPSED = "collapsed_sections"
    }
}
