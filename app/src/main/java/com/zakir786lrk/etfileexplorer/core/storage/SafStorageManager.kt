package com.zakir786lrk.etfileexplorer.core.storage

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class SafMountInfo(
    val treeUriString: String,
    val label: String
)

/**
 * Full read/write browsing helper for SAF-mounted SD Cards & USB OTG drives (H2).
 */
object SafStorageManager {

    fun labelForTree(context: Context, treeUriString: String): SafMountInfo {
        val uri = Uri.parse(treeUriString)
        val doc = runCatching { DocumentFile.fromTreeUri(context, uri) }.getOrNull()
        val label = doc?.name?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast(':')?.ifBlank { "Removable Drive" }
            ?: "Removable Drive"
        return SafMountInfo(treeUriString, label)
    }

    suspend fun listChildren(context: Context, dirUriString: String, showHidden: Boolean): Result<List<FileEntry>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val uri = Uri.parse(dirUriString)
                val doc = DocumentFile.fromTreeUri(context, uri)
                    ?: DocumentFile.fromSingleUri(context, uri)
                    ?: error("Cannot open SAF location")
                if (!doc.canRead()) error("SAF permission revoked — remount drive")
                doc.listFiles().asSequence()
                    .filter { f ->
                        val name = f.name.orEmpty()
                        name.isNotEmpty() && (showHidden || !name.startsWith("."))
                    }
                    .map { f ->
                        val name = f.name.orEmpty()
                        val isDir = f.isDirectory
                        val ext = if (isDir) "" else name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                        FileEntry(
                            path = f.uri.toString(),
                            name = name,
                            isDirectory = isDir,
                            size = if (isDir) 0L else f.length(),
                            lastModified = f.lastModified(),
                            extension = ext,
                            mimeType = f.type ?: FormatUtils.guessMimeType(name, isDir),
                            isHidden = name.startsWith("."),
                            permissions = buildString {
                                append(if (isDir) 'd' else '-')
                                append(if (f.canRead()) 'r' else '-')
                                append(if (f.canWrite()) 'w' else '-')
                            }
                        )
                    }.toList()
            }
        }

    suspend fun createFolder(context: Context, parentUriString: String, name: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val parent = DocumentFile.fromTreeUri(context, Uri.parse(parentUriString))
                    ?: error("Cannot open parent folder")
                parent.createDirectory(name) ?: error("Failed to create folder")
            }.map { }
        }

    suspend fun delete(context: Context, uris: List<String>): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                var deleted = 0
                uris.forEach { u ->
                    val doc = DocumentFile.fromSingleUri(context, Uri.parse(u))
                    if (doc != null && doc.delete()) deleted++
                }
                deleted
            }
        }
}
