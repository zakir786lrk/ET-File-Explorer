package com.zakir786lrk.etfileexplorer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import com.zakir786lrk.etfileexplorer.core.model.SortField
import com.zakir786lrk.etfileexplorer.core.model.SortOrder
import com.zakir786lrk.etfileexplorer.core.model.ViewMode
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import com.zakir786lrk.etfileexplorer.core.storage.StorageEngine

@Composable
fun TextInputDialog(
    title: String,
    initialValue: String = "",
    label: String = "Name",
    confirmLabel: String = "OK",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var value by remember { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(label) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (value.isNotBlank()) onConfirm(value.trim()) },
                enabled = value.isNotBlank()
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "Delete",
    destructive: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    confirmLabel,
                    color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun SortAndViewDialog(
    currentViewMode: ViewMode,
    currentSortField: SortField,
    currentSortOrder: SortOrder,
    foldersFirst: Boolean,
    onDismiss: () -> Unit,
    onApply: (ViewMode, SortField, SortOrder, Boolean) -> Unit
) {
    var viewMode by remember { mutableStateOf(currentViewMode) }
    var sortField by remember { mutableStateOf(currentSortField) }
    var sortOrder by remember { mutableStateOf(currentSortOrder) }
    var ff by remember { mutableStateOf(foldersFirst) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("View & Sort") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Layout", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ViewMode.entries.forEach { mode ->
                        val selected = viewMode == mode
                        Text(
                            text = mode.label,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .clickable { viewMode = mode }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Sort by", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                SortField.entries.forEach { field ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { sortField = field }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = sortField == field, onClick = { sortField = field })
                        Text(field.label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SortOrder.entries.forEach { order ->
                        Row(
                            modifier = Modifier.clickable { sortOrder = order },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = sortOrder == order, onClick = { sortOrder = order })
                            Text(order.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { ff = !ff },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = ff, onCheckedChange = { ff = it })
                    Text("Folders first", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onApply(viewMode, sortField, sortOrder, ff) }) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun PropertiesDialog(
    entry: FileEntry,
    storageEngine: StorageEngine,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var dirStats by remember { mutableStateOf<Pair<Long, Int>?>(null) }
    var md5 by remember { mutableStateOf<String?>(null) }
    var sha256 by remember { mutableStateOf<String?>(null) }
    var hashQuery by remember { mutableStateOf("") }

    LaunchedEffect(entry.path) {
        if (!entry.isZipEntry) {
            if (entry.isDirectory) {
                dirStats = storageEngine.computeDirectorySize(entry.path)
            } else if (entry.size <= 300L * 1024 * 1024) {
                md5 = storageEngine.computeChecksum(entry.path, "MD5").getOrNull()
                sha256 = storageEngine.computeChecksum(entry.path, "SHA-256").getOrNull()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(entry.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PropertyRow("Path", entry.path)
                PropertyRow("Type", if (entry.isDirectory) "Folder" else entry.mimeType)
                if (entry.isDirectory) {
                    val stats = dirStats
                    PropertyRow(
                        "Contents",
                        if (stats == null) "Calculating…" else "${stats.second} files (${FormatUtils.formatSize(stats.first)})"
                    )
                } else {
                    PropertyRow("Size", "${FormatUtils.formatSize(entry.size)} (${entry.size} bytes)")
                }
                PropertyRow("Modified", FormatUtils.formatDate(entry.lastModified))
                if (entry.isSymlink) {
                    PropertyRow("Symlink", entry.symlinkTarget ?: "Unknown target")
                }
                if (!entry.isDirectory && !entry.isZipEntry) {
                    HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Checksums", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    HashRow("MD5", md5 ?: "Computing…") { md5?.let { clipboard.setText(AnnotatedString(it)) } }
                    HashRow("SHA-256", sha256 ?: "Computing…") { sha256?.let { clipboard.setText(AnnotatedString(it)) } }
                    OutlinedTextField(
                        value = hashQuery,
                        onValueChange = { hashQuery = it.trim().lowercase() },
                        label = { Text("Verify hash") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (hashQuery.isNotEmpty()) {
                        val matched = hashQuery == md5 || hashQuery == sha256
                        Text(
                            text = if (matched) "Match verified" else "Does not match MD5 or SHA-256",
                            color = if (matched) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun PropertyRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun HashRow(label: String, value: String, onCopy: () -> Unit) {
    Column(modifier = Modifier.clickable { onCopy() }) {
        Text("$label (tap to copy)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace), maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun BatchRenameDialog(
    entries: List<FileEntry>,
    onDismiss: () -> Unit,
    onConfirm: (List<Pair<String, String>>) -> Unit
) {
    var find by remember { mutableStateOf("") }
    var replace by remember { mutableStateOf("") }
    var prefix by remember { mutableStateOf("") }
    var suffix by remember { mutableStateOf("") }
    var addNumbers by remember { mutableStateOf(false) }

    val preview = remember(entries, find, replace, prefix, suffix, addNumbers) {
        entries.mapIndexed { idx, entry ->
            val ext = if (!entry.isDirectory && entry.name.contains('.')) {
                ".${entry.name.substringAfterLast('.')}"
            } else ""
            val baseRaw = if (ext.isNotEmpty()) entry.name.removeSuffix(ext) else entry.name
            val replaced = if (find.isNotEmpty()) baseRaw.replace(find, replace) else baseRaw
            val number = if (addNumbers) "_${(idx + 1).toString().padStart(2, '0')}" else ""
            entry.path to "$prefix$replaced$suffix$number$ext"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Batch Rename (${entries.size})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(find, { find = it }, label = { Text("Find") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(replace, { replace = it }, label = { Text("Replace") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(prefix, { prefix = it }, label = { Text("Prefix") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(suffix, { suffix = it }, label = { Text("Suffix") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.clickable { addNumbers = !addNumbers },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = addNumbers, onCheckedChange = { addNumbers = it })
                    Text("Append sequence numbers (_01, _02…)", style = MaterialTheme.typography.bodySmall)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("Preview", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                LazyColumn(modifier = Modifier.heightIn(max = 150.dp)) {
                    items(preview.take(25)) { (oldPath, newName) ->
                        val oldName = oldPath.substringAfterLast('/')
                        Text(
                            text = "$oldName → $newName",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(preview) }) { Text("Rename") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun FolderColorDialog(
    currentColorHex: Long?,
    onDismiss: () -> Unit,
    onPick: (Long?) -> Unit
) {
    val palette = listOf(
        null,
        0xFF1E88E5,
        0xFF26A69A,
        0xFF66BB6A,
        0xFFEF8C00,
        0xFFE53935,
        0xFFAB47BC,
        0xFF5C6BC0,
        0xFF78909C
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Folder Icon Color") },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                palette.take(5).forEach { colorHex ->
                    ColorSwatch(colorHex, selected = currentColorHex == colorHex) { onPick(colorHex) }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                palette.drop(5).forEach { colorHex ->
                    ColorSwatch(colorHex, selected = currentColorHex == colorHex) { onPick(colorHex) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
private fun ColorSwatch(colorHex: Long?, selected: Boolean, onClick: () -> Unit) {
    val color = colorHex?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                shape = CircleShape
            )
            .clickable { onClick() }
    )
}
