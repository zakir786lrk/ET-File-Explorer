package com.zakir786lrk.etfileexplorer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.zakir786lrk.etfileexplorer.core.archive.ZipEngine
import com.zakir786lrk.etfileexplorer.core.model.BrowserTab
import com.zakir786lrk.etfileexplorer.core.model.ClipboardMode
import com.zakir786lrk.etfileexplorer.core.model.ClipboardState
import com.zakir786lrk.etfileexplorer.core.model.FileCategory
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import com.zakir786lrk.etfileexplorer.core.model.FolderPreference
import com.zakir786lrk.etfileexplorer.core.model.OverlayScreen
import com.zakir786lrk.etfileexplorer.core.model.StorageVolumeInfo
import com.zakir786lrk.etfileexplorer.core.model.TabDestination
import com.zakir786lrk.etfileexplorer.core.model.TransferProgress
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import com.zakir786lrk.etfileexplorer.core.storage.IntentHelper
import com.zakir786lrk.etfileexplorer.ui.browser.BreadcrumbBar
import com.zakir786lrk.etfileexplorer.ui.browser.BrowserContent
import com.zakir786lrk.etfileexplorer.ui.components.BatchRenameDialog
import com.zakir786lrk.etfileexplorer.ui.components.ConfirmDialog
import com.zakir786lrk.etfileexplorer.ui.components.NewItemChoiceDialog
import com.zakir786lrk.etfileexplorer.ui.components.PropertiesDialog
import com.zakir786lrk.etfileexplorer.ui.components.TextInputDialog
import com.zakir786lrk.etfileexplorer.ui.components.ViewAndSortSheet
import com.zakir786lrk.etfileexplorer.ui.home.HomeScreen
import com.zakir786lrk.etfileexplorer.ui.search.SearchScreen
import com.zakir786lrk.etfileexplorer.ui.settings.SettingsScreen
import com.zakir786lrk.etfileexplorer.ui.theme.ETFileExplorerTheme
import com.zakir786lrk.etfileexplorer.ui.tools.AppManagerScreen
import com.zakir786lrk.etfileexplorer.ui.tools.BookmarksScreen
import com.zakir786lrk.etfileexplorer.ui.tools.CleanerScreen
import com.zakir786lrk.etfileexplorer.ui.tools.DiskAnalyzerScreen
import com.zakir786lrk.etfileexplorer.ui.tools.HistoryScreen
import com.zakir786lrk.etfileexplorer.ui.tools.LargeFilesScreen
import com.zakir786lrk.etfileexplorer.ui.tools.ServerPlaceholderScreen
import com.zakir786lrk.etfileexplorer.ui.tools.TrashScreen
import com.zakir786lrk.etfileexplorer.ui.tools.WindowsScreen
import com.zakir786lrk.etfileexplorer.ui.viewer.ImageViewerScreen
import com.zakir786lrk.etfileexplorer.ui.viewer.TextEditorScreen
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {

    private var accessVersion by mutableIntStateOf(0)

    private val legacyPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { accessVersion++ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            val needed = listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ).filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
            if (needed.isNotEmpty()) legacyPermLauncher.launch(needed.toTypedArray())
        }

        val app = application as ETApplication
        val shortcutPath = intent?.getStringExtra("et_open_path")
        val shortcutIsDir = intent?.getBooleanExtra("et_is_dir", true) ?: true

        setContent {
            val settings by app.preferences.state.collectAsState()
            ETFileExplorerTheme(
                themeMode = settings.themeMode,
                useDynamicColor = settings.useDynamicColor,
                accentPreset = settings.accentPreset
            ) {
                ETExplorerRoot(
                    app = app,
                    accessVersion = accessVersion,
                    launchPath = shortcutPath,
                    launchIsDir = shortcutIsDir
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        accessVersion++
    }
}

@Composable
private fun ETExplorerRoot(
    app: ETApplication,
    accessVersion: Int,
    launchPath: String?,
    launchIsDir: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val settings by app.preferences.state.collectAsState()
    val trashItems by app.trashManager.items.collectAsState()

    val primaryRoot = remember { app.storageEngine.primaryStoragePath() }
    var hasAllFilesAccess by remember { mutableStateOf(app.storageEngine.hasAllFilesAccess()) }
    var volumes by remember { mutableStateOf<List<StorageVolumeInfo>>(emptyList()) }

    var tabs by remember {
        mutableStateOf(
            listOf(
                BrowserTab(destination = TabDestination.Home, title = "Home", isLocked = true),
                BrowserTab(destination = TabDestination.Folder(primaryRoot), title = "Local")
            )
        )
    }
    var activeTabIndex by remember { mutableIntStateOf(0) }
    val activeTab = tabs.getOrElse(activeTabIndex) { tabs.first() }

    var entries by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var refreshTick by remember { mutableIntStateOf(0) }

    var selectedPaths by remember { mutableStateOf<Set<String>>(emptySet()) }
    var clipboard by remember { mutableStateOf<ClipboardState?>(null) }
    var transferProgress by remember { mutableStateOf<TransferProgress?>(null) }
    var overlay by remember { mutableStateOf<OverlayScreen>(OverlayScreen.None) }

    // Drawer accordion states (matches Screenshot 2)
    var drawerStorageOpen by remember { mutableStateOf(true) }
    var drawerBookmarksOpen by remember { mutableStateOf(false) }
    var drawerTypeOpen by remember { mutableStateOf(false) }
    var drawerToolsOpen by remember { mutableStateOf(false) }

    // Menus & dialogs
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showNewChoice by remember { mutableStateOf(false) }
    var showCreateFolder by remember { mutableStateOf(false) }
    var showCreateTextFile by remember { mutableStateOf(false) }
    var showCreateFile by remember { mutableStateOf(false) }
    var showViewSheet by remember { mutableStateOf(false) }
    var showJumpPath by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<FileEntry?>(null) }
    var showBatchRename by remember { mutableStateOf(false) }
    var propertiesTarget by remember { mutableStateOf<FileEntry?>(null) }
    var showMoreSelectMenu by remember { mutableStateOf(false) }
    var compressPrompt by remember { mutableStateOf(false) }
    var directTransferMode by remember { mutableStateOf<ClipboardMode?>(null) }

    val currentFolderPath = (activeTab.destination as? TabDestination.Folder)?.path
    val currentFolderPref = currentFolderPath?.let { settings.folderPrefs[it] }
    val viewMode = currentFolderPref?.viewMode ?: settings.defaultViewMode
    val iconScale = currentFolderPref?.iconScale ?: settings.defaultIconScale
    val sortField = currentFolderPref?.sortField ?: settings.defaultSortField
    val sortOrder = currentFolderPref?.sortOrder ?: settings.defaultSortOrder

    val primaryVolumeFraction = volumes.firstOrNull()?.usedFraction

    LaunchedEffect(accessVersion) {
        hasAllFilesAccess = app.storageEngine.hasAllFilesAccess()
        volumes = app.storageEngine.getStorageVolumes()
    }

    LaunchedEffect(launchPath) {
        if (!launchPath.isNullOrBlank() && launchIsDir && File(launchPath).exists()) {
            val dest = TabDestination.Folder(launchPath)
            tabs = tabs + BrowserTab(destination = dest, title = File(launchPath).name.ifEmpty { "Local" })
            activeTabIndex = tabs.lastIndex
        }
    }

    // Apply pinned-to-top sorting seamlessly on top of user's sort order
    fun applyPinnedOrder(list: List<FileEntry>): List<FileEntry> {
        if (settings.pinnedToTopPaths.isEmpty()) return list
        val pinned = list.filter { it.path in settings.pinnedToTopPaths }
        val rest = list.filterNot { it.path in settings.pinnedToTopPaths }
        return pinned + rest
    }

    LaunchedEffect(
        activeTab.destination,
        settings.showHiddenFiles,
        sortField,
        sortOrder,
        settings.foldersFirst,
        settings.pinnedToTopPaths,
        refreshTick,
        accessVersion
    ) {
        selectedPaths = emptySet()
        errorMessage = null
        when (val dest = activeTab.destination) {
            is TabDestination.Home -> {
                entries = emptyList()
                isLoading = false
            }
            is TabDestination.Folder -> {
                isLoading = true
                app.storageEngine.listDirectory(
                    path = dest.path,
                    showHidden = settings.showHiddenFiles,
                    sortField = sortField,
                    sortOrder = sortOrder,
                    foldersFirst = settings.foldersFirst
                ).onSuccess {
                    entries = applyPinnedOrder(it)
                    app.preferences.recordHistory(dest.path, File(dest.path).name.ifEmpty { "/" }, true, "")
                }.onFailure { err ->
                    entries = emptyList()
                    errorMessage = err.message ?: "Cannot open folder"
                }
                isLoading = false
            }
            is TabDestination.Category -> {
                isLoading = true
                entries = applyPinnedOrder(
                    app.storageEngine.listCategory(
                        category = dest.category,
                        showHidden = settings.showHiddenFiles,
                        sortField = sortField,
                        sortOrder = sortOrder
                    )
                )
                isLoading = false
            }
            is TabDestination.ZipArchive -> {
                isLoading = true
                ZipEngine.listZipEntries(dest.archivePath, dest.innerPath)
                    .onSuccess { entries = it }
                    .onFailure {
                        entries = emptyList()
                        errorMessage = it.message ?: "Unable to read archive"
                    }
                isLoading = false
            }
        }
    }

    fun titleForDestination(dest: TabDestination): String = when (dest) {
        TabDestination.Home -> "Home"
        is TabDestination.Folder -> if (dest.path == primaryRoot) "Local" else dest.path.substringAfterLast('/').ifEmpty { "/" }
        is TabDestination.Category -> dest.category.label
        is TabDestination.ZipArchive -> dest.archivePath.substringAfterLast('/')
    }

    fun navigateCurrentTab(dest: TabDestination) {
        tabs = tabs.mapIndexed { idx, tab ->
            if (idx == activeTabIndex) tab.copy(destination = dest, title = titleForDestination(dest)) else tab
        }
    }

    fun openInTab(dest: TabDestination, forceNew: Boolean = false) {
        if (forceNew || activeTab.destination == TabDestination.Home) {
            val existingIdx = tabs.indexOfFirst { it.destination == dest }
            if (!forceNew && existingIdx >= 0) {
                activeTabIndex = existingIdx
            } else {
                tabs = tabs + BrowserTab(destination = dest, title = titleForDestination(dest))
                activeTabIndex = tabs.lastIndex
            }
        } else {
            navigateCurrentTab(dest)
        }
    }

    fun openEntry(entry: FileEntry) {
        if (!entry.isZipEntry) {
            app.preferences.recordHistory(entry.path, entry.name, entry.isDirectory, entry.extension)
        }
        when {
            entry.isZipEntry && entry.isDirectory -> {
                navigateCurrentTab(TabDestination.ZipArchive(entry.zipContainerPath ?: return, entry.zipEntryPath ?: ""))
            }
            entry.isZipEntry -> Toast.makeText(context, "Extract ZIP to open inner files", Toast.LENGTH_SHORT).show()
            entry.isDirectory -> navigateCurrentTab(TabDestination.Folder(entry.path))
            FormatUtils.isZip(entry.extension) -> navigateCurrentTab(TabDestination.ZipArchive(entry.path, ""))
            FormatUtils.isImage(entry.extension) -> {
                val imgs = entries.filter { !it.isDirectory && !it.isZipEntry && FormatUtils.isImage(it.extension) }.map { it.path }
                overlay = OverlayScreen.ImageViewer(imgs.ifEmpty { listOf(entry.path) }, imgs.indexOf(entry.path).coerceAtLeast(0))
            }
            FormatUtils.isText(entry.extension) -> overlay = OverlayScreen.TextEditor(entry.path)
            else -> IntentHelper.openFile(context, entry.path, entry.mimeType)
        }
    }

    // Predictive back
    BackHandler(enabled = drawerState.isOpen || overlay != OverlayScreen.None || selectedPaths.isNotEmpty() || activeTab.destination != TabDestination.Home) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            overlay != OverlayScreen.None -> overlay = OverlayScreen.None
            selectedPaths.isNotEmpty() -> selectedPaths = emptySet()
            else -> when (val dest = activeTab.destination) {
                is TabDestination.ZipArchive -> {
                    val trimmed = dest.innerPath.trim('/')
                    if (trimmed.isEmpty()) navigateCurrentTab(TabDestination.Folder(File(dest.archivePath).parent ?: primaryRoot))
                    else navigateCurrentTab(TabDestination.ZipArchive(dest.archivePath, trimmed.substringBeforeLast('/', "")))
                }
                is TabDestination.Folder -> {
                    val parent = File(dest.path).parent
                    if (dest.path == primaryRoot || parent == null || dest.path == "/") activeTabIndex = 0
                    else navigateCurrentTab(TabDestination.Folder(parent))
                }
                is TabDestination.Category -> activeTabIndex = 0
                TabDestination.Home -> Unit
            }
        }
    }

    // Full-screen overlays
    when (val current = overlay) {
        OverlayScreen.None -> Unit
        OverlayScreen.Windows -> {
            WindowsScreen(
                tabs = tabs,
                activeTabIndex = activeTabIndex,
                onBack = { overlay = OverlayScreen.None },
                onSelectTab = { idx ->
                    activeTabIndex = idx
                    overlay = OverlayScreen.None
                },
                onToggleLock = { id ->
                    tabs = tabs.map { if (it.id == id) it.copy(isLocked = !it.isLocked) else it }
                },
                onCloseTab = { idx ->
                    if (tabs.size > 1) {
                        val next = tabs.toMutableList().apply { removeAt(idx) }
                        tabs = next
                        activeTabIndex = activeTabIndex.coerceAtMost(next.lastIndex)
                    }
                },
                onCloseAllUnlocked = {
                    val kept = tabs.filter { it.isLocked }.ifEmpty { listOf(tabs.first()) }
                    tabs = kept
                    activeTabIndex = activeTabIndex.coerceAtMost(kept.lastIndex)
                },
                onNewTab = {
                    tabs = tabs + BrowserTab(destination = TabDestination.Folder(primaryRoot), title = "Local")
                    activeTabIndex = tabs.lastIndex
                    overlay = OverlayScreen.None
                }
            )
            return
        }
        OverlayScreen.History -> {
            HistoryScreen(
                volumes = volumes,
                history = settings.history,
                onBack = { overlay = OverlayScreen.None },
                onClearHistory = { app.preferences.clearHistory() },
                onOpenPath = { path, isDir ->
                    overlay = OverlayScreen.None
                    if (isDir) openInTab(TabDestination.Folder(path))
                    else {
                        val f = File(path)
                        if (f.exists()) openEntry(app.storageEngine.toFileEntry(f))
                        else Toast.makeText(context, "File no longer exists", Toast.LENGTH_SHORT).show()
                    }
                }
            )
            return
        }
        is OverlayScreen.Search -> {
            SearchScreen(
                initialPath = current.initialPath,
                storageEngine = app.storageEngine,
                thumbnailCache = app.thumbnailCache,
                onBack = { overlay = OverlayScreen.None },
                onOpenEntry = {
                    overlay = OverlayScreen.None
                    openEntry(it)
                }
            )
            return
        }
        OverlayScreen.DiskAnalyzer -> {
            DiskAnalyzerScreen(
                storageEngine = app.storageEngine,
                onBack = { overlay = OverlayScreen.None },
                onOpenFolder = {
                    overlay = OverlayScreen.None
                    openInTab(TabDestination.Folder(it))
                }
            )
            return
        }
        OverlayScreen.LargeFiles -> {
            LargeFilesScreen(
                storageEngine = app.storageEngine,
                thumbnailCache = app.thumbnailCache,
                onBack = { overlay = OverlayScreen.None },
                onOpenEntry = {
                    overlay = OverlayScreen.None
                    openEntry(it)
                }
            )
            return
        }
        OverlayScreen.Cleaner -> {
            CleanerScreen(storageEngine = app.storageEngine, onBack = { overlay = OverlayScreen.None })
            return
        }
        OverlayScreen.AppManager -> {
            AppManagerScreen(storageEngine = app.storageEngine, onBack = { overlay = OverlayScreen.None })
            return
        }
        OverlayScreen.Trash -> {
            TrashScreen(items = trashItems, trashManager = app.trashManager, onBack = { overlay = OverlayScreen.None })
            return
        }
        OverlayScreen.Bookmarks -> {
            BookmarksScreen(
                bookmarks = settings.bookmarks,
                onBack = { overlay = OverlayScreen.None },
                onOpenFolder = {
                    overlay = OverlayScreen.None
                    openInTab(TabDestination.Folder(it))
                },
                onRemove = { app.preferences.removeBookmark(it) }
            )
            return
        }
        OverlayScreen.Settings -> {
            SettingsScreen(settings = settings, prefs = app.preferences, onBack = { overlay = OverlayScreen.None })
            return
        }
        is OverlayScreen.ImageViewer -> {
            ImageViewerScreen(paths = current.paths, initialIndex = current.initialIndex, onBack = { overlay = OverlayScreen.None })
            return
        }
        is OverlayScreen.TextEditor -> {
            TextEditorScreen(path = current.path, storageEngine = app.storageEngine, onBack = { overlay = OverlayScreen.None })
            return
        }
        is OverlayScreen.ServerPlaceholder -> {
            ServerPlaceholderScreen(mode = current.mode, onBack = { overlay = OverlayScreen.None })
            return
        }
    }

    // Drawer matching Screenshot 2 (clean collapsible accordion sections + inline hidden toggle)
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        Text(
                            "ET File Explorer",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "Everything · Fast · Zero ads",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    DrawerAccordionHeader("Storage", Icons.Rounded.SdStorage, drawerStorageOpen) {
                        drawerStorageOpen = !drawerStorageOpen
                    }
                    if (drawerStorageOpen) {
                        volumes.forEach { vol ->
                            DrawerSubItem(vol.label) {
                                openInTab(TabDestination.Folder(vol.path))
                                scope.launch { drawerState.close() }
                            }
                        }
                        DrawerSubItem("Device (/)") {
                            openInTab(TabDestination.Folder("/"))
                            scope.launch { drawerState.close() }
                        }
                    }

                    DrawerAccordionHeader("Bookmarks", Icons.Rounded.Bookmark, drawerBookmarksOpen) {
                        drawerBookmarksOpen = !drawerBookmarksOpen
                    }
                    if (drawerBookmarksOpen) {
                        if (settings.bookmarks.isEmpty()) {
                            DrawerSubItem("No bookmarks yet") { scope.launch { drawerState.close() } }
                        } else {
                            settings.bookmarks.forEach { bm ->
                                DrawerSubItem(bm.title) {
                                    openInTab(TabDestination.Folder(bm.path))
                                    scope.launch { drawerState.close() }
                                }
                            }
                        }
                    }

                    DrawerAccordionHeader("Type", Icons.Rounded.Layers, drawerTypeOpen) {
                        drawerTypeOpen = !drawerTypeOpen
                    }
                    if (drawerTypeOpen) {
                        FileCategory.entries.forEach { cat ->
                            DrawerSubItem(cat.label) {
                                openInTab(TabDestination.Category(cat))
                                scope.launch { drawerState.close() }
                            }
                        }
                    }

                    DrawerAccordionHeader("Tools", Icons.Rounded.Build, drawerToolsOpen) {
                        drawerToolsOpen = !drawerToolsOpen
                    }
                    if (drawerToolsOpen) {
                        DrawerSubItem("Disk Analyzer") { scope.launch { drawerState.close() }; overlay = OverlayScreen.DiskAnalyzer }
                        DrawerSubItem("Cleaner") { scope.launch { drawerState.close() }; overlay = OverlayScreen.Cleaner }
                        DrawerSubItem("Large Files") { scope.launch { drawerState.close() }; overlay = OverlayScreen.LargeFiles }
                        DrawerSubItem("App Manager") { scope.launch { drawerState.close() }; overlay = OverlayScreen.AppManager }
                        DrawerSubItem(if (trashItems.isNotEmpty()) "Recycle Bin (${trashItems.size})" else "Recycle Bin") {
                            scope.launch { drawerState.close() }; overlay = OverlayScreen.Trash
                        }
                        DrawerSubItem("History") { scope.launch { drawerState.close() }; overlay = OverlayScreen.History }
                        DrawerSubItem("View on PC (FTP)") {
                            scope.launch { drawerState.close() }; overlay = OverlayScreen.ServerPlaceholder("FTP Server (View on PC)")
                        }
                        DrawerSubItem("HTTP Share") {
                            scope.launch { drawerState.close() }; overlay = OverlayScreen.ServerPlaceholder("HTTP File Server")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 6.dp))

                    // Inline "Show hidden files" switch row (Screenshot 2)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { app.preferences.toggleHiddenFiles() }
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (settings.showHiddenFiles) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(18.dp))
                        Text("Show hidden files", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Switch(checked = settings.showHiddenFiles, onCheckedChange = { app.preferences.setShowHiddenFiles(it) })
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                scope.launch { drawerState.close() }
                                overlay = OverlayScreen.Settings
                            }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(18.dp))
                        Text("Settings", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .statusBarsPadding()
                ) {
                    if (selectedPaths.isNotEmpty()) {
                        // Multi-select Top App Bar matching Screenshot 11: [✕] 1/69 ... [Select All] [Invert]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { selectedPaths = emptySet() }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Cancel selection")
                            }
                            Text(
                                text = "${selectedPaths.size}/${entries.size}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                selectedPaths = if (selectedPaths.size == entries.size) emptySet()
                                else entries.map { it.path }.toSet()
                            }) {
                                Icon(Icons.Rounded.CheckBox, contentDescription = "Select all")
                            }
                            IconButton(onClick = {
                                selectedPaths = entries.map { it.path }.filterNot { it in selectedPaths }.toSet()
                            }) {
                                Icon(Icons.Rounded.SwapVert, contentDescription = "Invert selection")
                            }
                        }
                    } else {
                        // Single Compact Top App Bar matching Screenshots 1 & 3
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Rounded.Menu, contentDescription = "Menu")
                            }

                            LazyRow(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                itemsIndexed(tabs) { idx, tab ->
                                    val selected = idx == activeTabIndex
                                    val isHome = tab.destination == TabDestination.Home
                                    if (selected) {
                                        Row(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                                .clickable { overlay = OverlayScreen.Windows }
                                                .padding(start = 12.dp, end = if (!isHome && tabs.size > 1) 6.dp else 12.dp, top = 7.dp, bottom = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (isHome) Icons.Rounded.Home else Icons.Rounded.SdStorage,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = tab.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (!isHome && tabs.size > 1) {
                                                Spacer(Modifier.width(6.dp))
                                                Icon(
                                                    Icons.Rounded.Close,
                                                    contentDescription = "Close tab",
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clip(CircleShape)
                                                        .clickable {
                                                            val next = tabs.toMutableList().apply { removeAt(idx) }
                                                            tabs = next
                                                            if (activeTabIndex >= next.size) activeTabIndex = next.lastIndex
                                                        }
                                                )
                                            }
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .clickable { activeTabIndex = idx },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isHome) Icons.Rounded.Home else Icons.Rounded.SdStorage,
                                                contentDescription = tab.title,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            IconButton(onClick = { overlay = OverlayScreen.Search(currentFolderPath ?: primaryRoot) }) {
                                Icon(Icons.Rounded.Search, contentDescription = "Search")
                            }

                            Box {
                                IconButton(onClick = { showOverflowMenu = true }) {
                                    Icon(Icons.Rounded.MoreVert, contentDescription = "Menu")
                                }
                                // Overflow menu matching Screenshot 4
                                DropdownMenu(expanded = showOverflowMenu, onDismissRequest = { showOverflowMenu = false }) {
                                    DropdownMenuItem(
                                        text = { Text("New") },
                                        leadingIcon = { Icon(Icons.Rounded.Add, null) },
                                        enabled = currentFolderPath != null,
                                        onClick = { showOverflowMenu = false; showNewChoice = true }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Refresh") },
                                        leadingIcon = { Icon(Icons.Rounded.Refresh, null) },
                                        onClick = { showOverflowMenu = false; refreshTick++ }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("View") },
                                        leadingIcon = { Icon(Icons.Rounded.ListAlt, null) },
                                        onClick = { showOverflowMenu = false; showViewSheet = true }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Windows") },
                                        leadingIcon = { Icon(Icons.Rounded.FilterNone, null) },
                                        onClick = { showOverflowMenu = false; overlay = OverlayScreen.Windows }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Analyze") },
                                        leadingIcon = { Icon(Icons.Rounded.PieChart, null) },
                                        onClick = { showOverflowMenu = false; overlay = OverlayScreen.DiskAnalyzer }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("History") },
                                        leadingIcon = { Icon(Icons.Rounded.History, null) },
                                        onClick = { showOverflowMenu = false; overlay = OverlayScreen.History }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Close other pages") },
                                        leadingIcon = { Icon(Icons.Rounded.Close, null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            val kept = tabs.filterIndexed { idx, tab -> idx == activeTabIndex || tab.isLocked }
                                            activeTabIndex = kept.indexOfFirst { it.id == activeTab.id }.coerceAtLeast(0)
                                            tabs = kept
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Breadcrumb + Pie-chart pill (matches Screenshots 3, 8, 9, 11)
                    when (val dest = activeTab.destination) {
                        is TabDestination.Folder -> BreadcrumbBar(
                            path = dest.path,
                            usedFraction = primaryVolumeFraction,
                            onSegmentClick = { navigateCurrentTab(TabDestination.Folder(it)) },
                            onEditPathClick = { showJumpPath = true },
                            onPieClick = { overlay = OverlayScreen.DiskAnalyzer }
                        )
                        is TabDestination.Category -> BreadcrumbBar(
                            path = "",
                            usedFraction = primaryVolumeFraction,
                            labelPrefix = "Library  >  ${dest.category.label}",
                            onSegmentClick = {},
                            onEditPathClick = { showJumpPath = true },
                            onPieClick = { overlay = OverlayScreen.DiskAnalyzer }
                        )
                        is TabDestination.ZipArchive -> BreadcrumbBar(
                            path = "",
                            usedFraction = null,
                            labelPrefix = "ZIP  >  ${dest.archivePath.substringAfterLast('/')}" +
                                if (dest.innerPath.isNotEmpty()) " / ${dest.innerPath.trimEnd('/')}" else "",
                            onSegmentClick = {},
                            onEditPathClick = {
                                val outDir = File(dest.archivePath).parentFile?.let {
                                    File(it, File(dest.archivePath).nameWithoutExtension)
                                } ?: return@BreadcrumbBar
                                scope.launch {
                                    ZipEngine.extractZip(dest.archivePath, outDir).onSuccess { count ->
                                        Toast.makeText(context, "Extracted $count file(s)", Toast.LENGTH_SHORT).show()
                                        navigateCurrentTab(TabDestination.Folder(outDir.absolutePath))
                                    }.onFailure { Toast.makeText(context, it.message ?: "Extract failed", Toast.LENGTH_SHORT).show() }
                                }
                            },
                            onPieClick = {}
                        )
                        TabDestination.Home -> Unit
                    }

                    val prog = transferProgress
                    if (prog != null && prog.isRunning) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "${prog.title}: ${prog.currentFile} (${prog.processedItems}/${prog.totalItems})",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            val pct = if (prog.totalBytes > 0L) prog.processedBytes.toFloat() / prog.totalBytes.toFloat() else 0f
                            LinearProgressIndicator(progress = { pct.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            },
            bottomBar = {
                val cb = clipboard
                if (selectedPaths.isNotEmpty()) {
                    // Contextual Bottom Action Bar matching Screenshot 11
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BottomBarAction("Copy", Icons.Rounded.ContentCopy) {
                                clipboard = ClipboardState(ClipboardMode.COPY, selectedPaths.toList())
                                selectedPaths = emptySet()
                                Toast.makeText(context, "Copied — open target folder to Paste", Toast.LENGTH_SHORT).show()
                            }
                            BottomBarAction("Cut", Icons.Rounded.ContentCut) {
                                clipboard = ClipboardState(ClipboardMode.CUT, selectedPaths.toList())
                                selectedPaths = emptySet()
                                Toast.makeText(context, "Cut — open target folder to Paste", Toast.LENGTH_SHORT).show()
                            }
                            BottomBarAction("Delete", Icons.Rounded.DeleteOutline) { showDeleteConfirm = true }
                            BottomBarAction("Rename", Icons.Rounded.DriveFileRenameOutline) {
                                if (selectedPaths.size == 1) renameTarget = entries.firstOrNull { it.path in selectedPaths }
                                else showBatchRename = true
                            }
                            Box {
                                BottomBarAction("More", Icons.Rounded.MoreVert) { showMoreSelectMenu = true }
                                // Matches Screenshot 12 (respecting user's drops!)
                                DropdownMenu(expanded = showMoreSelectMenu, onDismissRequest = { showMoreSelectMenu = false }) {
                                    val targets = entries.filter { it.path in selectedPaths }
                                    val allPinned = targets.isNotEmpty() && targets.all { it.path in settings.pinnedToTopPaths }
                                    DropdownMenuItem(
                                        text = { Text("Hide") },
                                        leadingIcon = { Icon(Icons.Rounded.VisibilityOff, null) },
                                        onClick = {
                                            showMoreSelectMenu = false
                                            scope.launch {
                                                app.storageEngine.toggleHiddenNames(selectedPaths.toList()).onSuccess {
                                                    selectedPaths = emptySet()
                                                    refreshTick++
                                                }
                                            }
                                        }
                                    )
                                    if (targets.size == 1) {
                                        val single = targets.first()
                                        DropdownMenuItem(
                                            text = { Text("Add to desktop") },
                                            leadingIcon = { Icon(Icons.Rounded.AddToHomeScreen, null) },
                                            onClick = {
                                                showMoreSelectMenu = false
                                                IntentHelper.pinToDesktop(context, single.path, single.name, single.isDirectory)
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Share") },
                                        leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                                        onClick = {
                                            showMoreSelectMenu = false
                                            IntentHelper.shareFiles(context, selectedPaths.toList())
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Add to favorite") },
                                        leadingIcon = { Icon(Icons.Rounded.FavoriteBorder, null) },
                                        onClick = {
                                            showMoreSelectMenu = false
                                            app.preferences.addBookmarks(targets.filter { it.isDirectory }.map { it.name to it.path })
                                            Toast.makeText(context, "Added to Bookmarks", Toast.LENGTH_SHORT).show()
                                            selectedPaths = emptySet()
                                        }
                                    )
                                    if (currentFolderPath != null) {
                                        DropdownMenuItem(
                                            text = { Text("Compress") },
                                            leadingIcon = { Icon(Icons.Rounded.FolderZip, null) },
                                            onClick = {
                                                showMoreSelectMenu = false
                                                compressPrompt = true
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text(if (allPinned) "Cancel pin to top" else "Pin to top") },
                                        leadingIcon = { Icon(Icons.Rounded.VerticalAlignTop, null) },
                                        onClick = {
                                            showMoreSelectMenu = false
                                            app.preferences.togglePinToTop(selectedPaths)
                                            selectedPaths = emptySet()
                                        }
                                    )
                                    if (targets.size == 1) {
                                        DropdownMenuItem(
                                            text = { Text("Properties") },
                                            leadingIcon = { Icon(Icons.Rounded.Info, null) },
                                            onClick = {
                                                showMoreSelectMenu = false
                                                propertiesTarget = targets.first()
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Move to") },
                                        leadingIcon = { Icon(Icons.Rounded.DriveFileMove, null) },
                                        onClick = {
                                            showMoreSelectMenu = false
                                            directTransferMode = ClipboardMode.CUT
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Copy to") },
                                        leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                                        onClick = {
                                            showMoreSelectMenu = false
                                            directTransferMode = ClipboardMode.COPY
                                        }
                                    )
                                }
                            }
                        }
                    }
                } else if (cb != null && currentFolderPath != null) {
                    // Clean Paste / Cancel bar ONLY while clipboard has items
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BottomBarAction("Cancel", Icons.Rounded.Close) { clipboard = null }
                            BottomBarAction("Paste (${cb.paths.size})", Icons.Rounded.ContentPaste) {
                                scope.launch {
                                    app.storageEngine.copyOrMove(
                                        sourcePaths = cb.paths,
                                        destDirPath = currentFolderPath,
                                        move = cb.mode == ClipboardMode.CUT,
                                        onProgress = { transferProgress = it }
                                    ).onSuccess { count ->
                                        Toast.makeText(context, "${if (cb.mode == ClipboardMode.CUT) "Moved" else "Copied"} $count item(s)", Toast.LENGTH_SHORT).show()
                                        if (cb.mode == ClipboardMode.CUT) clipboard = null
                                        refreshTick++
                                    }.onFailure { err ->
                                        Toast.makeText(context, err.message ?: "Operation failed", Toast.LENGTH_LONG).show()
                                    }
                                    transferProgress = null
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (activeTab.destination == TabDestination.Home) {
                    HomeScreen(
                        volumes = volumes,
                        bookmarks = settings.bookmarks,
                        trashCount = trashItems.size,
                        hasAllFilesAccess = hasAllFilesAccess,
                        collapsedSections = settings.collapsedHomeSections,
                        onToggleSection = { app.preferences.toggleHomeSection(it) },
                        onRequestAccess = { IntentHelper.openAllFilesAccessSettings(context) },
                        onOpenFolder = { openInTab(TabDestination.Folder(it)) },
                        onOpenCategory = { openInTab(TabDestination.Category(it)) },
                        onOpenOverlay = { overlay = it }
                    )
                } else {
                    BrowserContent(
                        entries = entries,
                        selectedPaths = selectedPaths,
                        pinnedPaths = settings.pinnedToTopPaths,
                        viewMode = viewMode,
                        iconScale = iconScale,
                        folderColors = settings.folderColors,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        thumbnailCache = app.thumbnailCache,
                        onItemClick = { entry ->
                            if (selectedPaths.isNotEmpty()) {
                                selectedPaths = if (entry.path in selectedPaths) selectedPaths - entry.path else selectedPaths + entry.path
                            } else {
                                openEntry(entry)
                            }
                        },
                        onItemLongClick = { entry ->
                            if (!entry.isZipEntry) {
                                selectedPaths = if (entry.path in selectedPaths) selectedPaths - entry.path else selectedPaths + entry.path
                            }
                        },
                        onToggleSelect = { entry ->
                            if (!entry.isZipEntry) {
                                selectedPaths = if (entry.path in selectedPaths) selectedPaths - entry.path else selectedPaths + entry.path
                            }
                        }
                    )
                }
            }
        }
    }

    // New choice dialog (Screenshot 5)
    if (showNewChoice) {
        NewItemChoiceDialog(
            onDismiss = { showNewChoice = false },
            onSelectFolder = { showNewChoice = false; showCreateFolder = true },
            onSelectTextFile = { showNewChoice = false; showCreateTextFile = true },
            onSelectFile = { showNewChoice = false; showCreateFile = true }
        )
    }

    // View & Sort Bottom Sheet (Screenshot 6)
    if (showViewSheet) {
        ViewAndSortSheet(
            currentViewMode = viewMode,
            currentIconScale = iconScale,
            currentSortField = sortField,
            currentSortOrder = sortOrder,
            showHiddenFiles = settings.showHiddenFiles,
            onDismiss = { showViewSheet = false },
            onChange = { vm, scale, sf, so, all ->
                val targetPath = currentFolderPath ?: primaryRoot
                app.preferences.setFolderPreference(
                    path = targetPath,
                    pref = FolderPreference(vm, scale, sf, so),
                    applyToAll = all || currentFolderPath == null
                )
            },
            onToggleHidden = { app.preferences.setShowHiddenFiles(it) }
        )
    }

    if (showCreateFolder && currentFolderPath != null) {
        TextInputDialog("New Folder", label = "Folder name", confirmLabel = "Create", onDismiss = { showCreateFolder = false }) { name ->
            showCreateFolder = false
            scope.launch {
                app.storageEngine.createFolder(currentFolderPath, name).onSuccess { refreshTick++ }
                    .onFailure { Toast.makeText(context, it.message ?: "Failed", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    if (showCreateTextFile && currentFolderPath != null) {
        TextInputDialog("New Text File", initialValue = "note.txt", label = "File name", confirmLabel = "Create", onDismiss = { showCreateTextFile = false }) { raw ->
            showCreateTextFile = false
            val name = if (raw.contains('.')) raw else "$raw.txt"
            scope.launch {
                app.storageEngine.createFile(currentFolderPath, name).onSuccess { file ->
                    refreshTick++
                    overlay = OverlayScreen.TextEditor(file.absolutePath)
                }.onFailure { Toast.makeText(context, it.message ?: "Failed", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    if (showCreateFile && currentFolderPath != null) {
        TextInputDialog("New File", initialValue = "", label = "File name", confirmLabel = "Create", onDismiss = { showCreateFile = false }) { name ->
            showCreateFile = false
            scope.launch {
                app.storageEngine.createFile(currentFolderPath, name).onSuccess { refreshTick++ }
                    .onFailure { Toast.makeText(context, it.message ?: "Failed", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    renameTarget?.let { target ->
        TextInputDialog("Rename", initialValue = target.name, label = "New name", confirmLabel = "Rename", onDismiss = { renameTarget = null }) { newName ->
            renameTarget = null
            scope.launch {
                app.storageEngine.rename(target.path, newName).onSuccess {
                    selectedPaths = emptySet()
                    refreshTick++
                }.onFailure { Toast.makeText(context, it.message ?: "Rename failed", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    directTransferMode?.let { mode ->
        TextInputDialog(
            title = if (mode == ClipboardMode.CUT) "Move to Path" else "Copy to Path",
            initialValue = currentFolderPath ?: primaryRoot,
            label = "Destination folder",
            confirmLabel = if (mode == ClipboardMode.CUT) "Move" else "Copy",
            onDismiss = { directTransferMode = null }
        ) { dest ->
            directTransferMode = null
            val targets = selectedPaths.toList()
            selectedPaths = emptySet()
            scope.launch {
                app.storageEngine.copyOrMove(targets, dest, move = mode == ClipboardMode.CUT, onProgress = { transferProgress = it })
                    .onSuccess { count ->
                        Toast.makeText(context, "${if (mode == ClipboardMode.CUT) "Moved" else "Copied"} $count item(s)", Toast.LENGTH_SHORT).show()
                        refreshTick++
                    }.onFailure { Toast.makeText(context, it.message ?: "Failed", Toast.LENGTH_LONG).show() }
                transferProgress = null
            }
        }
    }

    if (showBatchRename) {
        BatchRenameDialog(entries.filter { it.path in selectedPaths }, onDismiss = { showBatchRename = false }) { pairs ->
            showBatchRename = false
            scope.launch {
                app.storageEngine.batchRename(pairs).onSuccess { count ->
                    Toast.makeText(context, "Renamed $count item(s)", Toast.LENGTH_SHORT).show()
                    selectedPaths = emptySet()
                    refreshTick++
                }
            }
        }
    }

    if (compressPrompt && currentFolderPath != null) {
        TextInputDialog("Compress to ZIP", initialValue = "archive.zip", label = "Archive name", confirmLabel = "Compress", onDismiss = { compressPrompt = false }) { raw ->
            compressPrompt = false
            val name = if (raw.endsWith(".zip", true)) raw else "$raw.zip"
            scope.launch {
                ZipEngine.createZip(selectedPaths.map { File(it) }, File(currentFolderPath, name))
                    .onSuccess { count ->
                        Toast.makeText(context, "Created $name ($count files)", Toast.LENGTH_SHORT).show()
                        selectedPaths = emptySet()
                        refreshTick++
                    }.onFailure { Toast.makeText(context, it.message ?: "ZIP failed", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    if (showDeleteConfirm) {
        val count = selectedPaths.size
        val toTrash = settings.useTrash
        ConfirmDialog(
            title = if (toTrash) "Move to Recycle Bin?" else "Delete permanently?",
            message = if (toTrash) "Move $count item(s) to Recycle Bin?" else "Permanently delete $count item(s)?",
            confirmLabel = if (toTrash) "Delete" else "Delete",
            onDismiss = { showDeleteConfirm = false }
        ) {
            showDeleteConfirm = false
            val targets = selectedPaths.toList()
            selectedPaths = emptySet()
            scope.launch {
                val res = if (toTrash) app.trashManager.moveToTrash(targets) else app.storageEngine.deletePermanently(targets)
                res.onSuccess {
                    Toast.makeText(context, if (toTrash) "Moved to Recycle Bin" else "Deleted $it item(s)", Toast.LENGTH_SHORT).show()
                    refreshTick++
                }.onFailure { Toast.makeText(context, it.message ?: "Delete failed", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    if (showJumpPath) {
        TextInputDialog("Go to Path", initialValue = currentFolderPath ?: primaryRoot, label = "Directory path", confirmLabel = "Open", onDismiss = { showJumpPath = false }) { target ->
            showJumpPath = false
            openInTab(TabDestination.Folder(target))
        }
    }

    propertiesTarget?.let { PropertiesDialog(it, app.storageEngine) { propertiesTarget = null } }
}

@Composable
private fun DrawerAccordionHeader(
    label: String,
    icon: ImageVector,
    expanded: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(18.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(
            if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DrawerSubItem(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(start = 62.dp, end = 20.dp, top = 10.dp, bottom = 10.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun BottomBarAction(label: String, icon: ImageVector, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}
