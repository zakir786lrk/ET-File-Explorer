package com.zakir786lrk.etfileexplorer.core.archive

import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object ZipEngine {

    /**
     * Lists direct children inside a ZIP archive at [innerPath] ("" for root, "dir/" for subdir).
     */
    suspend fun listZipEntries(archivePath: String, innerPath: String): Result<List<FileEntry>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val prefix = innerPath.trim('/').let { if (it.isEmpty()) "" else "$it/" }
                val seenDirs = linkedSetOf<String>()
                val results = mutableListOf<FileEntry>()

                ZipFile(archivePath).use { zip ->
                    val entries = zip.entries()
                    while (entries.hasMoreElements()) {
                        val entry = entries.nextElement()
                        val normalized = entry.name.replace('\\', '/').trimStart('/')
                        if (!normalized.startsWith(prefix) || normalized == prefix) continue

                        val remainder = normalized.removePrefix(prefix)
                        val slashIdx = remainder.indexOf('/')
                        if (slashIdx >= 0) {
                            val dirName = remainder.substring(0, slashIdx)
                            if (dirName.isNotEmpty() && seenDirs.add(dirName)) {
                                val fullInner = "$prefix$dirName/"
                                results.add(
                                    FileEntry(
                                        path = "$archivePath::$fullInner",
                                        name = dirName,
                                        isDirectory = true,
                                        size = 0L,
                                        lastModified = entry.time.coerceAtLeast(0L),
                                        extension = "",
                                        mimeType = "resource/folder",
                                        isHidden = dirName.startsWith("."),
                                        isZipEntry = true,
                                        zipContainerPath = archivePath,
                                        zipEntryPath = fullInner
                                    )
                                )
                            }
                        } else if (!entry.isDirectory) {
                            val ext = remainder.substringAfterLast('.', "").lowercase(Locale.ROOT)
                            results.add(
                                FileEntry(
                                    path = "$archivePath::$normalized",
                                    name = remainder,
                                    isDirectory = false,
                                    size = entry.size.coerceAtLeast(0L),
                                    lastModified = entry.time.coerceAtLeast(0L),
                                    extension = ext,
                                    mimeType = FormatUtils.guessMimeType(remainder, false),
                                    isHidden = remainder.startsWith("."),
                                    isZipEntry = true,
                                    zipContainerPath = archivePath,
                                    zipEntryPath = normalized
                                )
                            )
                        }
                    }
                }
                results.sortedWith(compareByDescending<FileEntry> { it.isDirectory }.thenBy { it.name.lowercase(Locale.ROOT) })
            }
        }

    /**
     * Safely extracts a ZIP archive to [destDir] with Zip Slip path traversal protection.
     */
    suspend fun extractZip(
        archivePath: String,
        destDir: File,
        onProgress: (entryName: String, count: Int) -> Unit = { _, _ -> }
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            destDir.mkdirs()
            val canonicalDest = destDir.canonicalPath + File.separator
            var extracted = 0
            val buffer = ByteArray(16 * 1024)

            ZipInputStream(BufferedInputStream(FileInputStream(archivePath))).use { zis ->
                var entry: ZipEntry? = zis.nextEntry
                while (entry != null) {
                    val outFile = File(destDir, entry.name)
                    val canonicalOut = outFile.canonicalPath
                    if (!canonicalOut.startsWith(canonicalDest) && canonicalOut != destDir.canonicalPath) {
                        throw SecurityException("Blocked unsafe ZIP path: ${entry.name}")
                    }
                    if (entry.isDirectory) {
                        outFile.mkdirs()
                    } else {
                        outFile.parentFile?.mkdirs()
                        BufferedOutputStream(FileOutputStream(outFile)).use { bos ->
                            var len: Int
                            while (zis.read(buffer).also { len = it } != -1) {
                                bos.write(buffer, 0, len)
                            }
                        }
                        extracted++
                        onProgress(entry.name, extracted)
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
            extracted
        }
    }

    /**
     * Compresses [sources] (files and/or directories) into [outputZip].
     */
    suspend fun createZip(
        sources: List<File>,
        outputZip: File,
        onProgress: (entryName: String, count: Int) -> Unit = { _, _ -> }
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            outputZip.parentFile?.mkdirs()
            val tempFile = File(outputZip.parentFile, "${outputZip.name}.etpart")
            var count = 0
            val buffer = ByteArray(16 * 1024)

            ZipOutputStream(BufferedOutputStream(FileOutputStream(tempFile))).use { zos ->
                fun addFile(file: File, entryPath: String) {
                    if (file.isDirectory) {
                        val dirPath = if (entryPath.endsWith("/")) entryPath else "$entryPath/"
                        val children = file.listFiles().orEmpty()
                        if (children.isEmpty()) {
                            zos.putNextEntry(ZipEntry(dirPath))
                            zos.closeEntry()
                        } else {
                            children.forEach { child -> addFile(child, "$dirPath${child.name}") }
                        }
                    } else if (file.exists()) {
                        val entry = ZipEntry(entryPath).apply { time = file.lastModified() }
                        zos.putNextEntry(entry)
                        BufferedInputStream(FileInputStream(file)).use { bis ->
                            var len: Int
                            while (bis.read(buffer).also { len = it } != -1) {
                                zos.write(buffer, 0, len)
                            }
                        }
                        zos.closeEntry()
                        count++
                        onProgress(entryPath, count)
                    }
                }
                sources.forEach { src ->
                    if (src.absolutePath != outputZip.absolutePath && src.absolutePath != tempFile.absolutePath) {
                        addFile(src, src.name)
                    }
                }
            }
            if (outputZip.exists()) outputZip.delete()
            if (!tempFile.renameTo(outputZip)) {
                tempFile.copyTo(outputZip, overwrite = true)
                tempFile.delete()
            }
            count
        }
    }
}
