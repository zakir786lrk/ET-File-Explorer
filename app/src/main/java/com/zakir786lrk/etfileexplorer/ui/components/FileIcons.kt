package com.zakir786lrk.etfileexplorer.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.VerticalAlignTop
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
        FormatUtils.isImage(ext) -> FileVisual(Icons.Rounded.Image, Color(0xFFE0B422))
        FormatUtils.isVideo(ext) -> FileVisual(Icons.Rounded.VideoFile, Color(0xFF26B2C7))
        FormatUtils.isAudio(ext) -> FileVisual(Icons.Rounded.AudioFile, Color(0xFFAB47BC))
        ext == "pdf" -> FileVisual(Icons.Rounded.PictureAsPdf, Color(0xFFE53935))
        FormatUtils.isApk(ext) -> FileVisual(Icons.Rounded.Android, Color(0xFF53C258))
        ext in FormatUtils.archiveExtensions -> FileVisual(Icons.Rounded.FolderZip, Color(0xFF42A5F5))
        ext in setOf("kt", "java", "py", "js", "ts", "json", "xml", "html", "css", "sh", "c", "cpp", "yaml", "yml", "toml") ->
            FileVisual(Icons.Rounded.Code, Color(0xFF42A5F5))
        ext in setOf("txt", "md", "doc", "docx", "rtf", "csv", "log") ->
            FileVisual(Icons.Rounded.Description, Color(0xFFEF7A4B))
        else -> FileVisual(Icons.Rounded.InsertDriveFile, Color(0xFF78909C))
    }
}

private fun smartFolderBadge(name: String): ImageVector? = when (name.lowercase()) {
    "dcim", "camera" -> Icons.Rounded.CameraAlt
    "download", "downloads" -> Icons.Rounded.CloudDownload
    "android" -> Icons.Rounded.Android
    "documents", "my documents" -> Icons.Rounded.Description
    "movies", "video", "videos" -> Icons.Rounded.Movie
    "music", "audio", "recordings", "podcasts" -> Icons.Rounded.MusicNote
    "pictures", "images", "screenshots" -> Icons.Rounded.Image
    else -> null
}

@Composable
fun FileThumbnail(
    entry: FileEntry,
    thumbnailCache: ThumbnailCache,
    customFolderColor: Long? = null,
    isPinnedToTop: Boolean = false,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val supportsThumb = !entry.isDirectory && !entry.isZipEntry &&
        (FormatUtils.isImage(entry.extension) || FormatUtils.isVideo(entry.extension) || entry.extension.equals("apk", true))
    var bitmap by remember(entry.path) { mutableStateOf<Bitmap?>(null) }

    if (supportsThumb) {
        LaunchedEffect(entry.path) {
            bitmap = thumbnailCache.loadThumbnail(entry.path, entry.extension, targetPx = 160)
        }
    }

    val visual = visualForFile(
        entry = entry,
        customFolderColor = customFolderColor,
        defaultFolderColor = MaterialTheme.colorScheme.primary
    )
    val badgeIcon = if (entry.isDirectory) smartFolderBadge(entry.name) else null

    val context = LocalContext.current
    val isAndroidAppFolder = remember(entry.path) {
        entry.isDirectory && (
            entry.path.contains("/Android/data/") ||
                entry.path.contains("/Android/obb/")
            ) && entry.name.contains('.')
    }
    var folderAppIcon by remember(entry.path) { mutableStateOf<Bitmap?>(null) }

    if (isAndroidAppFolder) {
        LaunchedEffect(entry.path) {
            folderAppIcon = withContext(Dispatchers.IO) {
                runCatching {
                    val drawable = context.packageManager.getApplicationIcon(entry.name)
                    if (drawable is BitmapDrawable && drawable.bitmap != null) drawable.bitmap
                    else {
                        val bmp = Bitmap.createBitmap(72, 72, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(bmp)
                        drawable.setBounds(0, 0, canvas.width, canvas.height)
                        drawable.draw(canvas)
                        bmp
                    }
                }.getOrNull()
            }
        }
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = entry.name,
                contentScale = if (entry.extension.equals("apk", true)) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            )
        } else if (entry.isDirectory) {
            // Classic ES crisp solid folder icon (no heavy box background)
            Icon(
                imageVector = Icons.Rounded.Folder,
                contentDescription = entry.name,
                tint = visual.tint,
                modifier = Modifier.size(size * 0.96f)
            )
            val appBmp = folderAppIcon
            if (appBmp != null) {
                // App icon badge on /Android/data/<pkg> & /Android/obb/<pkg> folders (Screenshot 4!)
                Image(
                    bitmap = appBmp.asImageBitmap(),
                    contentDescription = entry.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(size * 0.44f)
                        .align(Alignment.BottomStart)
                        .offset(x = (-2).dp, y = (-1).dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color.White)
                )
            } else if (badgeIcon != null) {
                Box(
                    modifier = Modifier
                        .size(size * 0.36f)
                        .align(Alignment.BottomStart)
                        .offset(x = (-1).dp, y = (-2).dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White)
                        .border(0.5.dp, visual.tint.copy(alpha = 0.25f), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = badgeIcon,
                        contentDescription = null,
                        tint = visual.tint,
                        modifier = Modifier.size(size * 0.24f)
                    )
                }
            }
            if (isPinnedToTop) {
                Box(
                    modifier = Modifier
                        .size(size * 0.32f)
                        .align(Alignment.TopStart)
                        .offset(x = (-1).dp, y = 3.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerticalAlignTop,
                        contentDescription = "Pinned",
                        tint = Color.White,
                        modifier = Modifier.size(size * 0.22f)
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .size(size * 0.86f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(visual.tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = entry.name,
                    tint = visual.tint,
                    modifier = Modifier.size(size * 0.54f)
                )
            }
        }
    }
}

@Composable
fun StoragePieIcon(
    usedFraction: Float,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val accent = Color(0xFFFFD54F)
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val usedAngle = (usedFraction.coerceIn(0.05f, 0.95f) * 360f)
        val remainder = 360f - usedAngle
        drawArc(
            color = primary.copy(alpha = 0.65f),
            startAngle = -90f,
            sweepAngle = usedAngle,
            useCenter = true,
            topLeft = Offset.Zero,
            size = Size(w, h)
        )
        drawArc(
            color = secondary,
            startAngle = -90f + usedAngle,
            sweepAngle = remainder * 0.55f,
            useCenter = true,
            topLeft = Offset.Zero,
            size = Size(w, h)
        )
        drawArc(
            color = accent,
            startAngle = -90f + usedAngle + remainder * 0.55f,
            sweepAngle = remainder * 0.45f,
            useCenter = true,
            topLeft = Offset.Zero,
            size = Size(w, h)
        )
    }
}
