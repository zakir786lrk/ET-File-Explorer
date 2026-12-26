package com.zakir786lrk.etfileexplorer.ui.tools

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.core.model.ApkFileEntry
import com.zakir786lrk.etfileexplorer.core.model.AppInfoEntry
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import com.zakir786lrk.etfileexplorer.core.storage.ApkTools
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import com.zakir786lrk.etfileexplorer.core.storage.IntentHelper
import com.zakir786lrk.etfileexplorer.core.storage.RootManager
import com.zakir786lrk.etfileexplorer.core.storage.StorageEngine
import com.zakir786lrk.etfileexplorer.core.storage.ThumbnailCache
import com.zakir786lrk.etfileexplorer.ui.components.FileThumbnail
import com.zakir786lrk.etfileexplorer.ui.components.FolderPickerDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class InstalledFilter(val label: String) {
    USER("User Apps"),
    SYSTEM("System Apps"),
    ALL("All Apps")
}

private enum class ApkFilter(val label: String) {
    NOT_INSTALLED("Not Installed"),
    INSTALLED("Installed"),
    ALL("All APKs")
}

/**
 * Dedicated Installed Apps pane (matches Screenshots 2 & 3!):
 * - Filter pills: User Apps / System Apps / All Apps
 * - Tapping an app (or Properties) opens the custom App Properties dialog (NOT system App Info!)
 * - Multi-select bar: Uninstall | Backup to (Folder Picker!) | Properties | Share
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InstalledAppsPane(
    storageEngine: StorageEngine,
    rootEnabled: Boolean,
    onViewApkContent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var filter by remember { mutableStateOf(InstalledFilter.USER) }
    var allApps by remember { mutableStateOf<List<AppInfoEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var selectedPackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var propsApp by remember { mutableStateOf<AppInfoEntry?>(null) }
    var showBackupPicker by remember { mutableStateOf(false) }

    LaunchedEffect(refreshTick) {
        loading = true
        allApps = storageEngine.listInstalledApps(includeSystem = true)
        loading = false
    }

    val displayed = remember(allApps, filter) {
        when (filter) {
            InstalledFilter.USER -> allApps.filter { !it.isSystemApp }
            InstalledFilter.SYSTEM -> allApps.filter { it.isSystemApp }
            InstalledFilter.ALL -> allApps
        }.sortedByDescending { it.lastUpdateTime }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InstalledFilter.entries.forEach { f ->
                FilterPill(label = f.label, selected = filter == f) {
                    filter = f
                    selectedPackages = emptySet()
                }
            }
            if (rootEnabled) {
                Spacer(Modifier.weight(1f))
                RootBadge()
            }
        }

        if (loading) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            val selectMode = selectedPackages.isNotEmpty()
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(displayed, key = { it.packageName }) { app ->
                    val isSelected = app.packageName in selectedPackages
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else Color.Transparent)
                            .combinedClickable(
                                onClick = {
                                    if (selectMode) {
                                        selectedPackages = if (isSelected) selectedPackages - app.packageName else selectedPackages + app.packageName
                                    } else {
                                        propsApp = app
                                    }
                                },
                                onLongClick = {
                                    selectedPackages = if (isSelected) selectedPackages - app.packageName else selectedPackages + app.packageName
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InstalledAppIcon(app.packageName)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(app.label, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(3.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(app.versionName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, modifier = Modifier.width(68.dp), overflow = TextOverflow.Ellipsis)
                                Text(FormatUtils.formatSize(app.sizeBytes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                Text(FormatUtils.formatShortDate(app.lastUpdateTime), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        SelectionDot(selected = isSelected, selectionMode = selectMode) {
                            selectedPackages = if (isSelected) selectedPackages - app.packageName else selectedPackages + app.packageName
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 14.dp))
                }
            }
        }

        // Matches Screenshot 2 bottom bar: Uninstall | Backup to | Properties | Share
        if (selectedPackages.isNotEmpty()) {
            val targets = displayed.filter { it.packageName in selectedPackages }
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    BatchAction("Uninstall", Icons.Rounded.DeleteOutline) {
                        scope.launch {
                            if (rootEnabled) {
                                var ok = 0
                                targets.forEach { app ->
                                    val r = if (app.isSystemApp) RootManager.uninstallSystemAppForUser(app.packageName)
                                    else RootManager.uninstallAppSilent(app.packageName)
                                    if (r.isSuccess) ok++
                                }
                                Toast.makeText(context, "Uninstalled $ok/${targets.size} app(s)", Toast.LENGTH_SHORT).show()
                                selectedPackages = emptySet(); refreshTick++
                            } else {
                                targets.forEach { IntentHelper.requestUninstall(context, it.packageName) }
                                selectedPackages = emptySet()
                            }
                        }
                    }
                    BatchAction("Backup to", Icons.Rounded.SaveAlt) { showBackupPicker = true }
                    if (targets.size == 1) {
                        BatchAction("Properties", Icons.Rounded.Info) { propsApp = targets.first() }
                    }
                    BatchAction("Share", Icons.Rounded.Share) {
                        IntentHelper.shareFiles(context, targets.map { it.sourceDir })
                    }
                }
            }
        }
    }

    if (showBackupPicker) {
        val targets = displayed.filter { it.packageName in selectedPackages }
        FolderPickerDialog(
            title = "Backup APK(s) to…",
            confirmLabel = "Backup here",
            initialPath = "${storageEngine.primaryStoragePath()}/Download",
            storageEngine = storageEngine,
            onDismiss = { showBackupPicker = false },
            onConfirm = { dest ->
                showBackupPicker = false
                scope.launch {
                    var ok = 0
                    targets.forEach { if (storageEngine.exportApk(it, File(dest)).isSuccess) ok++ }
                    Toast.makeText(context, "Backed up $ok/${targets.size} APK(s)", Toast.LENGTH_SHORT).show()
                    selectedPackages = emptySet()
                }
            }
        )
    }

    // Matches Screenshot 3 App Properties dialog!
    propsApp?.let { app ->
        AppPropertiesDialog(
            app = app,
            rootEnabled = rootEnabled,
            onDismiss = { propsApp = null },
            onViewApkContent = {
                propsApp = null
                onViewApkContent(app.sourceDir)
            },
            onUninstall = {
                propsApp = null
                scope.launch {
                    if (rootEnabled) {
                        val r = if (app.isSystemApp) RootManager.uninstallSystemAppForUser(app.packageName)
                        else RootManager.uninstallAppSilent(app.packageName)
                        Toast.makeText(context, if (r.isSuccess) "Uninstalled ${app.label}" else (r.exceptionOrNull()?.message ?: "Failed"), Toast.LENGTH_SHORT).show()
                        refreshTick++
                    } else IntentHelper.requestUninstall(context, app.packageName)
                }
            },
            onOpenApp = {
                propsApp = null
                if (!ApkTools.launchApp(context, app.packageName)) {
                    Toast.makeText(context, "Cannot launch ${app.label}", Toast.LENGTH_SHORT).show()
                }
            },
            onSystemInfo = {
                propsApp = null
                IntentHelper.openAppInfo(context, app.packageName)
            }
        )
    }
}

/**
 * Dedicated Local APKs pane with Not Installed / Installed / All APKs pills + batch install!
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LocalApksPane(
    storageEngine: StorageEngine,
    thumbnailCache: ThumbnailCache,
    rootEnabled: Boolean,
    onOpenProperties: (FileEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var filter by remember { mutableStateOf(ApkFilter.ALL) }
    var allApks by remember { mutableStateOf<List<ApkFileEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var selectedPaths by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(refreshTick) {
        loading = true
        allApks = ApkTools.scanApkFiles(context, storageEngine.primaryStoragePath())
        loading = false
    }

    val displayed = remember(allApks, filter) {
        when (filter) {
            ApkFilter.NOT_INSTALLED -> allApks.filter { it.metadata?.isInstalled != true }
            ApkFilter.INSTALLED -> allApks.filter { it.metadata?.isInstalled == true }
            ApkFilter.ALL -> allApks
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ApkFilter.entries.forEach { f ->
                FilterPill(label = f.label, selected = filter == f) {
                    filter = f
                    selectedPaths = emptySet()
                }
            }
            if (rootEnabled) {
                Spacer(Modifier.weight(1f))
                RootBadge()
            }
        }

        if (loading) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (displayed.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No APK files found for this filter", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            val selectMode = selectedPaths.isNotEmpty()
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(displayed, key = { it.path }) { apk ->
                    val isSelected = apk.path in selectedPaths
                    val entry = remember(apk.path) { storageEngine.toFileEntry(File(apk.path)) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else Color.Transparent)
                            .combinedClickable(
                                onClick = {
                                    if (selectMode) selectedPaths = if (isSelected) selectedPaths - apk.path else selectedPaths + apk.path
                                    else onOpenProperties(entry)
                                },
                                onLongClick = {
                                    selectedPaths = if (isSelected) selectedPaths - apk.path else selectedPaths + apk.path
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FileThumbnail(entry = entry, thumbnailCache = thumbnailCache, size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(apk.metadata?.label ?: apk.fileName, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                Spacer(Modifier.width(6.dp))
                                val statusText = when {
                                    apk.metadata?.isInstalled == true && (apk.metadata.installedVersionCode ?: 0) < apk.metadata.versionCode -> "Update"
                                    apk.metadata?.isInstalled == true -> "Installed"
                                    else -> "New"
                                }
                                val statusColor = when (statusText) {
                                    "Installed" -> Color(0xFF4CAF50)
                                    "Update" -> Color(0xFFFFA726)
                                    else -> MaterialTheme.colorScheme.primary
                                }
                                Text(
                                    statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(statusColor.copy(alpha = 0.14f)).padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(apk.metadata?.versionName ?: apk.extension.uppercase(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                Text(FormatUtils.formatSize(apk.sizeBytes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                Text(FormatUtils.formatShortDate(apk.lastModified), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        SelectionDot(selected = isSelected, selectionMode = selectMode) {
                            selectedPaths = if (isSelected) selectedPaths - apk.path else selectedPaths + apk.path
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 14.dp))
                }
            }
        }

        if (selectedPaths.isNotEmpty()) {
            val targets = displayed.filter { it.path in selectedPaths }
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    BatchAction(if (rootEnabled) "Root Install" else "Install (${targets.size})", Icons.Rounded.Android) {
                        scope.launch {
                            if (rootEnabled) {
                                var ok = 0
                                targets.forEach { if (RootManager.installApkSilent(it.path).isSuccess) ok++ }
                                Toast.makeText(context, "Installed $ok/${targets.size} APK(s)", Toast.LENGTH_SHORT).show()
                                selectedPaths = emptySet(); refreshTick++
                            } else {
                                targets.forEach { IntentHelper.openFile(context, it.path, "application/vnd.android.package-archive") }
                                selectedPaths = emptySet()
                            }
                        }
                    }
                    BatchAction("Share", Icons.Rounded.Share) { IntentHelper.shareFiles(context, targets.map { it.path }) }
                    BatchAction("Delete", Icons.Rounded.DeleteOutline) {
                        scope.launch {
                            storageEngine.deletePermanently(targets.map { it.path })
                            Toast.makeText(context, "Deleted ${targets.size} APK(s)", Toast.LENGTH_SHORT).show()
                            selectedPaths = emptySet(); refreshTick++
                        }
                    }
                    if (targets.size == 1) {
                        BatchAction("Properties", Icons.Rounded.Info) {
                            onOpenProperties(storageEngine.toFileEntry(File(targets.first().path)))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppPropertiesDialog(
    app: AppInfoEntry,
    rootEnabled: Boolean,
    onDismiss: () -> Unit,
    onViewApkContent: () -> Unit,
    onUninstall: () -> Unit,
    onOpenApp: () -> Unit,
    onSystemInfo: () -> Unit
) {
    val context = LocalContext.current
    val signMd5 = remember(app.packageName) { ApkTools.getAppSignatureMd5(context, app.packageName) }
    val targetSdk = remember(app.packageName) {
        runCatching { context.packageManager.getApplicationInfo(app.packageName, 0).targetSdkVersion }.getOrNull()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Properties", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InstalledAppIcon(app.packageName)
                    Spacer(Modifier.width(12.dp))
                    Text(app.label, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                AppPropRow("Version:", "${app.versionName} (${app.versionCode})")
                AppPropRow("Size:", FormatUtils.formatSize(app.sizeBytes))
                AppPropRow("Package Name:", app.packageName)
                AppPropRow("Target Version:", targetSdk?.toString() ?: "—")
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("Sign MD5:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(102.dp))
                    Text(signMd5 ?: "—", style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(4.dp))
                Button(onClick = onViewApkContent, modifier = Modifier.fillMaxWidth(), shape = CircleShape) {
                    Text("View Apk content")
                }
                Button(onClick = onUninstall, modifier = Modifier.fillMaxWidth(), shape = CircleShape) {
                    Text(if (rootEnabled) "Uninstall (Root)" else "Uninstall")
                }
                TextButton(onClick = onSystemInfo, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Android App Settings", style = MaterialTheme.typography.labelMedium)
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = { TextButton(onClick = onOpenApp) { Text("Open") } }
    )
}

@Composable
private fun AppPropRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(102.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun RootBadge() {
    Text(
        text = "ROOT",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = Color(0xFF66BB6A),
        modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF66BB6A).copy(alpha = 0.16f)).padding(horizontal = 8.dp, vertical = 5.dp)
    )
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) Color.White else MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    )
}

@Composable
private fun InstalledAppIcon(packageName: String) {
    val context = LocalContext.current
    var bitmap by remember(packageName) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(packageName) {
        bitmap = withContext(Dispatchers.IO) {
            runCatching {
                val drawable = context.packageManager.getApplicationIcon(packageName)
                if (drawable is BitmapDrawable && drawable.bitmap != null) drawable.bitmap
                else {
                    val bmp = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bmp)
                    drawable.setBounds(0, 0, canvas.width, canvas.height)
                    drawable.draw(canvas)
                    bmp
                }
            }.getOrNull()
        }
    }

    val bmp = bitmap
    if (bmp != null) {
        Image(bitmap = bmp.asImageBitmap(), contentDescription = packageName, modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)))
    } else {
        Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF53C258).copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Android, null, tint = Color(0xFF53C258))
        }
    }
}

@Composable
private fun SelectionDot(selected: Boolean, selectionMode: Boolean, onClick: () -> Unit) {
    Box(modifier = Modifier.size(28.dp).clip(CircleShape).clickable { onClick() }, contentAlignment = Alignment.Center) {
        if (selectionMode) {
            if (selected) {
                Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(14.dp))
                }
            } else {
                Box(modifier = Modifier.size(22.dp).clip(CircleShape).border(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f), CircleShape))
            }
        } else {
            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)))
        }
    }
}

@Composable
private fun BatchAction(label: String, icon: ImageVector, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onClick() }.padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, label, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}
