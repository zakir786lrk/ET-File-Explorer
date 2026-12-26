package com.zakir786lrk.etfileexplorer.ui.browser

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.core.model.DocSubFilter
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import com.zakir786lrk.etfileexplorer.core.model.IconScale
import com.zakir786lrk.etfileexplorer.core.model.ViewMode
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import com.zakir786lrk.etfileexplorer.core.storage.ThumbnailCache
import com.zakir786lrk.etfileexplorer.ui.components.FileThumbnail
import com.zakir786lrk.etfileexplorer.ui.components.StoragePieIcon

/**
 * Matches Screenshot 1: 3x2 Documents filter bar (DOC / XLS / PPT / PDF / TXT / EBOOK).
 */
@Composable
fun DocumentsFilterBar(
    selectedFilter: DocSubFilter?,
    onSelect: (DocSubFilter?) -> Unit,
    modifier: Modifier = Modifier
) {
    val entries = DocSubFilter.entries
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            entries.chunked(3).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { f ->
                        val active = selectedFilter == f
                        val icon = when (f) {
                            DocSubFilter.DOC -> Icons.Rounded.Description
                            DocSubFilter.XLS -> Icons.Rounded.TableChart
                            DocSubFilter.PPT -> Icons.Rounded.Slideshow
                            DocSubFilter.PDF -> Icons.Rounded.PictureAsPdf
                            DocSubFilter.TXT -> Icons.Rounded.Description
                            DocSubFilter.EBOOK -> Icons.Rounded.Book
                        }
                        val tint = if (active) MaterialTheme.colorScheme.primary else Color(0xFF5DA9F6)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .clickable { onSelect(if (active) null else f) }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(tint.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = f.label, tint = tint, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                f.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Matches Screenshots 3, 8, 9, 11:
 * Left scrollable breadcrumb trail + right storage pie-chart pill button ("90%").
 */
@Composable
fun BreadcrumbBar(
    path: String,
    usedFraction: Float?,
    labelPrefix: String? = null,
    onSegmentClick: (String) -> Unit,
    onEditPathClick: () -> Unit,
    onPieClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val segments = path.trim('/').split('/').filter { it.isNotEmpty() }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onEditPathClick() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (labelPrefix != null) {
                    item {
                        Text(
                            text = labelPrefix,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    item {
                        Text(
                            text = "/",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onSegmentClick("/") }
                                .padding(horizontal = 6.dp, vertical = 3.dp)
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
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = seg,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isLast) FontWeight.Medium else FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onSegmentClick(targetPath) }
                                .padding(horizontal = 4.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (usedFraction != null) {
                Spacer(Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable { onPieClick() }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StoragePieIcon(usedFraction = usedFraction, size = 14.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${(usedFraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserContent(
    entries: List<FileEntry>,
    selectedPaths: Set<String>,
    pinnedPaths: Set<String>,
    viewMode: ViewMode,
    iconScale: IconScale,
    folderColors: Map<String, Long>,
    isLoading: Boolean,
    errorMessage: String?,
    thumbnailCache: ThumbnailCache,
    onRefresh: () -> Unit = {},
    onItemClick: (FileEntry) -> Unit,
    onItemLongClick: (FileEntry) -> Unit,
    onToggleSelect: (FileEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectionMode = selectedPaths.isNotEmpty()
    val listIconSize = when (iconScale) {
        IconScale.BIGGER -> 52.dp
        IconScale.MEDIUM -> 44.dp
        IconScale.SMALLER -> 34.dp
    }
    val gridColumns = when (iconScale) {
        IconScale.BIGGER -> 3
        IconScale.MEDIUM -> 4
        IconScale.SMALLER -> 5
    }
    val gridIconSize = when (iconScale) {
        IconScale.BIGGER -> 68.dp
        IconScale.MEDIUM -> 58.dp
        IconScale.SMALLER -> 46.dp
    }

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
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text("Empty folder", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        viewMode == ViewMode.GRID -> {
            PullToRefreshBox(
                isRefreshing = isLoading,
                onRefresh = onRefresh,
                modifier = modifier.fillMaxSize()
            ) {
                // Cardless clean grid matching Screenshot 8
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(entries, key = { it.path }) { entry ->
                        FileGridTile(
                            entry = entry,
                            selected = entry.path in selectedPaths,
                            selectionMode = selectionMode,
                            isPinned = entry.path in pinnedPaths,
                            customColor = folderColors[entry.path],
                            iconSize = gridIconSize,
                            thumbnailCache = thumbnailCache,
                            onClick = { onItemClick(entry) },
                            onLongClick = { onItemLongClick(entry) }
                        )
                    }
                }
            }
        }
        else -> {
            val listState = rememberLazyListState()
            val showThumb by remember(entries.size) {
                derivedStateOf { entries.size > 35 && listState.isScrollInProgress }
            }
            val thumbFraction by remember(entries.size) {
                derivedStateOf {
                    if (entries.isEmpty()) 0f
                    else (listState.firstVisibleItemIndex.toFloat() / entries.size.toFloat()).coerceIn(0f, 1f)
                }
            }
            PullToRefreshBox(
                isRefreshing = isLoading,
                onRefresh = onRefresh,
                modifier = modifier.fillMaxSize()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // List (Screenshot 3) or Compact (Screenshot 9) with subtle dividers and right dot/checkbox
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(entries, key = { it.path }) { entry ->
                            FileListRow(
                                entry = entry,
                                compact = viewMode == ViewMode.COMPACT,
                                selected = entry.path in selectedPaths,
                                selectionMode = selectionMode,
                                isPinned = entry.path in pinnedPaths,
                                customColor = folderColors[entry.path],
                                iconSize = listIconSize,
                                thumbnailCache = thumbnailCache,
                                onClick = { onItemClick(entry) },
                                onLongClick = { onLongClickSafe(entry, onItemLongClick) },
                                onDotClick = { onToggleSelect(entry) }
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                thickness = 0.6.dp,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                        }
                    }

                    // Fast-scroll position indicator for huge folders
                    if (showThumb) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 4.dp, top = (thumbFraction * 420).dp)
                                .width(5.dp)
                                .height(46.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.85f))
                        )
                    }
                }
            }
        }
    }
}

private fun onLongClickSafe(entry: FileEntry, cb: (FileEntry) -> Unit) = cb(entry)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileListRow(
    entry: FileEntry,
    compact: Boolean,
    selected: Boolean,
    selectionMode: Boolean,
    isPinned: Boolean,
    customColor: Long?,
    iconSize: androidx.compose.ui.unit.Dp,
    thumbnailCache: ThumbnailCache,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDotClick: () -> Unit
) {
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .alpha(if (entry.isHidden) 0.62f else 1f)
            .padding(
                start = 14.dp,
                end = 10.dp,
                top = if (compact) 7.dp else 10.dp,
                bottom = if (compact) 7.dp else 10.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FileThumbnail(
            entry = entry,
            thumbnailCache = thumbnailCache,
            customFolderColor = customColor,
            isPinnedToTop = isPinned,
            size = iconSize
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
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
            if (!compact) {
                Spacer(Modifier.height(3.dp))
                // Matches Screenshot 3: "6 item    drw    12/26/26 09:47 AM"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (entry.isDirectory) {
                            val cnt = entry.childCount
                            if (cnt != null) "$cnt item" else "Folder"
                        } else {
                            FormatUtils.formatSize(entry.size)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(78.dp),
                        maxLines = 1
                    )
                    Text(
                        text = entry.permissions.ifEmpty { if (entry.isDirectory) "drw" else "-rw" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = if (entry.lastModified > 0L) FormatUtils.formatShortDate(entry.lastModified) else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        // Right selection dot (idle) / circular checkbox (multi-select) — matches Screenshots 3, 9, 11
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .clickable(enabled = !entry.isZipEntry) { onDotClick() },
            contentAlignment = Alignment.Center
        ) {
            if (selectionMode) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f), CircleShape)
                    )
                }
            } else if (!entry.isZipEntry) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileGridTile(
    entry: FileEntry,
    selected: Boolean,
    selectionMode: Boolean,
    isPinned: Boolean,
    customColor: Long?,
    iconSize: androidx.compose.ui.unit.Dp,
    thumbnailCache: ThumbnailCache,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .alpha(if (entry.isHidden) 0.62f else 1f)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            FileThumbnail(
                entry = entry,
                thumbnailCache = thumbnailCache,
                customFolderColor = customColor,
                isPinnedToTop = isPinned,
                size = iconSize
            )
            if (selectionMode) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                        )
                        .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(12.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = entry.name,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
