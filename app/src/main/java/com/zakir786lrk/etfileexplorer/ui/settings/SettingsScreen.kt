package com.zakir786lrk.etfileexplorer.ui.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.BuildConfig
import com.zakir786lrk.etfileexplorer.core.model.IconScale
import com.zakir786lrk.etfileexplorer.core.model.ViewMode
import com.zakir786lrk.etfileexplorer.core.prefs.AccentPreset
import com.zakir786lrk.etfileexplorer.core.prefs.AppPreferences
import com.zakir786lrk.etfileexplorer.core.prefs.SettingsSnapshot
import com.zakir786lrk.etfileexplorer.core.prefs.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: SettingsSnapshot,
    prefs: AppPreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var showImportDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { SectionTitle("Appearance") }
            item {
                Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Theme", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { prefs.setThemeMode(mode) },
                                    label = { Text(mode.label.substringBefore(" "), maxLines = 1) }
                                )
                            }
                        }
                        ToggleRow(
                            title = "Dynamic color (Material You)",
                            subtitle = "Match wallpaper colors on Android 12+",
                            checked = settings.useDynamicColor,
                            onCheckedChange = { prefs.setUseDynamicColor(it) }
                        )
                        Text("Accent preset", style = MaterialTheme.typography.titleSmall)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            AccentPreset.entries.forEach { preset ->
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.colorHex))
                                        .border(
                                            width = if (settings.accentPreset == preset) 3.dp else 0.dp,
                                            color = if (settings.accentPreset == preset) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            prefs.setAccentPreset(preset)
                                            prefs.setUseDynamicColor(false)
                                        }
                                )
                            }
                        }
                    }
                }
            }

            item { SectionTitle("Browsing") }
            item {
                Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ToggleRow(
                            title = "Show hidden files",
                            subtitle = "Display dotfiles and hidden folders",
                            checked = settings.showHiddenFiles,
                            onCheckedChange = { prefs.setShowHiddenFiles(it) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ToggleRow(
                            title = "Use Recycle Bin / Trash",
                            subtitle = "Soft-delete files so you can restore them",
                            checked = settings.useTrash,
                            onCheckedChange = { prefs.setUseTrash(it) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ToggleRow(
                            title = "Folders first",
                            subtitle = "Keep directories above files when sorting",
                            checked = settings.foldersFirst,
                            onCheckedChange = { prefs.setFoldersFirst(it) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text("Default view", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ViewMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.defaultViewMode == mode,
                                    onClick = { prefs.setDefaultViewMode(mode) },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                        Text("Icon scale", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconScale.entries.forEach { scale ->
                                FilterChip(
                                    selected = settings.defaultIconScale == scale,
                                    onClick = { prefs.setDefaultIconScale(scale) },
                                    label = { Text(scale.label) }
                                )
                            }
                        }
                    }
                }
            }

            item { SectionTitle("Backup & About") }
            item {
                Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    clipboard.setText(AnnotatedString(prefs.exportToJson()))
                                    Toast.makeText(context, "Settings JSON copied to clipboard", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Export settings & bookmarks", style = MaterialTheme.typography.bodyLarge)
                                Text("Copy configuration as JSON", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showImportDialog = true }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Import settings & bookmarks", style = MaterialTheme.typography.bodyLarge)
                                Text("Paste exported JSON to restore", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Column {
                            Text("ET File Explorer v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Open source · Zero ads · Zero telemetry · Everything fast & light.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showImportDialog) {
        com.zakir786lrk.etfileexplorer.ui.components.TextInputDialog(
            title = "Import Settings JSON",
            initialValue = "",
            label = "Paste JSON",
            confirmLabel = "Import",
            onDismiss = { showImportDialog = false },
            onConfirm = { json ->
                showImportDialog = false
                prefs.importFromJson(json)
                    .onSuccess { Toast.makeText(context, "Settings imported", Toast.LENGTH_SHORT).show() }
                    .onFailure { Toast.makeText(context, it.message ?: "Invalid JSON", Toast.LENGTH_SHORT).show() }
            }
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 6.dp)
    )
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
