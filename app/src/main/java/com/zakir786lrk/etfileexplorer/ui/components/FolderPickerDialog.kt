package com.zakir786lrk.etfileexplorer.ui.components

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.core.model.ConflictAction
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import com.zakir786lrk.etfileexplorer.core.model.SortField
import com.zakir786lrk.etfileexplorer.core.model.SortOrder
import com.zakir786lrk.etfileexplorer.core.storage.StorageEngine
import kotlinx.coroutines.launch
import java.io.File

/**
 * Visual directory picker for Move To, Copy To, and Share "Save To" — no manual path typing!
 */
@Composable
fun FolderPickerDialog(
    title: String,
    confirmLabel: String,
    initialPath: String,
    storageEngine: StorageEngine,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var currentPath by remember { mutableStateOf(initialPath) }
    var folders by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var showNewFolder by remember { mutableStateOf(false) }

    LaunchedEffect(currentPath, refreshTick) {
        folders = storageEngine.listDirectory(
            path = currentPath,
            showHidden = false,
            sortField = SortField.NAME,
            sortOrder = SortOrder.ASC,
            foldersFirst = true
        ).getOrDefault(emptyList()).filter { it.isDirectory }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val parent = File(currentPath).parent
                            if (parent != null) currentPath = parent
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Up", modifier = Modifier.size(18.dp))
                    }
                    Text(
                        currentPath,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showNewFolder = true }, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.CreateNewFolder, contentDescription = "New folder", modifier = Modifier.size(18.dp))
                    }
                }
            }
        },
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 320.dp)) {
                if (folders.isEmpty()) {
                    item {
                        Text(
                            "No subfolders — tap \"$confirmLabel\" to use this folder.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                } else {
                    items(folders, key = { it.path }) { folder ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { currentPath = folder.path }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Folder, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text(folder.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(currentPath) }) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showNewFolder) {
        TextInputDialog("New Folder", label = "Folder name", confirmLabel = "Create", onDismiss = { showNewFolder = false }) { name ->
            showNewFolder = false
            scope.launch {
                storageEngine.createFolder(currentPath, name).onSuccess {
                    refreshTick++
                }.onFailure {
                    Toast.makeText(context, it.message ?: "Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

@Composable
fun ConflictResolutionDialog(
    conflictCount: Int,
    onDismiss: () -> Unit,
    onPick: (ConflictAction) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("File already exists ($conflictCount)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Choose how to handle duplicate file names in the destination folder:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                ConflictOption("Rename (keep both)") { onPick(ConflictAction.RENAME) }
                ConflictOption("Overwrite existing") { onPick(ConflictAction.OVERWRITE) }
                ConflictOption("Overwrite if newer") { onPick(ConflictAction.OVERWRITE_IF_NEWER) }
                ConflictOption("Skip existing") { onPick(ConflictAction.SKIP) }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ConflictOption(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp)
    )
}
