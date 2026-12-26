package com.zakir786lrk.etfileexplorer.core.model

import java.util.UUID

enum class FileCategory(val label: String) {
    IMAGES("Images"),
    VIDEOS("Videos"),
    AUDIO("Audio"),
    APPS("Apps"),
    APKS("APKs"),
    DOCUMENTS("Documents"),
    ARCHIVES("Compressed"),
    DOWNLOADS("Downloads"),
    RECENT("New Files")
}

enum class DocSubFilter(val label: String, val extensions: Set<String>) {
    DOC("DOC", setOf("doc", "docx", "rtf", "odt")),
    XLS("XLS", setOf("xls", "xlsx", "csv", "ods")),
    PPT("PPT", setOf("ppt", "pptx", "odp")),
    PDF("PDF", setOf("pdf")),
    TXT("TXT", setOf("txt", "md", "log", "json", "xml", "yaml", "yml", "ini", "kt", "java", "py", "js", "html", "css", "sh")),
    EBOOK("EBOOK", setOf("epub", "mobi", "azw3", "fb2", "djvu"))
}

enum class SortField(val label: String) {
    NAME("Name"),
    TYPE("Type"),
    SIZE("Size"),
    DATE("Date")
}

enum class SortOrder(val label: String) {
    ASC("Ascending"),
    DESC("Descending")
}

enum class ViewMode(val label: String) {
    GRID("Grid"),
    COMPACT("Compact"),
    LIST("List")
}

enum class IconScale(val label: String) {
    BIGGER("Bigger"),
    MEDIUM("Medium"),
    SMALLER("Smaller")
}

enum class ClipboardMode {
    COPY, CUT
}

enum class ConflictAction {
    OVERWRITE, SKIP, RENAME, OVERWRITE_IF_NEWER
}

data class FileEntry(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val size: Long,
    val lastModified: Long,
    val extension: String,
    val mimeType: String,
    val isHidden: Boolean,
    val permissions: String = "",
    val isSymlink: Boolean = false,
    val symlinkTarget: String? = null,
    val childCount: Int? = null,
    val isZipEntry: Boolean = false,
    val zipContainerPath: String? = null,
    val zipEntryPath: String? = null
)

data class StorageVolumeInfo(
    val id: String,
    val label: String,
    val path: String,
    val totalBytes: Long,
    val freeBytes: Long,
    val isRemovable: Boolean
) {
    val usedBytes: Long get() = (totalBytes - freeBytes).coerceAtLeast(0L)
    val usedFraction: Float
        get() = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

data class BookmarkItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val path: String,
    val colorHex: Long? = null
)

data class HistoryItem(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val extension: String,
    val visitedAt: Long
)

data class ClipboardState(
    val mode: ClipboardMode,
    val paths: List<String>
)

data class FolderPreference(
    val viewMode: ViewMode? = null,
    val iconScale: IconScale? = null,
    val sortField: SortField? = null,
    val sortOrder: SortOrder? = null
)

data class TrashItem(
    val id: String = UUID.randomUUID().toString(),
    val originalPath: String,
    val trashPath: String,
    val name: String,
    val isDirectory: Boolean,
    val size: Long,
    val deletedAt: Long
)

data class TransferProgress(
    val title: String,
    val currentFile: String,
    val processedItems: Int,
    val totalItems: Int,
    val processedBytes: Long,
    val totalBytes: Long,
    val isRunning: Boolean
)

data class AppInfoEntry(
    val packageName: String,
    val label: String,
    val versionName: String,
    val versionCode: Long,
    val sourceDir: String,
    val splitSourceDirs: List<String>,
    val sizeBytes: Long,
    val firstInstallTime: Long,
    val lastUpdateTime: Long,
    val isSystemApp: Boolean
)

data class ApkMetadata(
    val label: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val isInstalled: Boolean,
    val installedVersionName: String? = null,
    val installedVersionCode: Long? = null
)

data class ApkFileEntry(
    val path: String,
    val fileName: String,
    val sizeBytes: Long,
    val lastModified: Long,
    val extension: String,
    val metadata: ApkMetadata?
)

sealed interface UndoAction {
    data class Rename(val currentPath: String, val oldName: String) : UndoAction
    data class Move(val destPaths: List<String>, val originalParentPath: String) : UndoAction
    data class Trash(val trashItemIds: List<String>) : UndoAction
}

data class DiskUsageNode(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val itemCount: Int
)

data class TempItem(
    val path: String,
    val name: String,
    val reason: String,
    val sizeBytes: Long,
    val isDirectory: Boolean
)

data class SearchFilters(
    val query: String = "",
    val includeHidden: Boolean = false,
    val searchContent: Boolean = false,
    val useRegex: Boolean = false,
    val category: FileCategory? = null,
    val minSizeBytes: Long = 0L,
    val maxAgeDays: Int? = null
)

sealed interface TabDestination {
    data object Home : TabDestination
    data class Folder(val path: String) : TabDestination
    data class SafFolder(val uri: String, val label: String) : TabDestination
    data class Category(val category: FileCategory) : TabDestination
    data class ZipArchive(val archivePath: String, val innerPath: String = "") : TabDestination
}

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val destination: TabDestination,
    val title: String,
    val isLocked: Boolean = false
)

sealed interface OverlayScreen {
    data object None : OverlayScreen
    data object Windows : OverlayScreen
    data object History : OverlayScreen
    data class Search(val initialPath: String) : OverlayScreen
    data object DiskAnalyzer : OverlayScreen
    data object DuplicateFinder : OverlayScreen
    data object LargeFiles : OverlayScreen
    data object Cleaner : OverlayScreen
    data object AppManager : OverlayScreen
    data object Trash : OverlayScreen
    data object Bookmarks : OverlayScreen
    data object Settings : OverlayScreen
    data class ImageViewer(val paths: List<String>, val initialIndex: Int) : OverlayScreen
    data class TextEditor(val path: String) : OverlayScreen
    data class Properties(val entry: FileEntry) : OverlayScreen
    data class ServerPlaceholder(val mode: String) : OverlayScreen
}
