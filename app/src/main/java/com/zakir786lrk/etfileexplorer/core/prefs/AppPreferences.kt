package com.zakir786lrk.etfileexplorer.core.prefs

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.zakir786lrk.etfileexplorer.core.model.BookmarkItem
import com.zakir786lrk.etfileexplorer.core.model.FolderPreference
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
    ES_BLUE("ES Blue", 0xFF1E88E5),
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
    val useTrash: Boolean = true,
    val foldersFirst: Boolean = true,
    val defaultViewMode: ViewMode = ViewMode.LIST,
    val gridColumns: Int = 3,
    val defaultSortField: SortField = SortField.NAME,
    val defaultSortOrder: SortOrder = SortOrder.ASC,
    val bookmarks: List<BookmarkItem> = emptyList(),
    val folderPrefs: Map<String, FolderPreference> = emptyMap(),
    val folderColors: Map<String, Long> = emptyMap()
)

class AppPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("et_file_explorer_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _state = MutableStateFlow(loadSnapshot())
    val state: StateFlow<SettingsSnapshot> = _state.asStateFlow()

    private fun loadSnapshot(): SettingsSnapshot {
        val bookmarksJson = prefs.getString(KEY_BOOKMARKS, null)
        val bookmarksType = object : TypeToken<List<BookmarkItem>>() {}.type
        val bookmarks: List<BookmarkItem> = try {
            if (bookmarksJson.isNullOrBlank()) emptyList()
            else gson.fromJson(bookmarksJson, bookmarksType) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val folderPrefsJson = prefs.getString(KEY_FOLDER_PREFS, null)
        val folderPrefsType = object : TypeToken<Map<String, FolderPreference>>() {}.type
        val folderPrefs: Map<String, FolderPreference> = try {
            if (folderPrefsJson.isNullOrBlank()) emptyMap()
            else gson.fromJson(folderPrefsJson, folderPrefsType) ?: emptyMap()
        } catch (_: Exception) {
            emptyMap()
        }

        val folderColorsJson = prefs.getString(KEY_FOLDER_COLORS, null)
        val folderColorsType = object : TypeToken<Map<String, Long>>() {}.type
        val folderColors: Map<String, Long> = try {
            if (folderColorsJson.isNullOrBlank()) emptyMap()
            else gson.fromJson(folderColorsJson, folderColorsType) ?: emptyMap()
        } catch (_: Exception) {
            emptyMap()
        }

        return SettingsSnapshot(
            themeMode = runCatching {
                ThemeMode.valueOf(prefs.getString(KEY_THEME_MODE, ThemeMode.AMOLED.name)!!)
            }.getOrDefault(ThemeMode.AMOLED),
            useDynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, true),
            accentPreset = runCatching {
                AccentPreset.valueOf(prefs.getString(KEY_ACCENT, AccentPreset.ES_BLUE.name)!!)
            }.getOrDefault(AccentPreset.ES_BLUE),
            showHiddenFiles = prefs.getBoolean(KEY_SHOW_HIDDEN, false),
            useTrash = prefs.getBoolean(KEY_USE_TRASH, true),
            foldersFirst = prefs.getBoolean(KEY_FOLDERS_FIRST, true),
            defaultViewMode = runCatching {
                ViewMode.valueOf(prefs.getString(KEY_VIEW_MODE, ViewMode.LIST.name)!!)
            }.getOrDefault(ViewMode.LIST),
            gridColumns = prefs.getInt(KEY_GRID_COLUMNS, 3).coerceIn(2, 5),
            defaultSortField = runCatching {
                SortField.valueOf(prefs.getString(KEY_SORT_FIELD, SortField.NAME.name)!!)
            }.getOrDefault(SortField.NAME),
            defaultSortOrder = runCatching {
                SortOrder.valueOf(prefs.getString(KEY_SORT_ORDER, SortOrder.ASC.name)!!)
            }.getOrDefault(SortOrder.ASC),
            bookmarks = bookmarks,
            folderPrefs = folderPrefs,
            folderColors = folderColors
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
            .putBoolean(KEY_USE_TRASH, snapshot.useTrash)
            .putBoolean(KEY_FOLDERS_FIRST, snapshot.foldersFirst)
            .putString(KEY_VIEW_MODE, snapshot.defaultViewMode.name)
            .putInt(KEY_GRID_COLUMNS, snapshot.gridColumns)
            .putString(KEY_SORT_FIELD, snapshot.defaultSortField.name)
            .putString(KEY_SORT_ORDER, snapshot.defaultSortOrder.name)
            .putString(KEY_BOOKMARKS, gson.toJson(snapshot.bookmarks))
            .putString(KEY_FOLDER_PREFS, gson.toJson(snapshot.folderPrefs))
            .putString(KEY_FOLDER_COLORS, gson.toJson(snapshot.folderColors))
            .apply()
    }

    fun setThemeMode(mode: ThemeMode) = update { it.copy(themeMode = mode) }
    fun setUseDynamicColor(enabled: Boolean) = update { it.copy(useDynamicColor = enabled) }
    fun setAccentPreset(preset: AccentPreset) = update { it.copy(accentPreset = preset) }
    fun setShowHiddenFiles(show: Boolean) = update { it.copy(showHiddenFiles = show) }
    fun toggleHiddenFiles() = update { it.copy(showHiddenFiles = !it.showHiddenFiles) }
    fun setUseTrash(enabled: Boolean) = update { it.copy(useTrash = enabled) }
    fun setFoldersFirst(enabled: Boolean) = update { it.copy(foldersFirst = enabled) }
    fun setDefaultViewMode(mode: ViewMode) = update { it.copy(defaultViewMode = mode) }
    fun setGridColumns(cols: Int) = update { it.copy(gridColumns = cols.coerceIn(2, 5)) }
    fun setDefaultSort(field: SortField, order: SortOrder) =
        update { it.copy(defaultSortField = field, defaultSortOrder = order) }

    fun setFolderPreference(path: String, pref: FolderPreference) = update {
        val nextMap = it.folderPrefs.toMutableMap()
        nextMap[path] = pref
        it.copy(folderPrefs = nextMap)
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

    fun removeBookmark(path: String) = update {
        it.copy(bookmarks = it.bookmarks.filterNot { b -> b.path == path })
    }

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
        private const val KEY_USE_TRASH = "use_trash"
        private const val KEY_FOLDERS_FIRST = "folders_first"
        private const val KEY_VIEW_MODE = "view_mode"
        private const val KEY_GRID_COLUMNS = "grid_columns"
        private const val KEY_SORT_FIELD = "sort_field"
        private const val KEY_SORT_ORDER = "sort_order"
        private const val KEY_BOOKMARKS = "bookmarks"
        private const val KEY_FOLDER_PREFS = "folder_prefs"
        private const val KEY_FOLDER_COLORS = "folder_colors"
    }
}
