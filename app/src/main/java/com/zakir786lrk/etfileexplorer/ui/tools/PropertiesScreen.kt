package com.zakir786lrk.etfileexplorer.ui.tools

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.core.model.ApkMetadata
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import com.zakir786lrk.etfileexplorer.core.storage.ApkTools
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import com.zakir786lrk.etfileexplorer.core.storage.IntentHelper
import com.zakir786lrk.etfileexplorer.core.storage.RootManager
import com.zakir786lrk.etfileexplorer.core.storage.StorageEngine
import com.zakir786lrk.etfileexplorer.core.storage.ThumbnailCache
import com.zakir786lrk.etfileexplorer.ui.components.FileThumbnail
import kotlinx.coroutines.launch
import java.io.File

/**
 * Unified single-page Properties screen combining general file info, clickable path,
 * APK package details, inline MD5/SHA-1/SHA-256 checksums + verification, and root chmod.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertiesScreen(
    entry: FileEntry,
    storageEngine: StorageEngine,
    thumbnailCache: ThumbnailCache,
    rootEnabled: Boolean,
    onBack: () -> Unit,
    onOpenContainingFolder: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val file = remember(entry.path) { File(entry.path) }

    var dirStats by remember { mutableStateOf<Pair<Long, Int>?>(null) }
    var apkMeta by remember { mutableStateOf<ApkMetadata?>(null) }
    var md5 by remember { mutableStateOf<String?>(null) }
    var sha1 by remember { mutableStateOf<String?>(null) }
    var sha256 by remember { mutableStateOf<String?>(null) }
    var hashQuery by remember { mutableStateOf("") }
    var chmodInput by remember { mutableStateOf("0644") }

    LaunchedEffect(entry.path) {
        if (!entry.isZipEntry) {
            if (entry.isDirectory) {
                dirStats = storageEngine.computeDirectorySize(entry.path)
            } else {
                if (entry.extension.equals("apk", true)) {
                    apkMeta = ApkTools.inspectApk(context, entry.path)
                }
                if (entry.size <= 400L * 1024 * 1024) {
                    md5 = storageEngine.computeChecksum(entry.path, "MD5").getOrNull()
                    sha1 = storageEngine.computeChecksum(entry.path, "SHA-1").getOrNull()
                    sha256 = storageEngine.computeChecksum(entry.path, "SHA-256").getOrNull()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Properties") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with thumbnail + title
            Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FileThumbnail(entry = entry, thumbnailCache = thumbnailCache, size = 56.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                entry.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                if (entry.isDirectory) "Folder" else entry.mimeType,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!entry.isDirectory && !entry.isZipEntry) {
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (entry.extension.equals("apk", true)) {
                                Button(
                                    onClick = { IntentHelper.openFile(context, entry.path, "application/vnd.android.package-archive") },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Android, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Install")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { IntentHelper.openFile(context, entry.path, entry.mimeType, forceChooser = true) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.OpenInNew, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Open")
                                }
                            }
                            OutlinedButton(
                                onClick = { IntentHelper.shareFiles(context, listOf(entry.path)) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Share, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Share")
                            }
                        }
                    }
                }
            }

            // General info table
            Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(16.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InfoRow("Type", if (entry.isDirectory) "Folder" else "File")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Path:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(96.dp)
                        )
                        Text(
                            entry.path,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.primary,
                                textDecoration = TextDecoration.Underline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    val parent = file.parent ?: return@clickable
                                    onOpenContainingFolder(parent)
                                }
                        )
                    }
                    if (entry.isDirectory) {
                        val s = dirStats
                        InfoRow(
                            "Contents",
                            if (s == null) "Calculating…" else "${s.second} file(s) · ${FormatUtils.formatSize(s.first)}"
                        )
                    } else {
                        InfoRow("Size", "${FormatUtils.formatSize(entry.size)} (%,d Bytes)".format(entry.size))
                    }
                    InfoRow("Modified", FormatUtils.formatDate(entry.lastModified))
                    if (!entry.isZipEntry) {
                        InfoRow("Readable", if (file.canRead()) "Yes" else "No")
                        InfoRow("Writable", if (file.canWrite()) "Yes" else "No")
                        InfoRow("Hidden", if (entry.isHidden) "Yes" else "No")
                    }
                    if (entry.isSymlink) {
                        InfoRow("Symlink →", entry.symlinkTarget ?: "Unknown")
                    }
                }
            }

            // APK Package Details (inline, auto-populated for .apk!)
            apkMeta?.let { meta ->
                Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(16.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("APK Details", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        InfoRow("App Name", meta.label)
                        InfoRow("Package", meta.packageName)
                        InfoRow("Version", "${meta.versionName} (${meta.versionCode})")
                        InfoRow("SDK", "Min ${meta.minSdk} · Target ${meta.targetSdk}")
                        InfoRow(
                            "Status",
                            if (meta.isInstalled) "Installed (v${meta.installedVersionName ?: "?"})"
                            else "Not installed"
                        )
                    }
                }
            }

            // Inline File Checksums (no second screen!)
            if (!entry.isDirectory && !entry.isZipEntry) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(16.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("File Checksums", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        ChecksumRow("MD5", md5) { md5?.let { clipboard.setText(AnnotatedString(it)); Toast.makeText(context, "MD5 copied", Toast.LENGTH_SHORT).show() } }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ChecksumRow("SHA-1", sha1) { sha1?.let { clipboard.setText(AnnotatedString(it)); Toast.makeText(context, "SHA-1 copied", Toast.LENGTH_SHORT).show() } }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ChecksumRow("SHA-256", sha256) { sha256?.let { clipboard.setText(AnnotatedString(it)); Toast.makeText(context, "SHA-256 copied", Toast.LENGTH_SHORT).show() } }

                        OutlinedTextField(
                            value = hashQuery,
                            onValueChange = { hashQuery = it.trim().lowercase() },
                            label = { Text("Verify hash (paste MD5 / SHA-1 / SHA-256)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (hashQuery.isNotEmpty()) {
                            val match = hashQuery == md5 || hashQuery == sha1 || hashQuery == sha256
                            Text(
                                text = if (match) "Checksum verified — exact match!" else "Does not match MD5, SHA-1, or SHA-256",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = if (match) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // Root chmod / chown / remount RO-RW controls
            if (rootEnabled && !entry.isZipEntry) {
                var chownInput by remember { mutableStateOf("0:0") }
                Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(16.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Root Permissions", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = chmodInput,
                                onValueChange = { chmodInput = it.filter { c -> c in '0'..'7' }.take(4) },
                                label = { Text("chmod (octal)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                scope.launch {
                                    RootManager.chmod(entry.path, chmodInput.ifBlank { "0644" })
                                        .onSuccess { Toast.makeText(context, "chmod updated", Toast.LENGTH_SHORT).show() }
                                        .onFailure { Toast.makeText(context, it.message ?: "chmod failed", Toast.LENGTH_SHORT).show() }
                                }
                            }) { Text("Apply") }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = chownInput,
                                onValueChange = { chownInput = it },
                                label = { Text("chown (uid:gid)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                scope.launch {
                                    RootManager.chown(entry.path, chownInput.ifBlank { "0:0" })
                                        .onSuccess { Toast.makeText(context, "chown updated", Toast.LENGTH_SHORT).show() }
                                        .onFailure { Toast.makeText(context, it.message ?: "chown failed", Toast.LENGTH_SHORT).show() }
                                }
                            }) { Text("Apply") }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            "$label:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(96.dp)
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ChecksumRow(label: String, value: String?, onCopy: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = value != null) { onCopy() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value ?: "Computing…",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (value != null) {
            IconButton(onClick = onCopy) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy $label", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
