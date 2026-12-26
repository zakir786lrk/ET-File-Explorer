package com.zakir786lrk.etfileexplorer.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Http
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.core.model.BookmarkItem
import com.zakir786lrk.etfileexplorer.core.model.FileCategory
import com.zakir786lrk.etfileexplorer.core.model.OverlayScreen
import com.zakir786lrk.etfileexplorer.core.model.StorageVolumeInfo
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import com.zakir786lrk.etfileexplorer.ui.components.StoragePieIcon

private data class CategoryTileData(
    val category: FileCategory,
    val icon: ImageVector,
    val tint: Color
)

private data class QuickGridItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

// Separate APKs and Apps tiles on Home dashboard (4x2)
private val mainCategoryTiles = listOf(
    CategoryTileData(FileCategory.IMAGES, Icons.Rounded.Image, Color(0xFFE0B422)),
    CategoryTileData(FileCategory.VIDEOS, Icons.Rounded.VideoFile, Color(0xFF26C6DA)),
    CategoryTileData(FileCategory.AUDIO, Icons.Rounded.AudioFile, Color(0xFF9C6ADE)),
    CategoryTileData(FileCategory.DOCUMENTS, Icons.Rounded.Description, Color(0xFFEF7A4B)),
    CategoryTileData(FileCategory.APKS, Icons.Rounded.Android, Color(0xFF53C258)),
    CategoryTileData(FileCategory.APPS, Icons.Rounded.Apps, Color(0xFF29B6F6)),
    CategoryTileData(FileCategory.ARCHIVES, Icons.Rounded.FolderZip, Color(0xFFFFA726)),
    CategoryTileData(FileCategory.DOWNLOADS, Icons.Rounded.Download, Color(0xFF5C6BC0))
)

@Composable
fun HomeScreen(
    volumes: List<StorageVolumeInfo>,
    bookmarks: List<BookmarkItem>,
    trashCount: Int,
    hasAllFilesAccess: Boolean,
    collapsedSections: Set<String>,
    onToggleSection: (String) -> Unit,
    onRequestAccess: () -> Unit,
    onOpenFolder: (String) -> Unit,
    onOpenCategory: (FileCategory) -> Unit,
    onOpenOverlay: (OverlayScreen) -> Unit,
    safMounts: List<Pair<String, String>> = emptyList(),
    onOpenSafMount: (String, String) -> Unit = { _, _ -> },
    onMountSaf: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!hasAllFilesAccess) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("All Files Access Needed", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Allow access so ET can manage your device storage.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = onRequestAccess) { Text("Allow") }
                    }
                }
            }
        }

        // Card 1: 4x2 Category Grid (separate APKs & Apps!)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 16.dp, horizontal = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    mainCategoryTiles.chunked(4).forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            row.forEach { tile ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onOpenCategory(tile.category) }
                                        .padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(tile.tint.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = tile.icon,
                                            contentDescription = tile.category.label,
                                            tint = tile.tint,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = tile.category.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Card 2: Compact single-line Storage Row with pie chart icon
        volumes.forEach { vol ->
            item(key = "vol_${vol.id}") {
                StorageCompactCard(
                    volume = vol,
                    onClick = { onOpenFolder(vol.path) },
                    onPieClick = { onOpenOverlay(OverlayScreen.DiskAnalyzer) }
                )
            }
        }

        // Mounted SAF removable SD / USB drives
        if (safMounts.isNotEmpty()) {
            safMounts.forEach { (uri, label) ->
                item(key = "saf_$uri") {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().clickable { onOpenSafMount(uri, label) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.SdStorage, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(label, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("SAF Removable Drive", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Card 3: Collapsible Cleaner Section (matches Screenshot 1, dropped VIP/disguised items)
        item {
            CollapsibleSectionCard(
                title = "Cleaner",
                collapsed = "cleaner" in collapsedSections,
                onToggle = { onToggleSection("cleaner") },
                items = listOf(
                    QuickGridItem("Cleaner", Icons.Rounded.CleaningServices) { onOpenOverlay(OverlayScreen.Cleaner) },
                    QuickGridItem("Large Files", Icons.Rounded.Storage) { onOpenOverlay(OverlayScreen.LargeFiles) },
                    QuickGridItem("Duplicates", Icons.Rounded.FileCopy) { onOpenOverlay(OverlayScreen.DuplicateFinder) },
                    QuickGridItem("Empty dirs", Icons.Rounded.FolderOff) { onOpenOverlay(OverlayScreen.Cleaner) }
                )
            )
        }

        // Card 4: Collapsible Tools Section (matches Screenshot 1, respecting user's drops)
        item {
            CollapsibleSectionCard(
                title = "Tools",
                collapsed = "tools" in collapsedSections,
                onToggle = { onToggleSection("tools") },
                items = listOf(
                    QuickGridItem("Analyze", Icons.Rounded.PieChart) { onOpenOverlay(OverlayScreen.DiskAnalyzer) },
                    QuickGridItem(
                        if (trashCount > 0) "Recycle ($trashCount)" else "Recycle Bin",
                        Icons.Rounded.DeleteOutline
                    ) { onOpenOverlay(OverlayScreen.Trash) },
                    QuickGridItem("New Files", Icons.Rounded.Schedule) { onOpenCategory(FileCategory.RECENT) },
                    QuickGridItem("Downloads", Icons.Rounded.Download) { onOpenCategory(FileCategory.DOWNLOADS) },
                    QuickGridItem("View on PC", Icons.Rounded.Computer) {
                        onOpenOverlay(OverlayScreen.ServerPlaceholder("FTP Server (View on PC)"))
                    },
                    QuickGridItem("HTTP Share", Icons.Rounded.Http) {
                        onOpenOverlay(OverlayScreen.ServerPlaceholder("HTTP File Server"))
                    },
                    QuickGridItem("Mount USB", Icons.Rounded.SdStorage) { onMountSaf() },
                    QuickGridItem("History", Icons.Rounded.Schedule) { onOpenOverlay(OverlayScreen.History) }
                )
            )
        }

        // Card 5: Collapsible Bookmarks Section (matches Screenshot 1)
        item {
            val isCollapsed = "bookmarks" in collapsedSections
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleSection("bookmarks") },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Bookmarks",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            if (isCollapsed) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Toggle bookmarks",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AnimatedVisibility(
                        visible = !isCollapsed,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        if (bookmarks.isEmpty()) {
                            Text(
                                "No bookmarks yet — select any folder and tap More → Add to favorite.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        } else {
                            Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                bookmarks.forEach { bm ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onOpenFolder(bm.path) }
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.Bookmark,
                                            contentDescription = null,
                                            tint = bm.colorHex?.let { Color(it) } ?: MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(bm.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(bm.path, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
private fun StorageCompactCard(
    volume: StorageVolumeInfo,
    onClick: () -> Unit,
    onPieClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (volume.isRemovable) Icons.Rounded.SdStorage else Icons.Rounded.Smartphone,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                modifier = Modifier.size(30.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = volume.label,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)) {
                                append(FormatUtils.formatSize(volume.usedBytes))
                            }
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                                append(" / ${FormatUtils.formatSize(volume.totalBytes)}")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { volume.usedFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = Color(0xFF43A047),
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable { onPieClick() },
                contentAlignment = Alignment.Center
            ) {
                StoragePieIcon(usedFraction = volume.usedFraction, size = 22.dp)
            }
        }
    }
}

@Composable
private fun CollapsibleSectionCard(
    title: String,
    collapsed: Boolean,
    onToggle: () -> Unit,
    items: List<QuickGridItem>
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    if (collapsed) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Toggle $title",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AnimatedVisibility(
                visible = !collapsed,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items.chunked(4).forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            row.forEach { item ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { item.onClick() }
                                        .padding(vertical = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(7.dp))
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}
