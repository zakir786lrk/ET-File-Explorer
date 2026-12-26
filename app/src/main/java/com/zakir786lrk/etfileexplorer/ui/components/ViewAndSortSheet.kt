package com.zakir786lrk.etfileexplorer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PhotoSizeSelectLarge
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.core.model.IconScale
import com.zakir786lrk.etfileexplorer.core.model.SortField
import com.zakir786lrk.etfileexplorer.core.model.SortOrder
import com.zakir786lrk.etfileexplorer.core.model.ViewMode

@Composable
fun NewItemChoiceDialog(
    onDismiss: () -> Unit,
    onSelectFolder: () -> Unit,
    onSelectTextFile: () -> Unit,
    onSelectFile: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                NewChoiceRow("Folder") { onSelectFolder() }
                NewChoiceRow("Text file") { onSelectTextFile() }
                NewChoiceRow("File") { onSelectFile() }
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun NewChoiceRow(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(vertical = 14.dp, horizontal = 4.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewAndSortSheet(
    currentViewMode: ViewMode,
    currentIconScale: IconScale,
    currentSortField: SortField,
    currentSortOrder: SortOrder,
    showHiddenFiles: Boolean,
    onDismiss: () -> Unit,
    onChange: (
        viewMode: ViewMode,
        iconScale: IconScale,
        sortField: SortField,
        sortOrder: SortOrder,
        applyToAll: Boolean
    ) -> Unit,
    onToggleHidden: (Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var viewMode by remember { mutableStateOf(currentViewMode) }
    var iconScale by remember { mutableStateOf(currentIconScale) }
    var sortField by remember { mutableStateOf(currentSortField) }
    var sortOrder by remember { mutableStateOf(currentSortOrder) }
    var applyToAll by remember { mutableStateOf(false) }

    fun pushUpdate(
        vm: ViewMode = viewMode,
        scale: IconScale = iconScale,
        sf: SortField = sortField,
        so: SortOrder = sortOrder,
        all: Boolean = applyToAll
    ) {
        viewMode = vm
        iconScale = scale
        sortField = sf
        sortOrder = so
        applyToAll = all
        onChange(vm, scale, sf, so, all)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text("View", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(14.dp))

            // Row 1: Grid | Compact | List (matches Screenshot 6)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ViewOptionTile("Grid", Icons.Rounded.GridView, viewMode == ViewMode.GRID) {
                    pushUpdate(vm = ViewMode.GRID)
                }
                ViewOptionTile("Compact", Icons.Rounded.FormatListBulleted, viewMode == ViewMode.COMPACT) {
                    pushUpdate(vm = ViewMode.COMPACT)
                }
                ViewOptionTile("List", Icons.Rounded.ListAlt, viewMode == ViewMode.LIST) {
                    pushUpdate(vm = ViewMode.LIST)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Row 2: Bigger | Medium | Smaller
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ViewOptionTile("Bigger", Icons.Rounded.PhotoSizeSelectLarge, iconScale == IconScale.BIGGER) {
                    pushUpdate(scale = IconScale.BIGGER)
                }
                ViewOptionTile("Medium", Icons.Rounded.PhotoLibrary, iconScale == IconScale.MEDIUM) {
                    pushUpdate(scale = IconScale.MEDIUM)
                }
                ViewOptionTile("Smaller", Icons.Rounded.Apps, iconScale == IconScale.SMALLER) {
                    pushUpdate(scale = IconScale.SMALLER)
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("Sort", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(14.dp))

            // Sort circles: Name | Type | Size | Date (matches Screenshot 6)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                SortCircleOption(SortField.NAME, Icons.Rounded.SortByAlpha, sortField, sortOrder) {
                    val nextOrder = if (sortField == SortField.NAME) toggleOrder(sortOrder) else SortOrder.ASC
                    pushUpdate(sf = SortField.NAME, so = nextOrder)
                }
                SortCircleOption(SortField.TYPE, Icons.Rounded.SwapVert, sortField, sortOrder) {
                    val nextOrder = if (sortField == SortField.TYPE) toggleOrder(sortOrder) else SortOrder.ASC
                    pushUpdate(sf = SortField.TYPE, so = nextOrder)
                }
                SortCircleOption(SortField.SIZE, Icons.Rounded.PieChart, sortField, sortOrder) {
                    val nextOrder = if (sortField == SortField.SIZE) toggleOrder(sortOrder) else SortOrder.DESC
                    pushUpdate(sf = SortField.SIZE, so = nextOrder)
                }
                SortCircleOption(SortField.DATE, Icons.Rounded.CalendarMonth, sortField, sortOrder) {
                    val nextOrder = if (sortField == SortField.DATE) toggleOrder(sortOrder) else SortOrder.DESC
                    pushUpdate(sf = SortField.DATE, so = nextOrder)
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { pushUpdate(all = !applyToAll) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = applyToAll, onCheckedChange = { pushUpdate(all = it) })
                Spacer(Modifier.width(4.dp))
                Text("Apply to all folders", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleHidden(!showHiddenFiles) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = showHiddenFiles, onCheckedChange = onToggleHidden)
                Spacer(Modifier.width(4.dp))
                Text("Show hidden files", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun toggleOrder(order: SortOrder): SortOrder =
    if (order == SortOrder.ASC) SortOrder.DESC else SortOrder.ASC

@Composable
private fun ViewOptionTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .width(86.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal),
            color = tint
        )
    }
}

@Composable
private fun SortCircleOption(
    field: SortField,
    icon: ImageVector,
    activeField: SortField,
    order: SortOrder,
    onClick: () -> Unit
) {
    val selected = field == activeField
    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .width(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = field.label,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (selected) "${field.label}${if (order == SortOrder.ASC) "▲" else "▼"}" else field.label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
            color = tint
        )
    }
}
