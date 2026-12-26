package com.zakir786lrk.etfileexplorer.ui.search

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.core.model.FileCategory
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import com.zakir786lrk.etfileexplorer.core.model.SearchFilters
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import com.zakir786lrk.etfileexplorer.core.storage.StorageEngine
import com.zakir786lrk.etfileexplorer.core.storage.ThumbnailCache
import com.zakir786lrk.etfileexplorer.ui.components.FileThumbnail
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    initialPath: String,
    storageEngine: StorageEngine,
    thumbnailCache: ThumbnailCache,
    onBack: () -> Unit,
    onOpenEntry: (FileEntry) -> Unit
) {
    var filters by remember { mutableStateOf(SearchFilters()) }
    var results by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var hasSearched by remember { mutableStateOf(false) }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()

    fun runSearch(nextFilters: SearchFilters = filters) {
        filters = nextFilters
        searchJob?.cancel()
        searchJob = scope.launch {
            searching = true
            hasSearched = true
            results = storageEngine.search(initialPath, nextFilters)
            searching = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search", maxLines = 1) },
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
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = filters.query,
                    onValueChange = { filters = filters.copy(query = it) },
                    placeholder = { Text("Search in ${initialPath.substringAfterLast('/').ifEmpty { "/" }}") },
                    singleLine = true,
                    trailingIcon = {
                        if (filters.query.isNotEmpty()) {
                            IconButton(onClick = { filters = filters.copy(query = "") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = { runSearch() }) {
                    Icon(Icons.Rounded.Search, contentDescription = "Run search", tint = MaterialTheme.colorScheme.primary)
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filters.searchContent,
                        onClick = { runSearch(filters.copy(searchContent = !filters.searchContent)) },
                        label = { Text("Inside text") }
                    )
                }
                item {
                    FilterChip(
                        selected = filters.includeHidden,
                        onClick = { runSearch(filters.copy(includeHidden = !filters.includeHidden)) },
                        label = { Text("Hidden") }
                    )
                }
                item {
                    FilterChip(
                        selected = filters.useRegex,
                        onClick = { runSearch(filters.copy(useRegex = !filters.useRegex)) },
                        label = { Text("Regex") }
                    )
                }
                item {
                    val active = filters.minSizeBytes > 0L
                    FilterChip(
                        selected = active,
                        onClick = {
                            runSearch(filters.copy(minSizeBytes = if (active) 0L else 10L * 1024 * 1024))
                        },
                        label = { Text(">10 MB") }
                    )
                }
                item {
                    val active = filters.maxAgeDays != null
                    FilterChip(
                        selected = active,
                        onClick = {
                            runSearch(filters.copy(maxAgeDays = if (active) null else 7))
                        },
                        label = { Text("Last 7 days") }
                    )
                }
                items(
                    listOf(
                        FileCategory.IMAGES,
                        FileCategory.VIDEOS,
                        FileCategory.DOCUMENTS,
                        FileCategory.ARCHIVES,
                        FileCategory.APKS
                    )
                ) { cat ->
                    FilterChip(
                        selected = filters.category == cat,
                        onClick = {
                            runSearch(filters.copy(category = if (filters.category == cat) null else cat))
                        },
                        label = { Text(cat.label) }
                    )
                }
            }

            when {
                searching -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                !hasSearched -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Type a query or tap a filter chip", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                results.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No matching files", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Text(
                            "${results.size} result(s)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    items(results, key = { it.path }) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenEntry(entry) }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FileThumbnail(entry = entry, thumbnailCache = thumbnailCache, size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(entry.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${if (entry.isDirectory) "Folder" else FormatUtils.formatSize(entry.size)} · ${entry.path}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}
