package com.zakir786lrk.etfileexplorer.ui.browser

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import com.zakir786lrk.etfileexplorer.core.model.ViewMode
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import com.zakir786lrk.etfileexplorer.core.storage.ThumbnailCache
import com.zakir786lrk.etfileexplorer.ui.components.FileThumbnail

@Composable
fun BreadcrumbBar(
    path: String,
    labelPrefix: String? = null,
    onSegmentClick: (String) -> Unit,
    onEditPathClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val segments = path.trim('/').split('/').filter { it.isNotEmpty() }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onEditPathClick() }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (labelPrefix != null) {
                item {
                    Text(
                        text = labelPrefix,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            } else {
                item {
                    Text(
                        text = "/",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSegmentClick("/") }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
                items(segments.size) { index ->
                    val seg = segments[index]
                    val targetPath = "/" + segments.take(index + 1).joinToString("/")
                    val isLast = index == segments.lastIndex
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = seg,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isLast) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (isLast) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSegmentClick(targetPath) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BrowserContent(
    entries: List<FileEntry>,
    selectedPaths: Set<String>,
    viewMode: ViewMode,
    gridColumns: Int,
    folderColors: Map<String, Long>,
    isLoading: Boolean,
    errorMessage: String?,
    thumbnailCache: ThumbnailCache,
    onItemClick: (FileEntry) -> Unit,
    onItemLongClick: (FileEntry) -> Unit,
    onItemMenuClick: (FileEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isLoading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        errorMessage != null -> Box(
            modifier.fillMaxSize().padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(errorMessage, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        entries.isEmpty() -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Rounded.FolderOpen,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text("Empty folder", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        viewMode == ViewMode.GRID -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(gridColumns.coerceIn(2, 5)),
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(entries, key = { it.path }) { entry ->
                    FileGridTile(
                        entry = entry,
                        selected = entry.path in selectedPaths,
                        customColor = folderColors[entry.path],
                        thumbnailCache = thumbnailCache,
                        onClick = { onItemClick(entry) },
                        onLongClick = { onItemLongClick(entry) }
                    )
                }
            }
        }
        else -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(entries, key = { it.path }) { entry ->
                    FileListRow(
                        entry = entry,
                        detailed = viewMode == ViewMode.DETAILED,
                        selected = entry.path in selectedPaths,
                        customColor = folderColors[entry.path],
                        thumbnailCache = thumbnailCache,
                        onClick = { onItemClick(entry) },
                        onLongClick = { onItemLongClick(entry) },
                        onMenuClick = { onItemMenuClick(entry) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileListRow(
    entry: FileEntry,
    detailed: Boolean,
    selected: Boolean,
    customColor: Long?,
    thumbnailCache: ThumbnailCache,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .alpha(if (entry.isHidden) 0.65f else 1f)
            .padding(start = 14.dp, end = 4.dp, top = if (detailed) 10.dp else 7.dp, bottom = if (detailed) 10.dp else 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            FileThumbnail(
                entry = entry,
                thumbnailCache = thumbnailCache,
                customFolderColor = customColor,
                size = if (detailed) 46.dp else 40.dp
            )
            if (selected) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.BottomEnd)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(9.dp))
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    maxLines = if (detailed) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (entry.isSymlink) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        Icons.Rounded.Link,
                        contentDescription = "Symlink",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            val meta = buildString {
                if (entry.isDirectory) {
                    val count = entry.childCount
                    append(if (count != null) "$count items" else "Folder")
                } else {
                    append(FormatUtils.formatSize(entry.size))
                }
                if (entry.lastModified > 0L) {
                    append("  ·  ")
                    append(if (detailed) FormatUtils.formatDate(entry.lastModified) else FormatUtils.formatShortDate(entry.lastModified))
                }
                if (detailed && entry.isSymlink && entry.symlinkTarget != null) {
                    append("  → ${entry.symlinkTarget}")
                }
            }
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onMenuClick) {
            Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileGridTile(
    entry: FileEntry,
    selected: Boolean,
    customColor: Long?,
    thumbnailCache: ThumbnailCache,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .alpha(if (entry.isHidden) 0.65f else 1f)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box {
                FileThumbnail(
                    entry = entry,
                    thumbnailCache = thumbnailCache,
                    customFolderColor = customColor,
                    size = 56.dp
                )
                if (selected) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(18.dp)
                            .align(Alignment.TopEnd)
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(9.dp))
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = entry.name,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            if (!entry.isDirectory) {
                Text(
                    text = FormatUtils.formatSize(entry.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
