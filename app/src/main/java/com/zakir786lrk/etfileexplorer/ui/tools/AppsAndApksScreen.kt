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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class AppSectionMode(val label: String) {
    APPS("Apps"),
    APKS("APKs")
}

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
 * Matches Screenshot 1 pill bar + adds both Installed Apps and Local APKs modes,
 * plus multi-select batch install / uninstall (silent via Root when Root Explorer is ON!).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppsAndApksPane(
    storageEngine: StorageEngine,
    thumbnailCache: ThumbnailCache,
    rootEnabled: Boolean,
    onOpenProperties: (FileEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sectionMode by remember { mutableStateOf(AppSectionMode.APPS) }
    var installedFilter by remember { mutableStateOf(InstalledFilter.USER) }
    var apkFilter by remember { mutableStateOf(ApkFilter.ALL) }

    var allApps by remember { mutableStateOf<List<AppInfoEntry>>(emptyList()) }
    var allApks by remember { mutableStateOf<List<ApkFileEntry>>(emptyList()) }
    var loadingApps by remember { mutableStateOf(true) }
    var loadingApks by remember { mutableStateOf(false) }
    var refreshTick by remember { mutableIntStateOf(0) }

    var selectedPackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedApkPaths by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(refreshTick) {
        loadingApps = true
        allApps = storageEngine.listInstalledApps(includeSystem = true)
        loadingApps = false
    }

    LaunchedEffect(sectionMode, refreshTick) {
        if (sectionMode == AppSectionMode.APKS) {
            loadingApks = true
            allApks = ApkTools.scanApkFiles(context, storageEngine.primaryStoragePath())
            loadingApks = false
        }
    }

    val displayedApps = remember(allApps, installedFilter) {
        when (installedFilter) {
            InstalledFilter.USER -> allApps.filter { !it.isSystemApp }
            InstalledFilter.SYSTEM -> allApps.filter { it.isSystemApp }
            InstalledFilter.ALL -> allApps
        }.sortedByDescending { it.lastUpdateTime }
    }

    val displayedApks = remember(allApks, apkFilter) {
        when (apkFilter) {
            ApkFilter.NOT_INSTALLED -> allApks.filter { it.metadata?.isInstalled != true }
            ApkFilter.INSTALLED -> allApks.filter { it.metadata?.isInstalled == true }
            ApkFilter.ALL -> allApks
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Primary Mode Switch (Apps vs APKs)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppSectionMode.entries.forEach { mode ->
                val selected = sectionMode == mode
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable {
                            sectionMode = mode
                            selectedPackages = emptySet()
                            selectedApkPaths = emptySet()
                        }
                        .padding(horizontal = 18.dp, vertical = 7.dp)
                )
            }
            if (rootEnabled) {
                Spacer(Modifier.weight(1f))
                Text(
                    text = "ROOT",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF66BB6A),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF66BB6A).copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }

        // Pill Filter Bar matching Screenshot 1
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (sectionMode == AppSectionMode.APPS) {
                InstalledFilter.entries.forEach { f ->
                    FilterPill(label = f.label, selected = installedFilter == f) {
                        installedFilter = f
                        selectedPackages = emptySet()
                    }
                }
            } else {
                ApkFilter.entries.forEach { f ->
                    FilterPill(label = f.label, selected = apkFilter == f) {
                        apkFilter = f
                        selectedApkPaths = emptySet()
                    }
                }
            }
        }

        val listWeight = Modifier.weight(1f)
        if (sectionMode == AppSectionMode.APPS) {
            if (loadingApps) {
                Box(listWeight.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                val selectMode = selectedPackages.isNotEmpty()
                LazyColumn(modifier = listWeight.fillMaxWidth()) {
                    items(displayedApps, key = { it.packageName }) { app ->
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
                                            IntentHelper.openAppInfo(context, app.packageName)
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
                                // Matches Screenshot 1: "0.2.0    1.63 MB    12/26/26 10:53 AM"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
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
        } else {
            if (loadingApks) {
                Box(listWeight.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else if (displayedApks.isEmpty()) {
                Box(listWeight.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No APK files found for this filter", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                val selectMode = selectedApkPaths.isNotEmpty()
                LazyColumn(modifier = listWeight.fillMaxWidth()) {
                    items(displayedApks, key = { it.path }) { apk ->
                        val isSelected = apk.path in selectedApkPaths
                        val entry = remember(apk.path) { storageEngine.toFileEntry(File(apk.path)) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else Color.Transparent)
                                .combinedClickable(
                                    onClick = {
                                        if (selectMode) {
                                            selectedApkPaths = if (isSelected) selectedApkPaths - apk.path else selectedApkPaths + apk.path
                                        } else {
                                            onOpenProperties(entry)
                                        }
                                    },
                                    onLongClick = {
                                        selectedApkPaths = if (isSelected) selectedApkPaths - apk.path else selectedApkPaths + apk.path
                                    }
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FileThumbnail(entry = entry, thumbnailCache = thumbnailCache, size = 44.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        apk.metadata?.label ?: apk.fileName,
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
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
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(statusColor.copy(alpha = 0.14f))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                                Spacer(Modifier.height(3.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(apk.metadata?.versionName ?: apk.extension.uppercase(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    Text(FormatUtils.formatSize(apk.sizeBytes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    Text(FormatUtils.formatShortDate(apk.lastModified), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            SelectionDot(selected = isSelected, selectionMode = selectMode) {
                                selectedApkPaths = if (isSelected) selectedApkPaths - apk.path else selectedApkPaths + apk.path
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 14.dp))
                    }
                }
            }
        }

        // Multi-select batch bar for Apps
        if (sectionMode == AppSectionMode.APPS && selectedPackages.isNotEmpty()) {
            val targets = displayedApps.filter { it.packageName in selectedPackages }
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    BatchAction("Backup (${targets.size})", Icons.Rounded.SaveAlt) {
                        scope.launch {
                            var ok = 0
                            targets.forEach { if (storageEngine.exportApk(it).isSuccess) ok++ }
                            Toast.makeText(context, "Backed up $ok APK(s) to Downloads/ETFileExplorer/Backups", Toast.LENGTH_LONG).show()
                            selectedPackages = emptySet()
                        }
                    }
                    BatchAction(if (rootEnabled) "Root Uninstall" else "Uninstall", Icons.Rounded.DeleteOutline) {
                        scope.launch {
                            if (rootEnabled) {
                                var ok = 0
                                targets.forEach { app ->
                                    val r = if (app.isSystemApp) RootManager.uninstallSystemAppForUser(app.packageName)
                                    else RootManager.uninstallAppSilent(app.packageName)
                                    if (r.isSuccess) ok++
                                }
                                Toast.makeText(context, "Uninstalled $ok/${targets.size} app(s)", Toast.LENGTH_SHORT).show()
                                selectedPackages = emptySet()
                                refreshTick++
                            } else {
                                targets.forEach { IntentHelper.requestUninstall(context, it.packageName) }
                                selectedPackages = emptySet()
                            }
                        }
                    }
                    if (targets.size == 1) {
                        BatchAction("Info", Icons.Rounded.Info) {
                            IntentHelper.openAppInfo(context, targets.first().packageName)
                        }
                    }
                }
            }
        }

        // Multi-select batch bar for APKs
        if (sectionMode == AppSectionMode.APKS && selectedApkPaths.isNotEmpty()) {
            val targets = displayedApks.filter { it.path in selectedApkPaths }
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    BatchAction(if (rootEnabled) "Root Install" else "Install (${targets.size})", Icons.Rounded.Android) {
                        scope.launch {
                            if (rootEnabled) {
                                var ok = 0
                                targets.forEach { apk ->
                                    if (RootManager.installApkSilent(apk.path).isSuccess) ok++
                                }
                                Toast.makeText(context, "Installed $ok/${targets.size} APK(s)", Toast.LENGTH_SHORT).show()
                                selectedApkPaths = emptySet()
                                refreshTick++
                            } else {
                                targets.forEach { IntentHelper.openFile(context, it.path, "application/vnd.android.package-archive") }
                                selectedApkPaths = emptySet()
                            }
                        }
                    }
                    BatchAction("Share", Icons.Rounded.Share) {
                        IntentHelper.shareFiles(context, targets.map { it.path })
                    }
                    BatchAction("Delete", Icons.Rounded.DeleteOutline) {
                        scope.launch {
                            storageEngine.deletePermanently(targets.map { it.path })
                            Toast.makeText(context, "Deleted ${targets.size} APK(s)", Toast.LENGTH_SHORT).show()
                            selectedApkPaths = emptySet()
                            refreshTick++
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
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = packageName,
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
        )
    } else {
        Box(
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF53C258).copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Android, contentDescription = null, tint = Color(0xFF53C258))
        }
    }
}

@Composable
private fun SelectionDot(selected: Boolean, selectionMode: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(28.dp).clip(CircleShape).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (selectionMode) {
            if (selected) {
                Box(
                    modifier = Modifier.size(22.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(14.dp))
                }
            } else {
                Box(
                    modifier = Modifier.size(22.dp).clip(CircleShape)
                        .border(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f), CircleShape)
                )
            }
        } else {
            Box(
                modifier = Modifier.size(7.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
            )
        }
    }
}

@Composable
private fun BatchAction(label: String, icon: ImageVector, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onClick() }.padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}
