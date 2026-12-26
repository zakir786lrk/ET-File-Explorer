package com.zakir786lrk.etfileexplorer.ui.tools

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import com.zakir786lrk.etfileexplorer.core.storage.StorageEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

data class DuplicateGroup(
    val hash: String,
    val sizeBytes: Long,
    val files: List<File>
)

/**
 * Fast 2-stage Duplicate File Finder (F4):
 * 1) Group non-empty files by exact byte size
 * 2) Compute SHA-256 only for same-size candidates
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuplicateFinderScreen(
    storageEngine: StorageEngine,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var scanning by remember { mutableStateOf(true) }
    var groups by remember { mutableStateOf<List<DuplicateGroup>>(emptyList()) }
    var selectedPaths by remember { mutableStateOf<Set<String>>(emptySet()) }

    fun runScan() {
        scope.launch {
            scanning = true
            selectedPaths = emptySet()
            groups = withContext(Dispatchers.IO) {
                val root = File(storageEngine.primaryStoragePath())
                val bySize = mutableMapOf<Long, MutableList<File>>()
                fun walk(dir: File, depth: Int) {
                    if (depth > 6) return
                    val children = dir.listFiles() ?: return
                    for (f in children) {
                        if (f.name == "Android" && depth == 0) continue
                        if (f.isDirectory) walk(f, depth + 1)
                        else if (f.length() >= 1024L) {
                            bySize.getOrPut(f.length()) { mutableListOf() }.add(f)
                        }
                    }
                }
                walk(root, 0)

                val result = mutableListOf<DuplicateGroup>()
                for ((size, candidates) in bySize) {
                    if (candidates.size < 2) continue
                    val byHash = mutableMapOf<String, MutableList<File>>()
                    for (file in candidates) {
                        val hash = sha256Quick(file) ?: continue
                        byHash.getOrPut(hash) { mutableListOf() }.add(file)
                    }
                    for ((hash, dupes) in byHash) {
                        if (dupes.size >= 2) {
                            result.add(DuplicateGroup(hash, size, dupes.sortedByDescending { it.lastModified() }))
                        }
                    }
                }
                result.sortedByDescending { it.sizeBytes * (it.files.size - 1) }
            }
            scanning = false
        }
    }

    LaunchedEffect(Unit) { runScan() }

    val wastedBytes = groups.sumOf { it.sizeBytes * (it.files.size - 1) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Duplicate Finder")
                        if (!scanning) {
                            Text(
                                "${groups.size} group(s) · ${FormatUtils.formatSize(wastedBytes)} recoverable",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { runScan() }) { Icon(Icons.Rounded.Refresh, "Rescan") }
                }
            )
        },
        bottomBar = {
            if (selectedPaths.isNotEmpty()) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${selectedPaths.size} selected", style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = {
                            scope.launch {
                                val deleted = storageEngine.deletePermanently(selectedPaths.toList()).getOrDefault(0)
                                Toast.makeText(context, "Deleted $deleted duplicate(s)", Toast.LENGTH_SHORT).show()
                                runScan()
                            }
                        }) {
                            Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(6.dp))
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    ) { pad ->
        when {
            scanning -> Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(10.dp))
                    Text("Scanning storage for duplicates…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            groups.isEmpty() -> Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text("No duplicate files found", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> LazyColumn(modifier = Modifier.fillMaxSize().padding(pad)) {
                item {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = false,
                            onClick = {
                                // Keep newest in each group, select older copies
                                selectedPaths = groups.flatMap { it.files.drop(1) }.map { it.absolutePath }.toSet()
                            },
                            label = { Text("Keep newest") }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                // Keep oldest in each group, select newer copies
                                selectedPaths = groups.flatMap { it.files.dropLast(1) }.map { it.absolutePath }.toSet()
                            },
                            label = { Text("Keep oldest") }
                        )
                    }
                }
                items(groups, key = { it.hash + it.sizeBytes }) { group ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "${group.files.size} copies · ${FormatUtils.formatSize(group.sizeBytes)} each",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))
                            group.files.forEachIndexed { idx, file ->
                                val sel = file.absolutePath in selectedPaths
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            selectedPaths = if (sel) selectedPaths - file.absolutePath else selectedPaths + file.absolutePath
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = sel,
                                        onCheckedChange = {
                                            selectedPaths = if (sel) selectedPaths - file.absolutePath else selectedPaths + file.absolutePath
                                        }
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(file.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "${FormatUtils.formatShortDate(file.lastModified())} · ${file.parent ?: ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (idx < group.files.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

private fun sha256Quick(file: File): String? = runCatching {
    val md = MessageDigest.getInstance("SHA-256")
    val buf = ByteArray(16 * 1024)
    file.inputStream().buffered().use { ins ->
        // Full hash up to 8 MB, otherwise first 2 MB + last 2 MB fingerprint
        if (file.length() <= 8L * 1024 * 1024) {
            var n: Int
            while (ins.read(buf).also { n = it } != -1) md.update(buf, 0, n)
        } else {
            var remaining = 2 * 1024 * 1024
            while (remaining > 0) {
                val n = ins.read(buf, 0, minOf(buf.size, remaining))
                if (n <= 0) break
                md.update(buf, 0, n)
                remaining -= n
            }
            ins.skip((file.length() - 4L * 1024 * 1024).coerceAtLeast(0L))
            var n: Int
            while (ins.read(buf).also { n = it } != -1) md.update(buf, 0, n)
        }
    }
    md.digest().joinToString("") { "%02x".format(it) }
}.getOrNull()
