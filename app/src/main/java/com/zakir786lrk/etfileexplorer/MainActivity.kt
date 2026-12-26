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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Http
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.zakir786lrk.etfileexplorer.ui.components.FolderColorDialog
import com.zakir786lrk.etfileexplorer.ui.components.PropertiesDialog
import com.zakir786lrk.etfileexplorer.ui.components.SortAndViewDialog
import com.zakir786lrk.etfileexplorer.ui.components.TextInputDialog
import com.zakir786lrk.etfileexplorer.ui.home.HomeScreen
import com.zakir786lrk.etfileexplorer.ui.search.SearchScreen
import com.zakir786lrk.etfileexplorer.ui.settings.SettingsScreen
import com.zakir786lrk.etfileexplorer.ui.theme.ETFileExplorerTheme
import com.zakir786lrk.etfileexplorer.ui.tools.AppManagerScreen
import com.zakir786lrk.etfileexplorer.ui.tools.BookmarksScreen
import com.zakir786lrk.etfileexplorer.ui.tools.CleanerScreen
import com.zakir786lrk.etfileexplorer.ui.tools.DiskAnalyzerScreen
import com.zakir786lrk.etfileexplorer.ui.tools.LargeFilesScreen
import com.zakir786lrk.etfileexplorer.ui.tools.ServerPlaceholderScreen
import com.zakir786lrk.etfileexplorer.ui.tools.TrashScreen
import com.zakir786lrk.etfileexplorer.ui.viewer.ImageViewerScreen
import com.zakir786lrk.etfileexplorer.ui.viewer.TextEditorScreen
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {

    private var accessVersion by mutableIntStateOf(0)

    private val legacyPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        accessVersion++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            val needed = listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ).filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
            if (needed.isNotEmpty()) {
                legacyPermLauncher.launch(needed.toTypedArray())
            }
        }

        val app = application as ETApplication
        val sharedNote = if (intent?.action == Intent.ACTION_SEND) {
            intent.getStringExtra(Intent.EXTRA_TEXT)
        } else null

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
                    sharedText = sharedNote
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        accessVersion++
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ETExplorerRoot(
    app: ETApplication,
    accessVersion: Int,
    sharedText: String?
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
                BrowserTab(destination = TabDestination.Home, title = "Home"),
                BrowserTab(destination = TabDestination.Folder(primaryRoot), title = "Internal")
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

    // Dialog states
    var showNewMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showCreateFolder by remember { mutableStateOf(false) }
    var showCreateFile by remember { mutableStateOf(false) }
    var showSortView by remember { mutableStateOf(false) }
    var showJumpPath by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<FileEntry?>(null) }
    var showBatchRename by remember { mutableStateOf(false) }
    var propertiesTarget by remember { mutableStateOf<FileEntry?>(null) }
    var colorTarget by remember { mutableStateOf<FileEntry?>(null) }
    var itemMenuTarget by remember { mutableStateOf<FileEntry?>(null) }
    var compressPrompt by remember { mutableStateOf(false) }

    val currentFolderPath = (activeTab.destination as? TabDestination.Folder)?.path
    val currentFolderPref = currentFolderPath?.let { settings.folderPrefs[it] }
    val viewMode = currentFolderPref?.viewMode ?: settings.defaultViewMode
    val sortField = currentFolderPref?.sortField ?: settings.defaultSortField
    val sortOrder = currentFolderPref?.sortOrder ?: settings.defaultSortOrder

    LaunchedEffect(accessVersion) {
        hasAllFilesAccess = app.storageEngine.hasAllFilesAccess()
        volumes = app.storageEngine.getStorageVolumes()
    }

    LaunchedEffect(sharedText) {
        if (!sharedText.isNullOrBlank()) {
            Toast.makeText(context, "Received shared content — browse to a folder to save", Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(activeTab.destination, settings.showHiddenFiles, sortField, sortOrder, settings.foldersFirst, refreshTick, accessVersion) {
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
                    entries = it
                }.onFailure { err ->
                    entries = emptyList()
                    errorMessage = err.message ?: "Cannot open folder"
                }
                isLoading = false
            }
            is TabDestination.Category -> {
                isLoading = true
                entries = app.storageEngine.listCategory(
                    category = dest.category,
                    showHidden = settings.showHiddenFiles,
                    sortField = sortField,
                    sortOrder = sortOrder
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
        is TabDestination.Folder -> {
            if (dest.path == primaryRoot) "Internal"
            else dest.path.substringAfterLast('/').ifEmpty { "/" }
        }
        is TabDestination.Category -> dest.category.label
        is TabDestination.ZipArchive -> dest.archivePath.substringAfterLast('/')
    }

    fun navigateCurrentTab(dest: TabDestination) {
        tabs = tabs.mapIndexed { idx, tab ->
            if (idx == activeTabIndex) tab.copy(destination = dest, title = titleForDestination(dest)) else tab
        }
    }

    fun openInNewOrCurrentTab(dest: TabDestination, newTab: Boolean = false) {
        if (newTab || activeTab.destination == TabDestination.Home) {
            val newItem = BrowserTab(destination = dest, title = titleForDestination(dest))
            tabs = tabs + newItem
            activeTabIndex = tabs.lastIndex
        } else {
            navigateCurrentTab(dest)
        }
    }

    fun openEntry(entry: FileEntry) {
        when {
            entry.isZipEntry && entry.isDirectory -> {
                val archive = entry.zipContainerPath ?: return
                val inner = entry.zipEntryPath ?: ""
                navigateCurrentTab(TabDestination.ZipArchive(archive, inner))
            }
            entry.isZipEntry -> {
                Toast.makeText(context, "Use Extract to open files inside ZIP", Toast.LENGTH_SHORT).show()
            }
            entry.isDirectory -> navigateCurrentTab(TabDestination.Folder(entry.path))
            FormatUtils.isZip(entry.extension) -> navigateCurrentTab(TabDestination.ZipArchive(entry.path, ""))
            FormatUtils.isImage(entry.extension) -> {
                val imagePaths = entries.filter { !it.isDirectory && !it.isZipEntry && FormatUtils.isImage(it.extension) }.map { it.path }
                val idx = imagePaths.indexOf(entry.path).coerceAtLeast(0)
                overlay = OverlayScreen.ImageViewer(imagePaths.ifEmpty { listOf(entry.path) }, idx)
            }
            FormatUtils.isText(entry.extension) -> {
                overlay = OverlayScreen.TextEditor(entry.path)
            }
            else -> IntentHelper.openFile(context, entry.path, entry.mimeType)
        }
    }

    // Back navigation
    BackHandler(enabled = drawerState.isOpen || overlay != OverlayScreen.None || selectedPaths.isNotEmpty() || activeTab.destination != TabDestination.Home) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            overlay != OverlayScreen.None -> overlay = OverlayScreen.None
            selectedPaths.isNotEmpty() -> selectedPaths = emptySet()
            else -> when (val dest = activeTab.destination) {
                is TabDestination.ZipArchive -> {
                    val trimmed = dest.innerPath.trim('/')
                    if (trimmed.isEmpty()) {
                        val parentDir = File(dest.archivePath).parent ?: primaryRoot
                        navigateCurrentTab(TabDestination.Folder(parentDir))
                    } else {
                        val parentInner = trimmed.substringBeforeLast('/', "")
                        navigateCurrentTab(TabDestination.ZipArchive(dest.archivePath, parentInner))
                    }
                }
                is TabDestination.Folder -> {
                    val parent = File(dest.path).parent
                    if (dest.path == primaryRoot || parent == null || dest.path == "/") {
                        activeTabIndex = 0
                    } else {
                        navigateCurrentTab(TabDestination.Folder(parent))
                    }
                }
                is TabDestination.Category -> activeTabIndex = 0
                TabDestination.Home -> Unit
            }
        }
    }

    // Overlay screens
    when (val currentOverlay = overlay) {
        OverlayScreen.None -> Unit
        is OverlayScreen.Search -> {
            SearchScreen(
                initialPath = currentOverlay.initialPath,
                storageEngine = app.storageEngine,
                thumbnailCache = app.thumbnailCache,
                onBack = { overlay = OverlayScreen.None },
                onOpenEntry = { entry ->
                    overlay = OverlayScreen.None
                    openEntry(entry)
                }
            )
            return
        }
        OverlayScreen.DiskAnalyzer -> {
            DiskAnalyzerScreen(
                storageEngine = app.storageEngine,
                onBack = { overlay = OverlayScreen.None },
                onOpenFolder = { path ->
                    overlay = OverlayScreen.None
                    openInNewOrCurrentTab(TabDestination.Folder(path))
                }
            )
            return
        }
        OverlayScreen.LargeFiles -> {
            LargeFilesScreen(
                storageEngine = app.storageEngine,
                thumbnailCache = app.thumbnailCache,
                onBack = { overlay = OverlayScreen.None },
                onOpenEntry = { entry ->
                    overlay = OverlayScreen.None
                    openEntry(entry)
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
                onOpenFolder = { path ->
                    overlay = OverlayScreen.None
                    openInNewOrCurrentTab(TabDestination.Folder(path))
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
            ImageViewerScreen(paths = currentOverlay.paths, initialIndex = currentOverlay.initialIndex, onBack = { overlay = OverlayScreen.None })
            return
        }
        is OverlayScreen.TextEditor -> {
            TextEditorScreen(path = currentOverlay.path, storageEngine = app.storageEngine, onBack = { overlay = OverlayScreen.None })
            return
        }
        is OverlayScreen.ServerPlaceholder -> {
            ServerPlaceholderScreen(mode = currentOverlay.mode, onBack = { overlay = OverlayScreen.None })
            return
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp, horizontal = 8.dp)
                ) {
                    Text(
                        "ET File Explorer",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                    Text(
                        "Everything · Light · Fast · Zero ads",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, bottom = 12.dp)
                    )
                    HorizontalDivider(Modifier.padding(bottom = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)

                    NavigationDrawerItem(
                        label = { Text("Home") },
                        selected = activeTab.destination == TabDestination.Home,
                        icon = { Icon(Icons.Rounded.Home, null) },
                        onClick = {
                            activeTabIndex = 0
                            scope.launch { drawerState.close() }
                        }
                    )
                    volumes.forEach { vol ->
                        NavigationDrawerItem(
                            label = { Text(vol.label) },
                            selected = (activeTab.destination as? TabDestination.Folder)?.path == vol.path,
                            icon = { Icon(Icons.Rounded.Storage, null) },
                            onClick = {
                                openInNewOrCurrentTab(TabDestination.Folder(vol.path))
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                    NavigationDrawerItem(
                        label = { Text("Bookmarks") },
                        selected = false,
                        icon = { Icon(Icons.Rounded.Bookmark, null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            overlay = OverlayScreen.Bookmarks
                        }
                    )

                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Tools", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                    NavigationDrawerItem(
                        label = { Text("Disk Analyzer") },
                        selected = false,
                        icon = { Icon(Icons.Rounded.PieChart, null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            overlay = OverlayScreen.DiskAnalyzer
                        }
                    )
                    NavigationDrawerItem(
                        label = { Text("Temp & Empty Cleaner") },
                        selected = false,
                        icon = { Icon(Icons.Rounded.CleaningServices, null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            overlay = OverlayScreen.Cleaner
                        }
                    )
                    NavigationDrawerItem(
                        label = { Text("App Manager") },
                        selected = false,
                        icon = { Icon(Icons.Rounded.Apps, null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            overlay = OverlayScreen.AppManager
                        }
                    )
                    NavigationDrawerItem(
                        label = { Text(if (trashItems.isNotEmpty()) "Trash (${trashItems.size})" else "Trash") },
                        selected = false,
                        icon = { Icon(Icons.Rounded.DeleteOutline, null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            overlay = OverlayScreen.Trash
                        }
                    )

                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Local Wi-Fi", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                    NavigationDrawerItem(
                        label = { Text("FTP Server (View on PC)") },
                        selected = false,
                        icon = { Icon(Icons.Rounded.Wifi, null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            overlay = OverlayScreen.ServerPlaceholder("FTP Server (View on PC)")
                        }
                    )
                    NavigationDrawerItem(
                        label = { Text("HTTP File Server") },
                        selected = false,
                        icon = { Icon(Icons.Rounded.Http, null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            overlay = OverlayScreen.ServerPlaceholder("HTTP File Server")
                        }
                    )

                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationDrawerItem(
                        label = { Text("Settings") },
                        selected = false,
                        icon = { Icon(Icons.Rounded.Settings, null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            overlay = OverlayScreen.Settings
                        }
                    )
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Menu")
                        }
                        Text(
                            text = if (selectedPaths.isNotEmpty()) "${selectedPaths.size} selected" else "ET File Explorer",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { app.preferences.toggleHiddenFiles() }) {
                            Icon(
                                if (settings.showHiddenFiles) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = "Toggle hidden files"
                            )
                        }
                        IconButton(onClick = {
                            overlay = OverlayScreen.Search(currentFolderPath ?: primaryRoot)
                        }) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search")
                        }
                        IconButton(onClick = { overlay = OverlayScreen.Settings }) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                        }
                    }

                    // Classic ES-style Multi-Tab Strip (A2)
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        itemsIndexed(tabs) { idx, tab ->
                            val selected = idx == activeTabIndex
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceContainer
                                    )
                                    .clickable { activeTabIndex = idx }
                                    .padding(start = 12.dp, end = if (tabs.size > 1 && idx != 0) 6.dp else 12.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tab.title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                if (tabs.size > 1 && idx != 0) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Close tab",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        }
                        item {
                            IconButton(
                                onClick = {
                                    val newTab = BrowserTab(destination = TabDestination.Folder(primaryRoot), title = "Internal")
                                    tabs = tabs + newTab
                                    activeTabIndex = tabs.lastIndex
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "New tab", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Breadcrumb path bar (A5)
                    when (val dest = activeTab.destination) {
                        is TabDestination.Folder -> BreadcrumbBar(
                            path = dest.path,
                            onSegmentClick = { navigateCurrentTab(TabDestination.Folder(it)) },
                            onEditPathClick = { showJumpPath = true }
                        )
                        is TabDestination.Category -> BreadcrumbBar(
                            path = "",
                            labelPrefix = "Library  ›  ${dest.category.label}",
                            onSegmentClick = {},
                            onEditPathClick = { showJumpPath = true }
                        )
                        is TabDestination.ZipArchive -> BreadcrumbBar(
                            path = "",
                            labelPrefix = "ZIP  ›  ${dest.archivePath.substringAfterLast('/')}" +
                                (if (dest.innerPath.isNotEmpty()) " / ${dest.innerPath.trimEnd('/')}" else ""),
                            onSegmentClick = {},
                            onEditPathClick = {
                                val outDir = File(dest.archivePath).parentFile?.let {
                                    File(it, File(dest.archivePath).nameWithoutExtension)
                                } ?: return@BreadcrumbBar
                                scope.launch {
                                    ZipEngine.extractZip(dest.archivePath, outDir).onSuccess { count ->
                                        Toast.makeText(context, "Extracted $count file(s) to ${outDir.name}", Toast.LENGTH_SHORT).show()
                                        navigateCurrentTab(TabDestination.Folder(outDir.absolutePath))
                                    }.onFailure { err ->
                                        Toast.makeText(context, err.message ?: "Extract failed", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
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
                if (activeTab.destination != TabDestination.Home) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                    ) {
                        if (selectedPaths.isNotEmpty()) {
                            // Multi-select ES Shortcut Bar (A6)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BottomBarAction("Copy", Icons.Rounded.ContentCopy) {
                                    clipboard = ClipboardState(ClipboardMode.COPY, selectedPaths.toList())
                                    selectedPaths = emptySet()
                                    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                }
                                BottomBarAction("Cut", Icons.Rounded.ContentCut) {
                                    clipboard = ClipboardState(ClipboardMode.CUT, selectedPaths.toList())
                                    selectedPaths = emptySet()
                                    Toast.makeText(context, "Cut to clipboard", Toast.LENGTH_SHORT).show()
                                }
                                BottomBarAction("Rename", Icons.Rounded.DriveFileRenameOutline) {
                                    if (selectedPaths.size == 1) {
                                        renameTarget = entries.firstOrNull { it.path in selectedPaths }
                                    } else {
                                        showBatchRename = true
                                    }
                                }
                                BottomBarAction("Delete", Icons.Rounded.DeleteOutline) {
                                    showDeleteConfirm = true
                                }
                                Box {
                                    BottomBarAction("More", Icons.Rounded.MoreHoriz) { showMoreMenu = true }
                                    DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                                        DropdownMenuItem(
                                            text = { Text("Select all") },
                                            onClick = {
                                                selectedPaths = entries.map { it.path }.toSet()
                                                showMoreMenu = false
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Invert selection") },
                                            onClick = {
                                                selectedPaths = entries.map { it.path }.filterNot { it in selectedPaths }.toSet()
                                                showMoreMenu = false
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Share") },
                                            onClick = {
                                                IntentHelper.shareFiles(context, selectedPaths.toList())
                                                showMoreMenu = false
                                            }
                                        )
                                        if (currentFolderPath != null) {
                                            DropdownMenuItem(
                                                text = { Text("Compress to ZIP") },
                                                leadingIcon = { Icon(Icons.Rounded.FolderZip, null) },
                                                onClick = {
                                                    showMoreMenu = false
                                                    compressPrompt = true
                                                }
                                            )
                                        }
                                        if (selectedPaths.size == 1) {
                                            DropdownMenuItem(
                                                text = { Text("Properties / Hash") },
                                                onClick = {
                                                    propertiesTarget = entries.firstOrNull { it.path in selectedPaths }
                                                    showMoreMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Browsing ES Shortcut Bar (A6)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (currentFolderPath != null) {
                                    Box {
                                        BottomBarAction("New", Icons.Rounded.Add) { showNewMenu = true }
                                        DropdownMenu(expanded = showNewMenu, onDismissRequest = { showNewMenu = false }) {
                                            DropdownMenuItem(
                                                text = { Text("New folder") },
                                                leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, null) },
                                                onClick = {
                                                    showNewMenu = false
                                                    showCreateFolder = true
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("New file") },
                                                leadingIcon = { Icon(Icons.Rounded.NoteAdd, null) },
                                                onClick = {
                                                    showNewMenu = false
                                                    showCreateFile = true
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Toggle .nomedia") },
                                                onClick = {
                                                    showNewMenu = false
                                                    scope.launch {
                                                        app.storageEngine.toggleNoMedia(currentFolderPath).onSuccess { added ->
                                                            Toast.makeText(context, if (added) "Added .nomedia" else "Removed .nomedia", Toast.LENGTH_SHORT).show()
                                                            refreshTick++
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                                BottomBarAction("View", Icons.Rounded.GridView) { showSortView = true }
                                BottomBarAction("Sort", Icons.Rounded.Sort) { showSortView = true }
                                val cb = clipboard
                                if (cb != null && currentFolderPath != null) {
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
                                BottomBarAction("Home", Icons.Rounded.Home) { activeTabIndex = 0 }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                if (activeTab.destination == TabDestination.Home) {
                    HomeScreen(
                        volumes = volumes,
                        bookmarks = settings.bookmarks,
                        trashCount = trashItems.size,
                        hasAllFilesAccess = hasAllFilesAccess,
                        onRequestAccess = { IntentHelper.openAllFilesAccessSettings(context) },
                        onOpenFolder = { path -> openInNewOrCurrentTab(TabDestination.Folder(path)) },
                        onOpenCategory = { cat -> openInNewOrCurrentTab(TabDestination.Category(cat)) },
                        onOpenOverlay = { overlay = it }
                    )
                } else {
                    BrowserContent(
                        entries = entries,
                        selectedPaths = selectedPaths,
                        viewMode = viewMode,
                        gridColumns = settings.gridColumns,
                        folderColors = settings.folderColors,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        thumbnailCache = app.thumbnailCache,
                        onItemClick = { entry ->
                            if (selectedPaths.isNotEmpty()) {
                                selectedPaths = if (entry.path in selectedPaths) selectedPaths - entry.path
                                else selectedPaths + entry.path
                            } else {
                                openEntry(entry)
                            }
                        },
                        onItemLongClick = { entry ->
                            if (!entry.isZipEntry) {
                                selectedPaths = if (entry.path in selectedPaths) selectedPaths - entry.path
                                else selectedPaths + entry.path
                            }
                        },
                        onItemMenuClick = { entry -> itemMenuTarget = entry }
                    )
                }
            }
        }
    }

    // Per-item action menu dialog
    val menuItem = itemMenuTarget
    if (menuItem != null) {
        AlertDialog(
            onDismissRequest = { itemMenuTarget = null },
            title = { Text(menuItem.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    if (!menuItem.isDirectory && !menuItem.isZipEntry) {
                        SheetActionRow("Open with…") {
                            IntentHelper.openFile(context, menuItem.path, menuItem.mimeType, forceChooser = true)
                            itemMenuTarget = null
                        }
                    }
                    if (menuItem.isDirectory && !menuItem.isZipEntry) {
                        SheetActionRow("Open in new tab") {
                            openInNewOrCurrentTab(TabDestination.Folder(menuItem.path), newTab = true)
                            itemMenuTarget = null
                        }
                        val pinned = settings.bookmarks.any { it.path == menuItem.path }
                        SheetActionRow(if (pinned) "Remove bookmark" else "Bookmark folder") {
                            app.preferences.toggleBookmark(menuItem.name, menuItem.path)
                            itemMenuTarget = null
                        }
                        SheetActionRow("Folder color") {
                            colorTarget = menuItem
                            itemMenuTarget = null
                        }
                        SheetActionRow("Open in Termux") {
                            IntentHelper.openInTermux(context, menuItem.path)
                            itemMenuTarget = null
                        }
                    }
                    if (!menuItem.isZipEntry) {
                        SheetActionRow("Copy") {
                            clipboard = ClipboardState(ClipboardMode.COPY, listOf(menuItem.path))
                            itemMenuTarget = null
                        }
                        SheetActionRow("Cut") {
                            clipboard = ClipboardState(ClipboardMode.CUT, listOf(menuItem.path))
                            itemMenuTarget = null
                        }
                        SheetActionRow("Rename") {
                            renameTarget = menuItem
                            itemMenuTarget = null
                        }
                        SheetActionRow("Share") {
                            IntentHelper.shareFiles(context, listOf(menuItem.path))
                            itemMenuTarget = null
                        }
                        SheetActionRow("Delete", destructive = true) {
                            selectedPaths = setOf(menuItem.path)
                            showDeleteConfirm = true
                            itemMenuTarget = null
                        }
                    }
                    SheetActionRow("Properties / Hash") {
                        propertiesTarget = menuItem
                        itemMenuTarget = null
                    }
                }
            },
            confirmButton = {
                Text(
                    "Close",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { itemMenuTarget = null }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        )
    }

    // Dialogs
    if (showCreateFolder && currentFolderPath != null) {
        TextInputDialog(
            title = "New Folder",
            label = "Folder name",
            confirmLabel = "Create",
            onDismiss = { showCreateFolder = false },
            onConfirm = { name ->
                showCreateFolder = false
                scope.launch {
                    app.storageEngine.createFolder(currentFolderPath, name)
                        .onSuccess { refreshTick++ }
                        .onFailure { Toast.makeText(context, it.message ?: "Failed", Toast.LENGTH_SHORT).show() }
                }
            }
        )
    }

    if (showCreateFile && currentFolderPath != null) {
        TextInputDialog(
            title = "New File",
            initialValue = "notes.txt",
            label = "File name",
            confirmLabel = "Create",
            onDismiss = { showCreateFile = false },
            onConfirm = { name ->
                showCreateFile = false
                scope.launch {
                    app.storageEngine.createFile(currentFolderPath, name)
                        .onSuccess { refreshTick++ }
                        .onFailure { Toast.makeText(context, it.message ?: "Failed", Toast.LENGTH_SHORT).show() }
                }
            }
        )
    }

    renameTarget?.let { target ->
        TextInputDialog(
            title = "Rename",
            initialValue = target.name,
            label = "New name",
            confirmLabel = "Rename",
            onDismiss = { renameTarget = null },
            onConfirm = { newName ->
                renameTarget = null
                scope.launch {
                    app.storageEngine.rename(target.path, newName)
                        .onSuccess {
                            selectedPaths = emptySet()
                            refreshTick++
                        }
                        .onFailure { Toast.makeText(context, it.message ?: "Rename failed", Toast.LENGTH_SHORT).show() }
                }
            }
        )
    }

    if (showBatchRename) {
        val targetEntries = entries.filter { it.path in selectedPaths }
        BatchRenameDialog(
            entries = targetEntries,
            onDismiss = { showBatchRename = false },
            onConfirm = { pairs ->
                showBatchRename = false
                scope.launch {
                    app.storageEngine.batchRename(pairs)
                        .onSuccess { count ->
                            Toast.makeText(context, "Renamed $count item(s)", Toast.LENGTH_SHORT).show()
                            selectedPaths = emptySet()
                            refreshTick++
                        }
                }
            }
        )
    }

    if (compressPrompt && currentFolderPath != null) {
        TextInputDialog(
            title = "Compress to ZIP",
            initialValue = "archive.zip",
            label = "Archive name",
            confirmLabel = "Create ZIP",
            onDismiss = { compressPrompt = false },
            onConfirm = { rawName ->
                compressPrompt = false
                val name = if (rawName.endsWith(".zip", ignoreCase = true)) rawName else "$rawName.zip"
                val sources = selectedPaths.map { File(it) }
                val outFile = File(currentFolderPath, name)
                scope.launch {
                    ZipEngine.createZip(sources, outFile)
                        .onSuccess { count ->
                            Toast.makeText(context, "Created $name ($count files)", Toast.LENGTH_SHORT).show()
                            selectedPaths = emptySet()
                            refreshTick++
                        }
                        .onFailure { Toast.makeText(context, it.message ?: "ZIP failed", Toast.LENGTH_SHORT).show() }
                }
            }
        )
    }

    if (showDeleteConfirm) {
        val count = selectedPaths.size
        val toTrash = settings.useTrash
        ConfirmDialog(
            title = if (toTrash) "Move to Trash?" else "Delete permanently?",
            message = if (toTrash) "Move $count item(s) to ET Trash? You can restore them later."
            else "Permanently delete $count item(s)? This cannot be undone.",
            confirmLabel = if (toTrash) "Trash" else "Delete",
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                showDeleteConfirm = false
                val targets = selectedPaths.toList()
                selectedPaths = emptySet()
                scope.launch {
                    val result = if (toTrash) app.trashManager.moveToTrash(targets)
                    else app.storageEngine.deletePermanently(targets)
                    result.onSuccess {
                        Toast.makeText(context, if (toTrash) "Moved to Trash" else "Deleted $it item(s)", Toast.LENGTH_SHORT).show()
                        refreshTick++
                    }.onFailure {
                        Toast.makeText(context, it.message ?: "Delete failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    if (showSortView) {
        SortAndViewDialog(
            currentViewMode = viewMode,
            currentSortField = sortField,
            currentSortOrder = sortOrder,
            foldersFirst = settings.foldersFirst,
            onDismiss = { showSortView = false },
            onApply = { newView, newField, newOrder, ff ->
                showSortView = false
                app.preferences.setFoldersFirst(ff)
                if (currentFolderPath != null) {
                    app.preferences.setFolderPreference(currentFolderPath, FolderPreference(newView, newField, newOrder))
                } else {
                    app.preferences.setDefaultViewMode(newView)
                    app.preferences.setDefaultSort(newField, newOrder)
                }
            }
        )
    }

    if (showJumpPath) {
        TextInputDialog(
            title = "Go to Path",
            initialValue = currentFolderPath ?: primaryRoot,
            label = "Directory path",
            confirmLabel = "Open",
            onDismiss = { showJumpPath = false },
            onConfirm = { target ->
                showJumpPath = false
                openInNewOrCurrentTab(TabDestination.Folder(target))
            }
        )
    }

    propertiesTarget?.let { target ->
        PropertiesDialog(entry = target, storageEngine = app.storageEngine, onDismiss = { propertiesTarget = null })
    }

    colorTarget?.let { target ->
        FolderColorDialog(
            currentColorHex = settings.folderColors[target.path],
            onDismiss = { colorTarget = null },
            onPick = { hex ->
                app.preferences.setFolderColor(target.path, hex)
                colorTarget = null
            }
        )
    }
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
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

@Composable
private fun SheetActionRow(label: String, destructive: Boolean = false, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 12.dp)
    )
}
