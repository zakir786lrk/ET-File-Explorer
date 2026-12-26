package com.zakir786lrk.etfileexplorer.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import com.zakir786lrk.etfileexplorer.core.storage.ThumbnailCache

data class FileVisual(val icon: ImageVector, val tint: Color)

fun visualForFile(entry: FileEntry, customFolderColor: Long? = null, defaultFolderColor: Color): FileVisual {
    if (entry.isDirectory) {
        return FileVisual(
            icon = Icons.Rounded.Folder,
            tint = customFolderColor?.let { Color(it) } ?: defaultFolderColor
        )
    }
    val ext = entry.extension.lowercase()
    return when {
        FormatUtils.isImage(ext) -> FileVisual(Icons.Rounded.Image, Color(0xFF26A69A))
        FormatUtils.isVideo(ext) -> FileVisual(Icons.Rounded.VideoFile, Color(0xFFEF5350))
        FormatUtils.isAudio(ext) -> FileVisual(Icons.Rounded.AudioFile, Color(0xFFAB47BC))
        ext == "pdf" -> FileVisual(Icons.Rounded.PictureAsPdf, Color(0xFFE53935))
        FormatUtils.isApk(ext) -> FileVisual(Icons.Rounded.Android, Color(0xFF66BB6A))
        ext in FormatUtils.archiveExtensions -> FileVisual(Icons.Rounded.FolderZip, Color(0xFFFFA726))
        ext in setOf("kt", "java", "py", "js", "ts", "json", "xml", "html", "css", "sh", "c", "cpp", "yaml", "yml", "toml") ->
            FileVisual(Icons.Rounded.Code, Color(0xFF42A5F5))
        ext in setOf("txt", "md", "doc", "docx", "rtf", "csv", "log") ->
            FileVisual(Icons.Rounded.Description, Color(0xFF5C6BC0))
        else -> FileVisual(Icons.Rounded.InsertDriveFile, Color(0xFF78909C))
    }
}

@Composable
fun FileThumbnail(
    entry: FileEntry,
    thumbnailCache: ThumbnailCache,
    customFolderColor: Long? = null,
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    val supportsThumb = !entry.isDirectory && !entry.isZipEntry &&
        (FormatUtils.isImage(entry.extension) || FormatUtils.isVideo(entry.extension) || entry.extension.equals("apk", true))
    var bitmap by remember(entry.path) { mutableStateOf<Bitmap?>(null) }

    if (supportsThumb) {
        LaunchedEffect(entry.path) {
            bitmap = thumbnailCache.loadThumbnail(entry.path, entry.extension, targetPx = 144)
        }
    }

    val visual = visualForFile(
        entry = entry,
        customFolderColor = customFolderColor,
        defaultFolderColor = MaterialTheme.colorScheme.primary
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (bitmap != null) Color.Transparent
                else visual.tint.copy(alpha = if (entry.isDirectory) 0.16f else 0.14f)
            ),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = entry.name,
                contentScale = if (entry.extension.equals("apk", true)) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = visual.icon,
                contentDescription = entry.name,
                tint = visual.tint,
                modifier = Modifier.size(size * 0.58f)
            )
        }
    }
}
