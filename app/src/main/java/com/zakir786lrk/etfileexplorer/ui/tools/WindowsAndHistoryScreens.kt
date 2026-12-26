package com.zakir786lrk.etfileexplorer.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.core.model.BrowserTab
import com.zakir786lrk.etfileexplorer.core.model.HistoryItem
import com.zakir786lrk.etfileexplorer.core.model.StorageVolumeInfo
import com.zakir786lrk.etfileexplorer.core.model.TabDestination
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils

/**
 * Matches Screenshot 7: 2-column tab overview with lock badge (top-left),
 * red minus close badge (top-right), active border + check badge (bottom-right),
 * and title centered underneath.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WindowsScreen(
    tabs: List<BrowserTab>,
    activeTabIndex: Int,
    tabPreviews: Map<String, List<String>> = emptyMap(),
    onBack: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onToggleLock: (String) -> Unit,
    onCloseTab: (Int) -> Unit,
    onCloseAllUnlocked: () -> Unit,
    onNewTab: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Windows") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onCloseAllUnlocked) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Close unlocked tabs")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewTab) {
                Icon(Icons.Rounded.Add, contentDescription = "New window")
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            itemsIndexed(tabs) { idx, tab ->
                val isActive = idx == activeTabIndex
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.95f)
                                .border(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectTab(idx) }
                        ) {
                            val previewItems = tabPreviews[tab.id].orEmpty()
                            if (previewItems.isNotEmpty()) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        when (val d = tab.destination) {
                                            TabDestination.Home -> "Home"
                                            is TabDestination.Folder -> d.path
                                            is TabDestination.SafFolder -> d.label
                                            is TabDestination.Category -> d.category.label
                                            is TabDestination.ZipArchive -> d.archivePath.substringAfterLast('/')
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    previewItems.take(6).forEach { itemName ->
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Folder, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f), modifier = Modifier.size(12.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text(itemName, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = when (tab.destination) {
                                            TabDestination.Home -> Icons.Rounded.Home
                                            is TabDestination.Folder -> Icons.Rounded.Folder
                                            else -> Icons.Rounded.Storage
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = when (val d = tab.destination) {
                                            TabDestination.Home -> "Categories & Tools"
                                            is TabDestination.Folder -> d.path
                                            is TabDestination.SafFolder -> d.label
                                            is TabDestination.Category -> d.category.label
                                            is TabDestination.ZipArchive -> d.archivePath.substringAfterLast('/')
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Top-left Lock / Unlock badge
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .align(Alignment.TopStart)
                                .offset(x = (-6).dp, y = (-6).dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (tab.isLocked) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                                .clickable { onToggleLock(tab.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (tab.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                contentDescription = if (tab.isLocked) "Unlock tab" else "Lock tab",
                                tint = if (tab.isLocked) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        // Top-right red close button (unlocked & more than 1 tab)
                        if (!tab.isLocked && tabs.size > 1) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .align(Alignment.TopEnd)
                                    .offset(x = 8.dp, y = (-8).dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE53935))
                                    .clickable { onCloseTab(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Close tab", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }

                        // Bottom-right active checkmark
                        if (isActive) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 4.dp, y = 6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = "Active", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = tab.title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Matches Screenshot 10: Device + Storage summary rows, then visited paths history list.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    volumes: List<StorageVolumeInfo>,
    history: List<HistoryItem>,
    onBack: () -> Unit,
    onClearHistory: () -> Unit,
    onOpenPath: (String, Boolean) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("History") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (history.isNotEmpty()) {
                        IconButton(onClick = onClearHistory) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear history")
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            item {
                HistoryRow(
                    iconText = "/",
                    label = "Device",
                    onClick = { onOpenPath("/", true) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
            items(volumes, key = { it.id }) { vol ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPath(vol.path, true) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(16.dp))
                    Text(
                        "${vol.label} (${FormatUtils.formatSize(vol.usedBytes)} / ${FormatUtils.formatSize(vol.totalBytes)})",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
            items(history, key = { "${it.path}_${it.visitedAt}" }) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPath(item.path, item.isDirectory) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when {
                            item.isDirectory -> Icons.Rounded.Folder
                            item.extension.equals("apk", true) -> Icons.Rounded.Android
                            else -> Icons.Rounded.InsertDriveFile
                        },
                        contentDescription = null,
                        tint = when {
                            item.isDirectory -> MaterialTheme.colorScheme.primary
                            item.extension.equals("apk", true) -> Color(0xFF53C258)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Text(
                        text = item.path,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
private fun HistoryRow(iconText: String, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(iconText, style = MaterialTheme.typography.titleMedium, modifier = Modifier.width(24.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
