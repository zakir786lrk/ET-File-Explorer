package com.zakir786lrk.etfileexplorer

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import com.zakir786lrk.etfileexplorer.core.archive.ArchiveEngine
import com.zakir786lrk.etfileexplorer.core.archive.ZipEngine
import com.zakir786lrk.etfileexplorer.core.model.BrowserTab
import com.zakir786lrk.etfileexplorer.core.model.ClipboardMode
import com.zakir786lrk.etfileexplorer.core.model.ClipboardState
import com.zakir786lrk.etfileexplorer.core.model.ConflictAction
import com.zakir786lrk.etfileexplorer.core.model.DocSubFilter
import com.zakir786lrk.etfileexplorer.core.model.FileCategory
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import com.zakir786lrk.etfileexplorer.core.model.FolderPreference
import com.zakir786lrk.etfileexplorer.core.model.OverlayScreen
import com.zakir786lrk.etfileexplorer.core.model.StorageVolumeInfo
import com.zakir786lrk.etfileexplorer.core.model.TabDestination
import com.zakir786lrk.etfileexplorer.core.model.UndoAction
import com.zakir786lrk.etfileexplorer.core.storage.FileTransferService
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import com.zakir786lrk.etfileexplorer.core.storage.IntentHelper
import com.zakir786lrk.etfileexplorer.core.storage.RootManager
import com.zakir786lrk.etfileexplorer.core.storage.SafStorageManager
import com.zakir786lrk.etfileexplorer.core.storage.ShizukuManager
import com.zakir786lrk.etfileexplorer.core.storage.SplitApkInstaller
import com.zakir786lrk.etfileexplorer.ui.browser.BreadcrumbBar
import com.zakir786lrk.etfileexplorer.ui.browser.BrowserContent
import com.zakir786lrk.etfileexplorer.ui.browser.DocumentsFilterBar
import com.zakir786lrk.etfileexplorer.ui.components.BatchRenameDialog
import com.zakir786lrk.etfileexplorer.ui.components.ConfirmDialog
import com.zakir786lrk.etfileexplorer.ui.components.ConflictResolutionDialog
import com.zakir786lrk.etfileexplorer.ui.components.FolderPickerDialog
import com.zakir786lrk.etfileexplorer.ui.components.NewItemChoiceDialog
import com.zakir786lrk.etfileexplorer.ui.components.OpenAsDialog
import com.zakir786lrk.etfileexplorer.ui.components.OpenWithDialog
import com.zakir786lrk.etfileexplorer.ui.components.TextInputDialog
import com.zakir786lrk.etfileexplorer.ui.components.ViewAndSortSheet
import com.zakir786lrk.etfileexplorer.ui.home.HomeScreen
import com.zakir786lrk.etfileexplorer.ui.search.SearchScreen
import com.zakir786lrk.etfileexplorer.ui.settings.SettingsScreen
import com.zakir786lrk.etfileexplorer.ui.theme.ETFileExplorerTheme
import com.zakir786lrk.etfileexplorer.ui.tools.BookmarksScreen
import com.zakir786lrk.etfileexplorer.ui.tools.CleanerScreen
import com.zakir786lrk.etfileexplorer.ui.tools.DiskAnalyzerScreen
import com.zakir786lrk.etfileexplorer.ui.tools.DuplicateFinderScreen
import com.zakir786lrk.etfileexplorer.ui.tools.HistoryScreen
import com.zakir786lrk.etfileexplorer.ui.tools.InstalledAppsPane
import com.zakir786lrk.etfileexplorer.ui.tools.LargeFilesScreen
import com.zakir786lrk.etfileexplorer.ui.tools.LocalApksPane
import com.zakir786lrk.etfileexplorer.ui.tools.PropertiesScreen
import com.zakir786lrk.etfileexplorer.ui.tools.ServerPlaceholderScreen
import com.zakir786lrk.etfileexplorer.ui.tools.TrashScreen
import com.zakir786lrk.etfileexplorer.ui.tools.WindowsScreen
import com.zakir786lrk.etfileexplorer.ui.viewer.ImageViewerScreen
import com.zakir786lrk.etfileexplorer.ui.viewer.TextEditorScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {

    private var accessVersion by mutableIntStateOf(0)

    private val shizukuPermListener = Shizuku.OnRequestPermissionResultListener { reqCode, result ->
        if (reqCode == ShizukuManager.REQ_CODE) {
            val app = application as ETApplication
            val granted = result == PackageManager.PERMISSION_GRANTED
            app.preferences.setShizukuEnabled(granted)
            Toast.makeText(
                this,
                if (granted) "Shizuku access granted" else "Shizuku permission denied",
                Toast.LENGTH_SHORT
            ).show()
            accessVersion++
        }
    }

    private val legacyPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { accessVersion++ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        runCatching { Shizuku.addRequestPermissionResultListener(shizukuPermListener) }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            val needed = listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ).filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
            if (needed.isNotEmpty()) legacyPermLauncher.launch(needed.toTypedArray())
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                legacyPermLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
            }
        }

        val app = application as ETApplication
        val shortcutPath = intent?.getStringExtra("et_open_path")
        val shortcutIsDir = intent?.getBooleanExtra("et_is_dir", true) ?: true

        val incomingUris: List<Uri> = when (intent?.action) {
            Intent.ACTION_SEND -> {
                val u = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else @Suppress("DEPRECATION") intent.getParcelableExtra(Intent.EXTRA_STREAM)
                listOfNotNull(u)
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                val list = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else @Suppress("DEPRECATION") intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM)
                list.orEmpty()
            }
            else -> emptyList()
        }
        val incomingText = if (intent?.action == Intent.ACTION_SEND && incomingUris.isEmpty()) {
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
                    launchPath = shortcutPath,
                    launchIsDir = shortcutIsDir,
                    incomingUris = incomingUris,
                    incomingText = incomingText
                )
            }
        }
    }

    override fun onDestroy() {
        runCatching { Shizuku.removeRequestPermissionResultListener(shizukuPermListener) }
        super.onDestroy()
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
    launchPath: String?,
    launchIsDir: Boolean,
    incomingUris: List<Uri>,
    incomingText: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val settings by app.preferences.state.collectAsState()
    val trashItems by app.trashManager.items.collectAsState()
    val serviceProgress by FileTransferService.progress.collectAsState()
    val lastTransferResult by FileTransferService.lastResult.collectAsState()

    val primaryRoot = remember { app.storageEngine.primaryStoragePath() }
    var hasAllFilesAccess by remember { mutableStateOf(app.storageEngine.hasAllFilesAccess()) }
    var volumes by remember { mutableStateOf<List<StorageVolumeInfo>>(emptyList()) }

    // SAF Document Tree launcher for SD Card / USB OTG (H2)
    val safLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                app.preferences.addSafTreeUri(uri.toString())
                Toast.makeText(context, "Mounted removable storage", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "Could not persist storage access", Toast.LENGTH_SHORT).show()
            }
        }
    }

    var tabs by remember {
        mutableStateOf(
            listOf(
                BrowserTab(destination = TabDestination.Home, title = "Home", isLocked = true),
                BrowserTab(destination = TabDestination.Folder(primaryRoot), title = "Local")
            )
        )
    }
    var activeTabIndex by remember { mutableIntStateOf(0) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val activeTab = tabs.getOrElse(activeTabIndex) { tabs.first() }

    // Sync finger swipes cleanly on settledPage (zero ping-pong feedback loop!)
    LaunchedEffect(pagerState.settledPage) {
        if (pagerState.settledPage != activeTabIndex && pagerState.settledPage < tabs.size) {
            activeTabIndex = pagerState.settledPage
        }
    }

    fun selectTabSmooth(index: Int) {
        val safe = index.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))
        activeTabIndex = safe
        scope.launch { pagerState.animateScrollToPage(safe) }
    }

    // Per-tab cached state so BOTH outgoing & incoming pages render real items while swiping!
    var entriesByTab by remember { mutableStateOf<Map<String, List<FileEntry>>>(emptyMap()) }
    var loadingByTab by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var errorByTab by remember { mutableStateOf<Map<String, String?>>(emptyMap()) }
    val entries = entriesByTab[activeTab.id].orEmpty()
    val isLoading = loadingByTab[activeTab.id] == true
    val errorMessage = errorByTab[activeTab.id]
    val safMounts = remember(settings.safTreeUris) {
        settings.safTreeUris.map { u -> SafStorageManager.labelForTree(context, u).let { it.treeUriString to it.label } }
    }

    var docFilter by remember { mutableStateOf<DocSubFilter?>(null) }
    var refreshTick by remember { mutableIntStateOf(0) }

    var selectedPaths by remember { mutableStateOf<Set<String>>(emptySet()) }
    var clipboard by remember { mutableStateOf<ClipboardState?>(null) }
    var overlay by remember { mutableStateOf<OverlayScreen>(OverlayScreen.None) }

    // Open As -> Open With two-step dialogs (Screenshots 5 & 6)
    var openAsTarget by remember { mutableStateOf<FileEntry?>(null) }
    var openWithTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Pending conflict transfer & Save To
    var pendingTransfer by remember { mutableStateOf<Triple<List<String>, String, Boolean>?>(null) }
    var pendingConflictCount by remember { mutableIntStateOf(0) }
    var showSaveToPicker by remember { mutableStateOf(incomingUris.isNotEmpty() || !incomingText.isNullOrBlank()) }

    // Drawer accordions
    var drawerStorageOpen by remember { mutableStateOf(true) }
    var drawerBookmarksOpen by remember { mutableStateOf(false) }
    var drawerTypeOpen by remember { mutableStateOf(false) }
    var drawerToolsOpen by remember { mutableStateOf(false) }

    // Dialog states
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

    fun offerUndo(message: String, undoAction: UndoAction) {
        scope.launch {
            val res = snackbarHostState.showSnackbar(message, actionLabel = "UNDO", duration = SnackbarDuration.Short)
            if (res == SnackbarResult.ActionPerformed) {
                when (undoAction) {
                    is UndoAction.Rename -> app.storageEngine.rename(undoAction.currentPath, undoAction.oldName)
                    is UndoAction.Move -> app.storageEngine.copyOrMove(undoAction.destPaths, undoAction.originalParentPath, move = true)
                    is UndoAction.Trash -> app.trashManager.restoreByIds(undoAction.trashItemIds)
                }
                refreshTick++
            }
        }
    }

    fun startTransferWithConflictCheck(sources: List<String>, dest: String, move: Boolean) {
        val protected = dest.contains("/Android/data") || dest.contains("/Android/obb") || dest.startsWith("/system")
        if (protected && (settings.shizukuEnabled || settings.rootExplorerEnabled)) {
            scope.launch {
                var ok = 0
                sources.forEach { src ->
                    val target = "$dest/${File(src).name}"
                    val res = when {
                        settings.shizukuEnabled && ShizukuManager.hasPermission() -> {
                            if (move) ShizukuManager.rename(src, target) else ShizukuManager.copy(src, target)
                        }
                        settings.rootExplorerEnabled -> {
                            if (move) RootManager.renameRoot(src, target) else RootManager.copyRoot(src, target)
                        }
                        else -> Result.failure(IllegalStateException("No privileged access"))
                    }
                    if (res.isSuccess) ok++
                }
                Toast.makeText(context, "${if (move) "Moved" else "Copied"} $ok/${sources.size} item(s)", Toast.LENGTH_SHORT).show()
                refreshTick++
            }
            return
        }
        val conflicts = sources.count { src -> File(dest, File(src).name).exists() }
        if (conflicts > 0) {
            pendingTransfer = Triple(sources, dest, move)
            pendingConflictCount = conflicts
        } else {
            FileTransferService.start(context, sources, dest, move, ConflictAction.RENAME)
            if (move) {
                val origParent = File(sources.first()).parent
                val destPaths = sources.map { File(dest, File(it).name).absolutePath }
                if (origParent != null) offerUndo("Moving ${sources.size} item(s)…", UndoAction.Move(destPaths, origParent))
            }
        }
    }

    LaunchedEffect(lastTransferResult?.timestamp) {
        val ev = lastTransferResult ?: return@LaunchedEffect
        refreshTick++
        Toast.makeText(context, ev.message, Toast.LENGTH_SHORT).show()
    }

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

    fun applyPinnedOrder(list: List<FileEntry>): List<FileEntry> {
        if (settings.pinnedToTopPaths.isEmpty()) return list
        return list.filter { it.path in settings.pinnedToTopPaths } +
            list.filterNot { it.path in settings.pinnedToTopPaths }
    }

    LaunchedEffect(
        activeTab.id,
        activeTab.destination,
        docFilter,
        settings.showHiddenFiles,
        settings.rootExplorerEnabled,
        settings.shizukuEnabled,
        sortField,
        sortOrder,
        settings.foldersFirst,
        settings.pinnedToTopPaths,
        refreshTick,
        accessVersion
    ) {
        selectedPaths = emptySet()
        val tabId = activeTab.id
        errorByTab = errorByTab - tabId
        when (val dest = activeTab.destination) {
            TabDestination.Home -> {
                entriesByTab = entriesByTab + (tabId to emptyList())
                loadingByTab = loadingByTab + (tabId to false)
            }
            is TabDestination.SafFolder -> {
                loadingByTab = loadingByTab + (tabId to true)
                SafStorageManager.listChildren(context, dest.uri, settings.showHiddenFiles)
                    .onSuccess { list ->
                        entriesByTab = entriesByTab + (tabId to app.storageEngine.sortEntries(list, sortField, sortOrder, settings.foldersFirst))
                    }
                    .onFailure { err ->
                        entriesByTab = entriesByTab + (tabId to emptyList())
                        errorByTab = errorByTab + (tabId to (err.message ?: "Failed to read removable drive"))
                    }
                loadingByTab = loadingByTab + (tabId to false)
            }
            is TabDestination.Category -> {
                if (dest.category == FileCategory.APPS || dest.category == FileCategory.APKS) {
                    entriesByTab = entriesByTab + (tabId to emptyList())
                    loadingByTab = loadingByTab + (tabId to false)
                } else {
                    loadingByTab = loadingByTab + (tabId to true)
                    val raw = app.storageEngine.listCategory(dest.category, settings.showHiddenFiles, sortField, sortOrder)
                    val filtered = if (dest.category == FileCategory.DOCUMENTS && docFilter != null) {
                        val exts = docFilter!!.extensions
                        raw.filter { it.extension.lowercase() in exts }
                    } else raw
                    entriesByTab = entriesByTab + (tabId to applyPinnedOrder(filtered))
                    loadingByTab = loadingByTab + (tabId to false)
                }
            }
            is TabDestination.Folder -> {
                loadingByTab = loadingByTab + (tabId to true)
                val isAndroidRestricted = dest.path.contains("/Android/data") || dest.path.contains("/Android/obb")
                val normalRes = if (isAndroidRestricted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Result.failure(SecurityException("Restricted by Android"))
                } else {
                    app.storageEngine.listDirectory(dest.path, settings.showHiddenFiles, sortField, sortOrder, settings.foldersFirst)
                }
                when {
                    normalRes.isSuccess -> {
                        entriesByTab = entriesByTab + (tabId to applyPinnedOrder(normalRes.getOrThrow()))
                        app.preferences.recordHistory(dest.path, File(dest.path).name.ifEmpty { "/" }, true, "")
                    }
                    settings.shizukuEnabled && ShizukuManager.hasPermission() -> {
                        ShizukuManager.listDirectory(dest.path, settings.showHiddenFiles)
                            .onSuccess {
                                entriesByTab = entriesByTab + (tabId to applyPinnedOrder(app.storageEngine.sortEntries(it, sortField, sortOrder, settings.foldersFirst)))
                                app.preferences.recordHistory(dest.path, File(dest.path).name.ifEmpty { "/" }, true, "")
                            }
                            .onFailure { err ->
                                entriesByTab = entriesByTab + (tabId to emptyList())
                                errorByTab = errorByTab + (tabId to (err.message ?: "Shizuku read failed"))
                            }
                    }
                    settings.rootExplorerEnabled -> {
                        RootManager.listDirectoryRoot(dest.path, settings.showHiddenFiles)
                            .onSuccess {
                                entriesByTab = entriesByTab + (tabId to applyPinnedOrder(app.storageEngine.sortEntries(it, sortField, sortOrder, settings.foldersFirst)))
                                app.preferences.recordHistory(dest.path, File(dest.path).name.ifEmpty { "/" }, true, "")
                            }
                            .onFailure { err ->
                                entriesByTab = entriesByTab + (tabId to emptyList())
                                errorByTab = errorByTab + (tabId to (err.message ?: "Root read failed"))
                            }
                    }
                    else -> {
                        entriesByTab = entriesByTab + (tabId to emptyList())
                        errorByTab = errorByTab + (tabId to "Restricted folder. Enable Shizuku (non-root) or Root Explorer in the drawer to browse.")
                    }
                }
                loadingByTab = loadingByTab + (tabId to false)
            }
            is TabDestination.ZipArchive -> {
                loadingByTab = loadingByTab + (tabId to true)
                val lower = dest.archivePath.lowercase()
                val res = if (lower.endsWith(".7z")) ArchiveEngine.listSevenZEntries(dest.archivePath)
                else ZipEngine.listZipEntries(dest.archivePath, dest.innerPath)
                res.onSuccess { entriesByTab = entriesByTab + (tabId to it) }
                    .onFailure {
                        entriesByTab = entriesByTab + (tabId to emptyList())
                        errorByTab = errorByTab + (tabId to (it.message ?: "Unable to read archive"))
                    }
                loadingByTab = loadingByTab + (tabId to false)
            }
        }
    }

    fun titleForDestination(dest: TabDestination): String = when (dest) {
        TabDestination.Home -> "Home"
        is TabDestination.Folder -> if (dest.path == primaryRoot) "Local" else dest.path.substringAfterLast('/').ifEmpty { "/" }
        is TabDestination.SafFolder -> dest.label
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
            if (!forceNew && existingIdx >= 0) selectTabSmooth(existingIdx)
            else {
                val nextIndex = tabs.size
                tabs = tabs + BrowserTab(destination = dest, title = titleForDestination(dest))
                selectTabSmooth(nextIndex)
            }
        } else navigateCurrentTab(dest)
    }

    fun openEntry(entry: FileEntry) {
        if (!entry.isZipEntry) app.preferences.recordHistory(entry.path, entry.name, entry.isDirectory, entry.extension)
        when {
            entry.path.startsWith("content://") && entry.isDirectory -> {
                navigateCurrentTab(TabDestination.SafFolder(entry.path, entry.name))
            }
            entry.isZipEntry && entry.isDirectory ->
                navigateCurrentTab(TabDestination.ZipArchive(entry.zipContainerPath ?: return, entry.zipEntryPath ?: ""))
            entry.isZipEntry -> Toast.makeText(context, "Extract archive to open inner files", Toast.LENGTH_SHORT).show()
            entry.isDirectory -> navigateCurrentTab(TabDestination.Folder(entry.path))
            FormatUtils.isZip(entry.extension) || entry.extension.equals("7z", true) ->
                navigateCurrentTab(TabDestination.ZipArchive(entry.path, ""))
            entry.extension.lowercase() in setOf("apks", "xapk", "apkm") -> {
                scope.launch {
                    Toast.makeText(context, "Preparing split APK bundle…", Toast.LENGTH_SHORT).show()
                    SplitApkInstaller.installBundle(context, entry.path, settings.shizukuEnabled, settings.rootExplorerEnabled)
                        .onSuccess { res ->
                            Toast.makeText(context, "Installing ${res.apkCount} split APK(s)" + if (res.obbCount > 0) " + ${res.obbCount} OBB" else "", Toast.LENGTH_LONG).show()
                        }
                        .onFailure { Toast.makeText(context, it.message ?: "Split install failed", Toast.LENGTH_LONG).show() }
                }
            }
            FormatUtils.isImage(entry.extension) -> {
                val imgs = entries.filter { !it.isDirectory && !it.isZipEntry && FormatUtils.isImage(it.extension) }.map { it.path }
                overlay = OverlayScreen.ImageViewer(imgs.ifEmpty { listOf(entry.path) }, imgs.indexOf(entry.path).coerceAtLeast(0))
            }
            FormatUtils.isText(entry.extension) -> overlay = OverlayScreen.TextEditor(entry.path)
            else -> {
                // Respect user's saved "Always" Open With default!
                val saved = settings.defaultOpenWith[entry.mimeType]
                val launched = if (saved != null && saved.contains('/')) {
                    runCatching {
                        val uri = IntentHelper.uriForFile(context, File(entry.path))
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(uri, entry.mimeType.ifBlank { "*/*" })
                            component = ComponentName(saved.substringBefore('/'), saved.substringAfter('/'))
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                        true
                    }.getOrDefault(false)
                } else false
                if (!launched) openWithTarget = entry.path to entry.mimeType
            }
        }
    }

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
                    if (dest.path == primaryRoot || parent == null || dest.path == "/") selectTabSmooth(0)
                    else navigateCurrentTab(TabDestination.Folder(parent))
                }
                is TabDestination.Category -> selectTabSmooth(0)
                is TabDestination.SafFolder -> selectTabSmooth(0)
                TabDestination.Home -> Unit
            }
        }
    }

    // Remove stale tabs from cache whenever tabs list shrinks
    LaunchedEffect(tabs.map { it.id }) {
        val validIds = tabs.map { it.id }.toSet()
        if (entriesByTab.keys.any { it !in validIds }) {
            entriesByTab = entriesByTab.filterKeys { it in validIds }
            loadingByTab = loadingByTab.filterKeys { it in validIds }
            errorByTab = errorByTab.filterKeys { it in validIds }
        }
    }

    // Overlays
    when (val current = overlay) {
        OverlayScreen.None -> Unit
        is OverlayScreen.Properties -> {
            PropertiesScreen(
                entry = current.entry,
                storageEngine = app.storageEngine,
                thumbnailCache = app.thumbnailCache,
                rootEnabled = settings.rootExplorerEnabled,
                onBack = { overlay = OverlayScreen.None },
                onOpenContainingFolder = { folder ->
                    overlay = OverlayScreen.None; openInTab(TabDestination.Folder(folder))
                }
            )
            return
        }
        OverlayScreen.AppManager -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Apps") },
                        navigationIcon = {
                            IconButton(onClick = { overlay = OverlayScreen.None }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                            }
                        }
                    )
                }
            ) { pad ->
                InstalledAppsPane(
                    storageEngine = app.storageEngine,
                    rootEnabled = settings.rootExplorerEnabled,
                    onViewApkContent = { apkPath ->
                        overlay = OverlayScreen.None
                        openInTab(TabDestination.ZipArchive(apkPath, ""), forceNew = true)
                    },
                    modifier = Modifier.padding(pad)
                )
            }
            return
        }
        OverlayScreen.Windows -> {
            WindowsScreen(
                tabs = tabs,
                activeTabIndex = activeTabIndex,
                tabPreviews = entriesByTab.mapValues { (_, list) -> list.map { it.name } },
                onBack = { overlay = OverlayScreen.None },
                onSelectTab = { selectTabSmooth(it); overlay = OverlayScreen.None },
                onToggleLock = { id -> tabs = tabs.map { if (it.id == id) it.copy(isLocked = !it.isLocked) else it } },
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
                    selectTabSmooth(tabs.lastIndex)
                    overlay = OverlayScreen.None
                }
            )
            return
        }
        OverlayScreen.History -> {
            HistoryScreen(volumes, settings.history, { overlay = OverlayScreen.None }, { app.preferences.clearHistory() }) { path, isDir ->
                overlay = OverlayScreen.None
                if (isDir) openInTab(TabDestination.Folder(path))
                else File(path).takeIf { it.exists() }?.let { openEntry(app.storageEngine.toFileEntry(it)) }
            }
            return
        }
        is OverlayScreen.Search -> {
            SearchScreen(current.initialPath, app.storageEngine, app.thumbnailCache, { overlay = OverlayScreen.None }) {
                overlay = OverlayScreen.None; openEntry(it)
            }
            return
        }
        OverlayScreen.DiskAnalyzer -> {
            DiskAnalyzerScreen(
                storageEngine = app.storageEngine,
                previousSnapshot = settings.lastDiskSnapshot,
                onSaveSnapshot = { app.preferences.saveDiskSnapshot(it) },
                onBack = { overlay = OverlayScreen.None }
            ) {
                overlay = OverlayScreen.None; openInTab(TabDestination.Folder(it))
            }
            return
        }
        OverlayScreen.DuplicateFinder -> {
            DuplicateFinderScreen(app.storageEngine) { overlay = OverlayScreen.None }
            return
        }
        OverlayScreen.LargeFiles -> {
            LargeFilesScreen(app.storageEngine, app.thumbnailCache, { overlay = OverlayScreen.None }) {
                overlay = OverlayScreen.None; openEntry(it)
            }
            return
        }
        OverlayScreen.Cleaner -> { CleanerScreen(app.storageEngine) { overlay = OverlayScreen.None }; return }
        OverlayScreen.Trash -> { TrashScreen(trashItems, app.trashManager) { overlay = OverlayScreen.None }; return }
        OverlayScreen.Bookmarks -> {
            BookmarksScreen(settings.bookmarks, { overlay = OverlayScreen.None }, { overlay = OverlayScreen.None; openInTab(TabDestination.Folder(it)) }) {
                app.preferences.removeBookmark(it)
            }
            return
        }
        OverlayScreen.Settings -> { SettingsScreen(settings, app.preferences) { overlay = OverlayScreen.None }; return }
        is OverlayScreen.ImageViewer -> { ImageViewerScreen(current.paths, current.initialIndex) { overlay = OverlayScreen.None }; return }
        is OverlayScreen.TextEditor -> { TextEditorScreen(current.path, app.storageEngine) { overlay = OverlayScreen.None }; return }
        is OverlayScreen.ServerPlaceholder -> { ServerPlaceholderScreen(current.mode) { overlay = OverlayScreen.None }; return }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Column(
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        Text("ET File Explorer", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold))
                        Text("Everything · Fast · Zero ads", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    DrawerAccordionHeader("Storage", Icons.Rounded.SdStorage, drawerStorageOpen) { drawerStorageOpen = !drawerStorageOpen }
                    if (drawerStorageOpen) {
                        volumes.forEach { vol ->
                            DrawerTreeItem(vol.label) { openInTab(TabDestination.Folder(vol.path)); scope.launch { drawerState.close() } }
                        }
                        DrawerTreeItem("Android/data") { openInTab(TabDestination.Folder("$primaryRoot/Android/data")); scope.launch { drawerState.close() } }
                        DrawerTreeItem("Android/obb") { openInTab(TabDestination.Folder("$primaryRoot/Android/obb")); scope.launch { drawerState.close() } }
                        DrawerTreeItem("Device (/)") { openInTab(TabDestination.Folder("/")); scope.launch { drawerState.close() } }
                        DrawerTreeItem("Mount SD / USB (SAF)") { scope.launch { drawerState.close() }; safLauncher.launch(null) }
                    }

                    DrawerAccordionHeader("Bookmarks", Icons.Rounded.Bookmark, drawerBookmarksOpen) { drawerBookmarksOpen = !drawerBookmarksOpen }
                    if (drawerBookmarksOpen) {
                        if (settings.bookmarks.isEmpty()) DrawerTreeItem("No bookmarks yet") { scope.launch { drawerState.close() } }
                        else settings.bookmarks.forEach { bm ->
                            DrawerTreeItem(bm.title) { openInTab(TabDestination.Folder(bm.path)); scope.launch { drawerState.close() } }
                        }
                    }

                    DrawerAccordionHeader("Type", Icons.Rounded.Layers, drawerTypeOpen) { drawerTypeOpen = !drawerTypeOpen }
                    if (drawerTypeOpen) {
                        FileCategory.entries.forEach { cat ->
                            DrawerTreeItem(cat.label) { openInTab(TabDestination.Category(cat)); scope.launch { drawerState.close() } }
                        }
                    }

                    DrawerAccordionHeader("Tools", Icons.Rounded.Build, drawerToolsOpen) { drawerToolsOpen = !drawerToolsOpen }
                    if (drawerToolsOpen) {
                        DrawerTreeItem("New Files") { scope.launch { drawerState.close() }; openInTab(TabDestination.Category(FileCategory.RECENT)) }
                        DrawerTreeItem("Cleaner") { scope.launch { drawerState.close() }; overlay = OverlayScreen.Cleaner }
                        DrawerTreeItem(if (trashItems.isNotEmpty()) "Recycle Bin (${trashItems.size})" else "Recycle Bin") {
                            scope.launch { drawerState.close() }; overlay = OverlayScreen.Trash
                        }
                        DrawerTreeItem("Analyze") { scope.launch { drawerState.close() }; overlay = OverlayScreen.DiskAnalyzer }
                        DrawerTreeItem("Apps") { scope.launch { drawerState.close() }; openInTab(TabDestination.Category(FileCategory.APPS)) }
                        DrawerTreeItem("APKs") { scope.launch { drawerState.close() }; openInTab(TabDestination.Category(FileCategory.APKS)) }
                        DrawerTreeItem("History") { scope.launch { drawerState.close() }; overlay = OverlayScreen.History }

                        // Shizuku toggle (H3)
                        DrawerToggleRow("Shizuku (Android/data)", settings.shizukuEnabled) { checked ->
                            if (checked) {
                                if (!ShizukuManager.isBinderAlive()) {
                                    Toast.makeText(context, "Start Shizuku app first", Toast.LENGTH_SHORT).show()
                                } else if (ShizukuManager.hasPermission()) {
                                    app.preferences.setShizukuEnabled(true)
                                    Toast.makeText(context, "Shizuku enabled", Toast.LENGTH_SHORT).show()
                                } else {
                                    ShizukuManager.requestPermission()
                                }
                            } else app.preferences.setShizukuEnabled(false)
                        }

                        // Root Explorer toggle (H4)
                        DrawerToggleRow("Root Explorer", settings.rootExplorerEnabled) { checked ->
                            if (checked) {
                                scope.launch {
                                    val ok = RootManager.checkRoot()
                                    app.preferences.setRootExplorerEnabled(ok)
                                    Toast.makeText(context, if (ok) "Root Explorer enabled" else "Root access not available", Toast.LENGTH_SHORT).show()
                                }
                            } else app.preferences.setRootExplorerEnabled(false)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { app.preferences.toggleHiddenFiles() }.padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(if (settings.showHiddenFiles) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(18.dp))
                        Text("Show hidden files", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Switch(checked = settings.showHiddenFiles, onCheckedChange = { app.preferences.setShowHiddenFiles(it) })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { scope.launch { drawerState.close() }; overlay = OverlayScreen.Settings }.padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Settings, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(18.dp))
                        Text("Settings", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow).statusBarsPadding()) {
                    if (selectedPaths.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { selectedPaths = emptySet() }) { Icon(Icons.Rounded.Close, "Cancel selection") }
                            Text("${selectedPaths.size}/${entries.size}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                val indices = entries.mapIndexedNotNull { idx, e -> if (e.path in selectedPaths) idx else null }
                                if (indices.size >= 2) {
                                    selectedPaths = entries.slice(indices.min()..indices.max()).filterNot { it.isZipEntry }.map { it.path }.toSet()
                                }
                            }) { Icon(Icons.Rounded.SwapVert, "Select range") }
                            IconButton(onClick = {
                                selectedPaths = if (selectedPaths.size == entries.size) emptySet()
                                else entries.filterNot { it.isZipEntry }.map { it.path }.toSet()
                            }) { Icon(Icons.Rounded.CheckBox, "Select all") }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) { Icon(Icons.Rounded.Menu, "Menu") }
                            LazyRow(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                itemsIndexed(tabs) { idx, tab ->
                                    val selected = idx == activeTabIndex
                                    val isHome = tab.destination == TabDestination.Home
                                    val tabIcon = when (val d = tab.destination) {
                                        TabDestination.Home -> Icons.Rounded.Home
                                        is TabDestination.Category -> when (d.category) {
                                            FileCategory.APKS -> Icons.Rounded.Android
                                            FileCategory.APPS -> Icons.Rounded.Apps
                                            FileCategory.DOCUMENTS -> Icons.Rounded.Description
                                            else -> Icons.Rounded.Layers
                                        }
                                        else -> Icons.Rounded.SdStorage
                                    }
                                    if (selected) {
                                        Row(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                                .clickable { overlay = OverlayScreen.Windows }
                                                .padding(start = 12.dp, end = if (!isHome && tabs.size > 1) 6.dp else 12.dp, top = 7.dp, bottom = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(tabIcon, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(tab.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), maxLines = 1)
                                            if (!isHome && tabs.size > 1) {
                                                Spacer(Modifier.width(6.dp))
                                                Icon(Icons.Rounded.Close, "Close tab", modifier = Modifier.size(16.dp).clip(CircleShape).clickable {
                                                    val next = tabs.toMutableList().apply { removeAt(idx) }
                                                    tabs = next
                                                    if (activeTabIndex >= next.size) activeTabIndex = next.lastIndex
                                                })
                                            }
                                        }
                                    } else {
                                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).clickable { selectTabSmooth(idx) }, contentAlignment = Alignment.Center) {
                                            Icon(tabIcon, tab.title, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            IconButton(onClick = { overlay = OverlayScreen.Search(currentFolderPath ?: primaryRoot) }) { Icon(Icons.Rounded.Search, "Search") }
                            Box {
                                IconButton(onClick = { showOverflowMenu = true }) { Icon(Icons.Rounded.MoreVert, "Menu") }
                                DropdownMenu(expanded = showOverflowMenu, onDismissRequest = { showOverflowMenu = false }) {
                                    DropdownMenuItem(text = { Text("New") }, leadingIcon = { Icon(Icons.Rounded.Add, null) }, enabled = currentFolderPath != null, onClick = { showOverflowMenu = false; showNewChoice = true })
                                    DropdownMenuItem(text = { Text("Refresh") }, leadingIcon = { Icon(Icons.Rounded.Refresh, null) }, onClick = { showOverflowMenu = false; refreshTick++ })
                                    DropdownMenuItem(text = { Text("View") }, leadingIcon = { Icon(Icons.Rounded.ListAlt, null) }, onClick = { showOverflowMenu = false; showViewSheet = true })
                                    DropdownMenuItem(text = { Text("Windows") }, leadingIcon = { Icon(Icons.Rounded.FilterNone, null) }, onClick = { showOverflowMenu = false; overlay = OverlayScreen.Windows })
                                    DropdownMenuItem(text = { Text("Analyze") }, leadingIcon = { Icon(Icons.Rounded.PieChart, null) }, onClick = { showOverflowMenu = false; overlay = OverlayScreen.DiskAnalyzer })
                                    DropdownMenuItem(text = { Text("History") }, leadingIcon = { Icon(Icons.Rounded.History, null) }, onClick = { showOverflowMenu = false; overlay = OverlayScreen.History })
                                    if (settings.rootExplorerEnabled && currentFolderPath != null) {
                                        DropdownMenuItem(
                                            text = { Text("Remount RW") },
                                            leadingIcon = { Icon(Icons.Rounded.LockOpen, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                scope.launch {
                                                    val mp = if (currentFolderPath.startsWith("/system")) "/system" else "/"
                                                    RootManager.remountRw(mp)
                                                        .onSuccess { Toast.makeText(context, "Remounted $mp as RW", Toast.LENGTH_SHORT).show() }
                                                        .onFailure { Toast.makeText(context, it.message ?: "Remount failed", Toast.LENGTH_SHORT).show() }
                                                }
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Remount RO") },
                                            leadingIcon = { Icon(Icons.Rounded.LockOpen, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                scope.launch {
                                                    val mp = if (currentFolderPath.startsWith("/system")) "/system" else "/"
                                                    RootManager.remountRo(mp)
                                                        .onSuccess { Toast.makeText(context, "Remounted $mp as RO", Toast.LENGTH_SHORT).show() }
                                                        .onFailure { Toast.makeText(context, it.message ?: "Remount failed", Toast.LENGTH_SHORT).show() }
                                                }
                                            }
                                        )
                                    }
                                    DropdownMenuItem(text = { Text("Close other pages") }, leadingIcon = { Icon(Icons.Rounded.Close, null) }, onClick = {
                                        showOverflowMenu = false
                                        val kept = tabs.filterIndexed { idx, tab -> idx == activeTabIndex || tab.isLocked }
                                        activeTabIndex = kept.indexOfFirst { it.id == activeTab.id }.coerceAtLeast(0)
                                        tabs = kept
                                    })
                                }
                            }
                        }
                    }

                    // Breadcrumb + Documents 3x2 Filter Bar (Screenshot 1!)
                    when (val dest = activeTab.destination) {
                        is TabDestination.Folder -> BreadcrumbBar(
                            path = dest.path,
                            usedFraction = primaryVolumeFraction,
                            onSegmentClick = { navigateCurrentTab(TabDestination.Folder(it)) },
                            onEditPathClick = { showJumpPath = true },
                            onPieClick = { overlay = OverlayScreen.DiskAnalyzer }
                        )
                        is TabDestination.Category -> {
                            if (dest.category == FileCategory.DOCUMENTS) {
                                BreadcrumbBar("", primaryVolumeFraction, "Documents", {}, { showJumpPath = true }, { overlay = OverlayScreen.DiskAnalyzer })
                                DocumentsFilterBar(selectedFilter = docFilter, onSelect = { docFilter = it })
                            } else if (dest.category != FileCategory.APPS && dest.category != FileCategory.APKS) {
                                BreadcrumbBar("", primaryVolumeFraction, "Library  >  ${dest.category.label}", {}, { showJumpPath = true }, { overlay = OverlayScreen.DiskAnalyzer })
                            }
                        }
                        is TabDestination.SafFolder -> BreadcrumbBar("", null, "USB / SD  >  ${dest.label}", {}, {}, {})
                        is TabDestination.ZipArchive -> BreadcrumbBar(
                            "", null,
                            "Archive  >  ${dest.archivePath.substringAfterLast('/')}" + if (dest.innerPath.isNotEmpty()) " / ${dest.innerPath.trimEnd('/')}" else "",
                            {},
                            {
                                val outDir = File(dest.archivePath).parentFile?.let { File(it, File(dest.archivePath).nameWithoutExtension) } ?: return@BreadcrumbBar
                                scope.launch {
                                    ArchiveEngine.extractArchive(dest.archivePath, outDir).onSuccess {
                                        Toast.makeText(context, "Extracted $it file(s)", Toast.LENGTH_SHORT).show()
                                        navigateCurrentTab(TabDestination.Folder(outDir.absolutePath))
                                    }.onFailure { Toast.makeText(context, it.message ?: "Extract failed", Toast.LENGTH_SHORT).show() }
                                }
                            },
                            {}
                        )
                        TabDestination.Home -> Unit
                    }

                    val prog = serviceProgress
                    if (prog != null && prog.isRunning) {
                        Row(
                            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)).padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("${prog.title}: ${prog.currentFile} (${prog.processedItems}/${prog.totalItems})", style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(3.dp))
                                val pct = if (prog.totalBytes > 0L) prog.processedBytes.toFloat() / prog.totalBytes.toFloat() else 0f
                                LinearProgressIndicator(progress = { pct.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                            }
                            Text("Cancel", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error, modifier = Modifier.clickable { FileTransferService.cancel(context) }.padding(start = 12.dp))
                        }
                    }
                }
            },
            bottomBar = {
                val cb = clipboard
                if (selectedPaths.isNotEmpty()) {
                    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            BottomBarAction("Copy", Icons.Rounded.ContentCopy) {
                                clipboard = ClipboardState(ClipboardMode.COPY, selectedPaths.toList()); selectedPaths = emptySet()
                                Toast.makeText(context, "Copied — open target folder to Paste", Toast.LENGTH_SHORT).show()
                            }
                            BottomBarAction("Cut", Icons.Rounded.ContentCut) {
                                clipboard = ClipboardState(ClipboardMode.CUT, selectedPaths.toList()); selectedPaths = emptySet()
                                Toast.makeText(context, "Cut — open target folder to Paste", Toast.LENGTH_SHORT).show()
                            }
                            BottomBarAction("Delete", Icons.Rounded.DeleteOutline) { showDeleteConfirm = true }
                            BottomBarAction("Rename", Icons.Rounded.DriveFileRenameOutline) {
                                if (selectedPaths.size == 1) renameTarget = entries.firstOrNull { it.path in selectedPaths }
                                else showBatchRename = true
                            }
                            Box {
                                BottomBarAction("More", Icons.Rounded.MoreVert) { showMoreSelectMenu = true }
                                DropdownMenu(expanded = showMoreSelectMenu, onDismissRequest = { showMoreSelectMenu = false }) {
                                    val targets = entries.filter { it.path in selectedPaths }
                                    val single = targets.singleOrNull()
                                    val allPinned = targets.isNotEmpty() && targets.all { it.path in settings.pinnedToTopPaths }

                                    DropdownMenuItem(text = { Text("Hide") }, leadingIcon = { Icon(Icons.Rounded.VisibilityOff, null) }, onClick = {
                                        showMoreSelectMenu = false
                                        scope.launch { app.storageEngine.toggleHiddenNames(selectedPaths.toList()); selectedPaths = emptySet(); refreshTick++ }
                                    })
                                    if (single != null) {
                                        DropdownMenuItem(text = { Text("Add to desktop") }, leadingIcon = { Icon(Icons.Rounded.AddToHomeScreen, null) }, onClick = {
                                            showMoreSelectMenu = false; IntentHelper.pinToDesktop(context, single.path, single.name, single.isDirectory)
                                        })
                                    }
                                    DropdownMenuItem(text = { Text("Share") }, leadingIcon = { Icon(Icons.Rounded.Share, null) }, onClick = {
                                        showMoreSelectMenu = false; IntentHelper.shareFiles(context, selectedPaths.toList())
                                    })
                                    if (single != null && single.extension.equals("apk", true)) {
                                        DropdownMenuItem(text = { Text(if (settings.rootExplorerEnabled) "Install (Root)" else "Install") }, leadingIcon = { Icon(Icons.Rounded.Android, null) }, onClick = {
                                            showMoreSelectMenu = false
                                            if (settings.rootExplorerEnabled) {
                                                scope.launch {
                                                    RootManager.installApkSilent(single.path)
                                                        .onSuccess { Toast.makeText(context, "Installed ${single.name}", Toast.LENGTH_SHORT).show() }
                                                        .onFailure { Toast.makeText(context, it.message ?: "Install failed", Toast.LENGTH_SHORT).show() }
                                                }
                                            } else IntentHelper.openFile(context, single.path, "application/vnd.android.package-archive")
                                        })
                                    }
                                    // Separate "Open With" and "Open As" (Screenshots 5 & 6!)
                                    if (single != null && !single.isDirectory) {
                                        DropdownMenuItem(text = { Text("Open With") }, leadingIcon = { Icon(Icons.Rounded.OpenInNew, null) }, onClick = {
                                            showMoreSelectMenu = false; openWithTarget = single.path to single.mimeType
                                        })
                                        DropdownMenuItem(text = { Text("Open As") }, leadingIcon = { Icon(Icons.Rounded.Description, null) }, onClick = {
                                            showMoreSelectMenu = false; openAsTarget = single
                                        })
                                    }
                                    DropdownMenuItem(text = { Text("Add to favorite") }, leadingIcon = { Icon(Icons.Rounded.FavoriteBorder, null) }, onClick = {
                                        showMoreSelectMenu = false
                                        app.preferences.addBookmarks(targets.filter { it.isDirectory }.map { it.name to it.path })
                                        Toast.makeText(context, "Added to Bookmarks", Toast.LENGTH_SHORT).show(); selectedPaths = emptySet()
                                    })
                                    if (currentFolderPath != null) {
                                        DropdownMenuItem(text = { Text("Compress") }, leadingIcon = { Icon(Icons.Rounded.FolderZip, null) }, onClick = {
                                            showMoreSelectMenu = false; compressPrompt = true
                                        })
                                    }
                                    if (single != null && (FormatUtils.isZip(single.extension) || single.extension.equals("apk", true) || ArchiveEngine.isSupportedExtraArchive(single.name))) {
                                        DropdownMenuItem(text = { Text("Extract to") }, leadingIcon = { Icon(Icons.Rounded.Unarchive, null) }, onClick = {
                                            showMoreSelectMenu = false
                                            val outDir = File(File(single.path).parentFile, File(single.path).nameWithoutExtension)
                                            scope.launch {
                                                ArchiveEngine.extractArchive(single.path, outDir).onSuccess {
                                                    Toast.makeText(context, "Extracted $it file(s)", Toast.LENGTH_SHORT).show(); refreshTick++
                                                }.onFailure { Toast.makeText(context, it.message ?: "Extract failed", Toast.LENGTH_SHORT).show() }
                                            }
                                        })
                                        DropdownMenuItem(text = { Text("Open") }, leadingIcon = { Icon(Icons.Rounded.FolderOpen, null) }, onClick = {
                                            showMoreSelectMenu = false; selectedPaths = emptySet(); navigateCurrentTab(TabDestination.ZipArchive(single.path, ""))
                                        })
                                    }
                                    DropdownMenuItem(text = { Text(if (allPinned) "Cancel pin to top" else "Pin to top") }, leadingIcon = { Icon(Icons.Rounded.VerticalAlignTop, null) }, onClick = {
                                        showMoreSelectMenu = false; app.preferences.togglePinToTop(selectedPaths); selectedPaths = emptySet()
                                    })
                                    if (single != null) {
                                        DropdownMenuItem(text = { Text("Properties") }, leadingIcon = { Icon(Icons.Rounded.Info, null) }, onClick = {
                                            showMoreSelectMenu = false; selectedPaths = emptySet(); overlay = OverlayScreen.Properties(single)
                                        })
                                    }
                                    DropdownMenuItem(text = { Text("Move to") }, leadingIcon = { Icon(Icons.Rounded.DriveFileMove, null) }, onClick = {
                                        showMoreSelectMenu = false; directTransferMode = ClipboardMode.CUT
                                    })
                                    DropdownMenuItem(text = { Text("Copy to") }, leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) }, onClick = {
                                        showMoreSelectMenu = false; directTransferMode = ClipboardMode.COPY
                                    })
                                }
                            }
                        }
                    }
                } else if (cb != null && currentFolderPath != null) {
                    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            BottomBarAction("Cancel", Icons.Rounded.Close) { clipboard = null }
                            BottomBarAction("Paste (${cb.paths.size})", Icons.Rounded.ContentPaste) {
                                val src = cb.paths; val mv = cb.mode == ClipboardMode.CUT
                                if (mv) clipboard = null
                                startTransferWithConflictCheck(src, currentFolderPath, mv)
                            }
                        }
                    }
                }
            }
        ) { padding ->
            // Smooth HorizontalPager with per-tab cached lists (zero flash / zero reload jitter!)
            HorizontalPager(
                state = pagerState,
                key = { page -> tabs.getOrNull(page)?.id ?: "page_$page" },
                beyondViewportPageCount = 1,
                userScrollEnabled = selectedPaths.isEmpty(),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) { pageIndex ->
                val tabForPage = tabs.getOrNull(pageIndex) ?: return@HorizontalPager
                val pageEntries = entriesByTab[tabForPage.id].orEmpty()
                val pageLoading = loadingByTab[tabForPage.id] == true
                val pageError = errorByTab[tabForPage.id]
                when (val dest = tabForPage.destination) {
                    TabDestination.Home -> HomeScreen(
                        volumes = volumes,
                        bookmarks = settings.bookmarks,
                        trashCount = trashItems.size,
                        hasAllFilesAccess = hasAllFilesAccess,
                        collapsedSections = settings.collapsedHomeSections,
                        onToggleSection = { app.preferences.toggleHomeSection(it) },
                        onRequestAccess = { IntentHelper.openAllFilesAccessSettings(context) },
                        onOpenFolder = { openInTab(TabDestination.Folder(it)) },
                        onOpenCategory = { openInTab(TabDestination.Category(it)) },
                        onOpenOverlay = { overlay = it },
                        safMounts = safMounts,
                        onOpenSafMount = { uri, label -> openInTab(TabDestination.SafFolder(uri, label)) },
                        onMountSaf = { safLauncher.launch(null) }
                    )
                    is TabDestination.Category -> when (dest.category) {
                        FileCategory.APPS -> InstalledAppsPane(
                            storageEngine = app.storageEngine,
                            rootEnabled = settings.rootExplorerEnabled,
                            onViewApkContent = { apkPath -> openInTab(TabDestination.ZipArchive(apkPath, ""), forceNew = true) }
                        )
                        FileCategory.APKS -> LocalApksPane(
                            storageEngine = app.storageEngine,
                            thumbnailCache = app.thumbnailCache,
                            rootEnabled = settings.rootExplorerEnabled,
                            onOpenProperties = { overlay = OverlayScreen.Properties(it) }
                        )
                        else -> BrowserContent(
                            entries = pageEntries,
                            selectedPaths = if (pageIndex == activeTabIndex) selectedPaths else emptySet(),
                            pinnedPaths = settings.pinnedToTopPaths,
                            viewMode = viewMode,
                            iconScale = iconScale,
                            folderColors = settings.folderColors,
                            isLoading = pageLoading,
                            errorMessage = pageError,
                            thumbnailCache = app.thumbnailCache,
                            onRefresh = { refreshTick++ },
                            onItemClick = { entry ->
                                if (selectedPaths.isNotEmpty()) selectedPaths = if (entry.path in selectedPaths) selectedPaths - entry.path else selectedPaths + entry.path
                                else openEntry(entry)
                            },
                            onItemLongClick = { entry ->
                                if (!entry.isZipEntry) selectedPaths = if (entry.path in selectedPaths) selectedPaths - entry.path else selectedPaths + entry.path
                            },
                            onToggleSelect = { entry ->
                                if (!entry.isZipEntry) selectedPaths = if (entry.path in selectedPaths) selectedPaths - entry.path else selectedPaths + entry.path
                            }
                        )
                    }
                    else -> BrowserContent(
                        entries = pageEntries,
                        selectedPaths = if (pageIndex == activeTabIndex) selectedPaths else emptySet(),
                        pinnedPaths = settings.pinnedToTopPaths,
                        viewMode = viewMode,
                        iconScale = iconScale,
                        folderColors = settings.folderColors,
                        isLoading = pageLoading,
                        errorMessage = pageError,
                        thumbnailCache = app.thumbnailCache,
                        onRefresh = { refreshTick++ },
                        onItemClick = { entry ->
                            if (selectedPaths.isNotEmpty()) selectedPaths = if (entry.path in selectedPaths) selectedPaths - entry.path else selectedPaths + entry.path
                            else openEntry(entry)
                        },
                        onItemLongClick = { entry ->
                            if (!entry.isZipEntry) selectedPaths = if (entry.path in selectedPaths) selectedPaths - entry.path else selectedPaths + entry.path
                        },
                        onToggleSelect = { entry ->
                            if (!entry.isZipEntry) selectedPaths = if (entry.path in selectedPaths) selectedPaths - entry.path else selectedPaths + entry.path
                        }
                    )
                }
            }
        }
    }

    // Two-step Open As -> Open With (Screenshots 5 & 6)
    openAsTarget?.let { target ->
        OpenAsDialog(
            onDismiss = { openAsTarget = null },
            onSelectMime = { mime ->
                openAsTarget = null
                openWithTarget = target.path to mime
            }
        )
    }

    openWithTarget?.let { (path, mime) ->
        OpenWithDialog(
            filePath = path,
            mimeType = mime,
            onDismiss = { openWithTarget = null },
            onSaveDefault = { key, comp -> app.preferences.setDefaultOpenWith(key, comp) }
        )
    }

    directTransferMode?.let { mode ->
        val targets = selectedPaths.toList()
        FolderPickerDialog(
            title = if (mode == ClipboardMode.CUT) "Move to…" else "Copy to…",
            confirmLabel = if (mode == ClipboardMode.CUT) "Move here" else "Copy here",
            initialPath = currentFolderPath ?: primaryRoot,
            storageEngine = app.storageEngine,
            onDismiss = { directTransferMode = null },
            onConfirm = { dest ->
                directTransferMode = null; selectedPaths = emptySet()
                startTransferWithConflictCheck(targets, dest, move = mode == ClipboardMode.CUT)
            }
        )
    }

    if (showSaveToPicker) {
        FolderPickerDialog(
            title = "Save shared content to…",
            confirmLabel = "Save here",
            initialPath = "$primaryRoot/Download",
            storageEngine = app.storageEngine,
            onDismiss = { showSaveToPicker = false },
            onConfirm = { dest ->
                showSaveToPicker = false
                scope.launch {
                    val saved = saveSharedItems(context, incomingUris, incomingText, dest)
                    Toast.makeText(context, "Saved $saved item(s) to ${File(dest).name}", Toast.LENGTH_SHORT).show()
                    openInTab(TabDestination.Folder(dest)); refreshTick++
                }
            }
        )
    }

    pendingTransfer?.let { (sources, dest, move) ->
        ConflictResolutionDialog(pendingConflictCount, { pendingTransfer = null }) { action ->
            pendingTransfer = null; FileTransferService.start(context, sources, dest, move, action)
        }
    }

    if (showNewChoice) {
        NewItemChoiceDialog({ showNewChoice = false }, { showNewChoice = false; showCreateFolder = true }, { showNewChoice = false; showCreateTextFile = true }, { showNewChoice = false; showCreateFile = true })
    }

    if (showViewSheet) {
        ViewAndSortSheet(
            viewMode, iconScale, sortField, sortOrder, settings.showHiddenFiles, { showViewSheet = false },
            { vm, scale, sf, so, all -> app.preferences.setFolderPreference(currentFolderPath ?: primaryRoot, FolderPreference(vm, scale, sf, so), all || currentFolderPath == null) },
            { app.preferences.setShowHiddenFiles(it) }
        )
    }

    if (showCreateFolder && currentFolderPath != null) {
        TextInputDialog("New Folder", label = "Folder name", confirmLabel = "Create", onDismiss = { showCreateFolder = false }) { name ->
            showCreateFolder = false
            scope.launch {
                val res = app.storageEngine.createFolder(currentFolderPath, name)
                if (res.isFailure) {
                    if (settings.shizukuEnabled && ShizukuManager.hasPermission()) ShizukuManager.mkdir("$currentFolderPath/$name")
                    else if (settings.rootExplorerEnabled) RootManager.mkdirRoot("$currentFolderPath/$name")
                }
                refreshTick++
            }
        }
    }

    if (showCreateTextFile && currentFolderPath != null) {
        TextInputDialog("New Text File", initialValue = "note.txt", label = "File name", confirmLabel = "Create", onDismiss = { showCreateTextFile = false }) { raw ->
            showCreateTextFile = false
            val name = if (raw.contains('.')) raw else "$raw.txt"
            scope.launch {
                app.storageEngine.createFile(currentFolderPath, name).onSuccess { refreshTick++; overlay = OverlayScreen.TextEditor(it.absolutePath) }
                    .onFailure { Toast.makeText(context, it.message ?: "Failed", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    if (showCreateFile && currentFolderPath != null) {
        TextInputDialog("New File", label = "File name", confirmLabel = "Create", onDismiss = { showCreateFile = false }) { name ->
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
                val res = app.storageEngine.rename(target.path, newName)
                if (res.isSuccess) {
                    val f = res.getOrThrow()
                    selectedPaths = emptySet(); refreshTick++
                    offerUndo("Renamed to $newName", UndoAction.Rename(f.absolutePath, target.name))
                } else {
                    val dst = "${File(target.path).parent}/$newName"
                    val priv = when {
                        settings.shizukuEnabled && ShizukuManager.hasPermission() -> ShizukuManager.rename(target.path, dst)
                        settings.rootExplorerEnabled -> RootManager.renameRoot(target.path, dst)
                        else -> res.map { }
                    }
                    if (priv.isSuccess) { selectedPaths = emptySet(); refreshTick++ }
                    else Toast.makeText(context, priv.exceptionOrNull()?.message ?: "Rename failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    if (showBatchRename) {
        BatchRenameDialog(entries.filter { it.path in selectedPaths }, { showBatchRename = false }) { pairs ->
            showBatchRename = false
            scope.launch {
                app.storageEngine.batchRename(pairs).onSuccess {
                    Toast.makeText(context, "Renamed $it item(s)", Toast.LENGTH_SHORT).show(); selectedPaths = emptySet(); refreshTick++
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
                    .onSuccess { Toast.makeText(context, "Created $name ($it files)", Toast.LENGTH_SHORT).show(); selectedPaths = emptySet(); refreshTick++ }
                    .onFailure { Toast.makeText(context, it.message ?: "ZIP failed", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    if (showDeleteConfirm) {
        val count = selectedPaths.size
        val toTrash = settings.useTrash && !settings.rootExplorerEnabled && !settings.shizukuEnabled
        ConfirmDialog(
            title = if (toTrash) "Move to Recycle Bin?" else "Delete permanently?",
            message = if (toTrash) "Move $count item(s) to Recycle Bin?" else "Permanently delete $count item(s)?",
            confirmLabel = "Delete",
            onDismiss = { showDeleteConfirm = false }
        ) {
            showDeleteConfirm = false
            val targets = selectedPaths.toList(); selectedPaths = emptySet()
            scope.launch {
                if (toTrash) {
                    app.trashManager.moveToTrashReturningIds(targets).onSuccess { ids ->
                        refreshTick++; offerUndo("Moved ${ids.size} item(s) to Recycle Bin", UndoAction.Trash(ids))
                    }
                } else {
                    val res = app.storageEngine.deletePermanently(targets)
                    if (res.getOrDefault(0) < targets.size) {
                        if (settings.shizukuEnabled && ShizukuManager.hasPermission()) ShizukuManager.delete(targets)
                        else if (settings.rootExplorerEnabled) RootManager.deleteRoot(targets)
                    }
                    Toast.makeText(context, "Deleted $count item(s)", Toast.LENGTH_SHORT).show(); refreshTick++
                }
            }
        }
    }

    if (showJumpPath) {
        TextInputDialog("Go to Path", initialValue = currentFolderPath ?: primaryRoot, label = "Directory path", confirmLabel = "Open", onDismiss = { showJumpPath = false }) { target ->
            showJumpPath = false; openInTab(TabDestination.Folder(target))
        }
    }
}

private suspend fun saveSharedItems(context: android.content.Context, uris: List<Uri>, text: String?, destDir: String): Int =
    withContext(Dispatchers.IO) {
        File(destDir).mkdirs()
        var saved = 0
        uris.forEachIndexed { idx, uri ->
            runCatching {
                var displayName = "shared_${System.currentTimeMillis()}_$idx"
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(0)?.takeIf { it.isNotBlank() }?.let { displayName = it }
                }
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(File(destDir, displayName)).use { output -> input.copyTo(output) }
                }
                saved++
            }
        }
        if (!text.isNullOrBlank()) {
            runCatching { File(destDir, "shared_note_${System.currentTimeMillis()}.txt").writeText(text, Charsets.UTF_8); saved++ }
        }
        saved
    }

@Composable
private fun DrawerAccordionHeader(label: String, icon: ImageVector, expanded: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(18.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DrawerTreeDot() {
    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
}

@Composable
private fun DrawerTreeItem(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(start = 24.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Vertical tree connector line + dot (matches drawer screenshot!)
        Box(modifier = Modifier.width(16.dp).height(40.dp), contentAlignment = Alignment.Center) {
            Box(modifier = Modifier.width(1.dp).height(40.dp).background(MaterialTheme.colorScheme.outlineVariant))
            DrawerTreeDot()
        }
        Spacer(Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun DrawerToggleRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!checked) }
            .padding(start = 24.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(16.dp).height(42.dp), contentAlignment = Alignment.Center) {
            Box(modifier = Modifier.width(1.dp).height(42.dp).background(MaterialTheme.colorScheme.outlineVariant))
            DrawerTreeDot()
        }
        Spacer(Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}

@Composable
private fun BottomBarAction(label: String, icon: ImageVector, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onClick() }.padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, label, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}
