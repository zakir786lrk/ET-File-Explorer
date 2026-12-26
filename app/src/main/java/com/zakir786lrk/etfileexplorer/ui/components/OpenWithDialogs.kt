package com.zakir786lrk.etfileexplorer.ui.components

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.core.storage.IntentHelper
import java.io.File

private data class OpenAppOption(
    val label: String,
    val packageName: String,
    val className: String,
    val icon: Bitmap?
)

/**
 * Matches Screenshot 6: "Open As" lets user pick Text / Audio / Video / Image / Other,
 * then immediately chains into the custom "Open With" picker for that MIME type!
 */
@Composable
fun OpenAsDialog(
    onDismiss: () -> Unit,
    onSelectMime: (String) -> Unit
) {
    val types = listOf(
        "Text" to "text/*",
        "Audio" to "audio/*",
        "Video" to "video/*",
        "Image" to "image/*",
        "Other" to "*/*"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Open As", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                types.forEach { (label, mime) ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectMime(mime) }
                            .padding(vertical = 13.dp, horizontal = 4.dp)
                    )
                }
            }
        },
        confirmButton = {}
    )
}

/**
 * Matches Screenshot 5: "Select" (Open With) lists every app that can open the file's MIME type
 * with icon, checkbox, Always, and Just Once buttons.
 */
@Composable
fun OpenWithDialog(
    filePath: String,
    mimeType: String,
    onDismiss: () -> Unit,
    onSaveDefault: (mimeKey: String, component: String) -> Unit
) {
    val context = LocalContext.current
    val options = remember(filePath, mimeType) {
        val pm = context.packageManager
        val uri = IntentHelper.uriForFile(context, File(filePath))
        val probe = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType.ifBlank { "*/*" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(probe, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(probe, PackageManager.MATCH_DEFAULT_ONLY)
        }
        val allResolved = if (resolved.isNotEmpty()) resolved else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(probe, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(probe, 0)
            }
        }
        allResolved.map { info ->
            val drawable = runCatching { info.loadIcon(pm) }.getOrNull()
            val bmp = drawable?.let {
                if (it is BitmapDrawable && it.bitmap != null) it.bitmap
                else {
                    val b = Bitmap.createBitmap(72, 72, Bitmap.Config.ARGB_8888)
                    val c = Canvas(b)
                    it.setBounds(0, 0, c.width, c.height)
                    it.draw(c)
                    b
                }
            }
            OpenAppOption(
                label = info.loadLabel(pm).toString(),
                packageName = info.activityInfo.packageName,
                className = info.activityInfo.name,
                icon = bmp
            )
        }.distinctBy { "${it.packageName}/${it.className}" }
            .sortedBy { it.label.lowercase() }
    }

    var selected by remember(options) { mutableStateOf(options.firstOrNull()) }

    fun launchWith(option: OpenAppOption, saveAlways: Boolean) {
        runCatching {
            val uri = IntentHelper.uriForFile(context, File(filePath))
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType.ifBlank { "*/*" })
                component = ComponentName(option.packageName, option.className)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (saveAlways) {
                onSaveDefault(mimeType.ifBlank { "*/*" }, "${option.packageName}/${option.className}")
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "Could not open with ${option.label}", Toast.LENGTH_SHORT).show()
        }
        onDismiss()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select", style = MaterialTheme.typography.titleLarge) },
        text = {
            if (options.isEmpty()) {
                Text(
                    "No installed apps support opening this file type ($mimeType). Try \"Open As\" with another type.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp)) {
                    items(options, key = { "${it.packageName}/${it.className}" }) { opt ->
                        val checked = selected == opt
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selected = opt }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            opt.icon?.let {
                                Image(
                                    bitmap = it.asImageBitmap(),
                                    contentDescription = opt.label,
                                    modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                            }
                            Text(
                                opt.label,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Checkbox(checked = checked, onCheckedChange = { if (it) selected = opt })
                        }
                    }
                }
            }
        },
        dismissButton = {
            if (options.isNotEmpty()) {
                TextButton(enabled = selected != null, onClick = { selected?.let { launchWith(it, saveAlways = true) } }) {
                    Text("Always")
                }
            }
        },
        confirmButton = {
            if (options.isNotEmpty()) {
                TextButton(enabled = selected != null, onClick = { selected?.let { launchWith(it, saveAlways = false) } }) {
                    Text("Just Once")
                }
            } else {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}
