package com.zakir786lrk.etfileexplorer.core.storage

import android.webkit.MimeTypeMap
import com.zakir786lrk.etfileexplorer.core.model.FileCategory
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtils {
    private val sizeUnits = arrayOf("B", "KB", "MB", "GB", "TB")
    private val sizeFormat = DecimalFormat("#,##0.#")
    private val dateFormat = ThreadLocal.withInitial {
        SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault())
    }
    private val shortDateFormat = ThreadLocal.withInitial {
        SimpleDateFormat("MM/dd/yy hh:mm a", Locale.getDefault())
    }

    val imageExtensions = setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif", "avif", "svg")
    val videoExtensions = setOf("mp4", "mkv", "avi", "mov", "webm", "flv", "wmv", "3gp", "m4v", "ts")
    val audioExtensions = setOf("mp3", "wav", "flac", "aac", "ogg", "m4a", "opus", "wma", "amr")
    val docExtensions = setOf(
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "md", "csv",
        "json", "xml", "yaml", "yml", "html", "htm", "rtf", "epub", "log", "ini",
        "kt", "java", "py", "js", "ts", "c", "cpp", "h", "sh", "gradle", "properties", "toml", "css"
    )
    val textExtensions = setOf(
        "txt", "md", "markdown", "json", "xml", "yaml", "yml", "csv", "log", "ini", "cfg",
        "conf", "properties", "toml", "gradle", "kts", "kt", "java", "py", "js", "ts",
        "html", "htm", "css", "sh", "bash", "c", "cpp", "h", "hpp", "rs", "go", "sql", "env", "gitignore"
    )
    val archiveExtensions = setOf("zip", "rar", "7z", "tar", "gz", "bz2", "xz", "tgz", "tbz2", "zst")
    val apkExtensions = setOf("apk", "apks", "xapk", "apkm")

    fun formatSize(bytes: Long): String {
        if (bytes < 0L) return "—"
        if (bytes < 1024L) return "$bytes B"
        var value = bytes.toDouble()
        var unitIndex = 0
        while (value >= 1024.0 && unitIndex < sizeUnits.lastIndex) {
            value /= 1024.0
            unitIndex++
        }
        return "${sizeFormat.format(value)} ${sizeUnits[unitIndex]}"
    }

    fun formatDate(millis: Long): String {
        if (millis <= 0L) return "—"
        return dateFormat.get()?.format(Date(millis)).orEmpty()
    }

    fun formatShortDate(millis: Long): String {
        if (millis <= 0L) return "—"
        return shortDateFormat.get()?.format(Date(millis)).orEmpty()
    }

    fun guessMimeType(name: String, isDirectory: Boolean = false): String {
        if (isDirectory) return "resource/folder"
        val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        if (ext.isEmpty()) return "application/octet-stream"
        MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)?.let { return it }
        return when (ext) {
            "md", "markdown" -> "text/markdown"
            "kt", "kts", "py", "sh", "toml", "yaml", "yml", "ini", "log", "json" -> "text/plain"
            "apk" -> "application/vnd.android.package-archive"
            "7z" -> "application/x-7z-compressed"
            "rar" -> "application/vnd.rar"
            else -> "application/octet-stream"
        }
    }

    fun isImage(ext: String): Boolean = ext.lowercase(Locale.ROOT) in imageExtensions
    fun isVideo(ext: String): Boolean = ext.lowercase(Locale.ROOT) in videoExtensions
    fun isAudio(ext: String): Boolean = ext.lowercase(Locale.ROOT) in audioExtensions
    fun isText(ext: String): Boolean = ext.lowercase(Locale.ROOT) in textExtensions
    fun isMarkdown(ext: String): Boolean = ext.lowercase(Locale.ROOT) in setOf("md", "markdown")
    fun isZip(ext: String): Boolean = ext.lowercase(Locale.ROOT) == "zip"
    fun isApk(ext: String): Boolean = ext.lowercase(Locale.ROOT) in apkExtensions

    fun categoryForExtension(ext: String): FileCategory? {
        val e = ext.lowercase(Locale.ROOT)
        return when {
            e in imageExtensions -> FileCategory.IMAGES
            e in videoExtensions -> FileCategory.VIDEOS
            e in audioExtensions -> FileCategory.AUDIO
            e in apkExtensions -> FileCategory.APPS
            e in archiveExtensions -> FileCategory.ARCHIVES
            e in docExtensions -> FileCategory.DOCUMENTS
            else -> null
        }
    }

    fun isValidFileName(name: String): Boolean {
        if (name.isBlank() || name == "." || name == "..") return false
        return name.none { it == '/' || it == '\u0000' }
    }
}
