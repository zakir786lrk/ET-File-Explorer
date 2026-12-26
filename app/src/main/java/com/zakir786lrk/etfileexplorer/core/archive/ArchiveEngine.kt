package com.zakir786lrk.etfileexplorer.core.archive

import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.compress.archivers.sevenz.SevenZFile
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream
import org.apache.commons.compress.compressors.xz.XZCompressorInputStream
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.util.Locale

/**
 * Unified pure-Java extractor for TAR, TAR.GZ/TGZ, TAR.BZ2, TAR.XZ, 7z, GZ, BZ2, XZ
 * (ZIP remains handled by fast built-in ZipEngine). Includes Zip Slip protection.
 */
object ArchiveEngine {

    private val tarCompound = listOf(".tar.gz", ".tgz", ".tar.bz2", ".tbz2", ".tar.xz", ".txz", ".tar")
    private val supported = setOf("7z", "tar", "tgz", "tbz2", "txz", "gz", "bz2", "xz")

    fun isSupportedExtraArchive(name: String): Boolean {
        val lower = name.lowercase(Locale.ROOT)
        if (tarCompound.any { lower.endsWith(it) }) return true
        return lower.substringAfterLast('.', "") in supported
    }

    suspend fun extractArchive(
        archivePath: String,
        destDir: File,
        onProgress: (String, Int) -> Unit = { _, _ -> }
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(archivePath)
            val lower = file.name.lowercase(Locale.ROOT)
            destDir.mkdirs()
            val canonicalDest = destDir.canonicalPath + File.separator
            when {
                lower.endsWith(".zip") || lower.endsWith(".apk") ->
                    ZipEngine.extractZip(archivePath, destDir, onProgress).getOrThrow()
                lower.endsWith(".7z") -> extractSevenZ(file, destDir, canonicalDest, onProgress)
                lower.endsWith(".tar.gz") || lower.endsWith(".tgz") ->
                    extractTarStream(GzipCompressorInputStream(BufferedInputStream(FileInputStream(file))), destDir, canonicalDest, onProgress)
                lower.endsWith(".tar.bz2") || lower.endsWith(".tbz2") ->
                    extractTarStream(BZip2CompressorInputStream(BufferedInputStream(FileInputStream(file))), destDir, canonicalDest, onProgress)
                lower.endsWith(".tar.xz") || lower.endsWith(".txz") ->
                    extractTarStream(XZCompressorInputStream(BufferedInputStream(FileInputStream(file))), destDir, canonicalDest, onProgress)
                lower.endsWith(".tar") ->
                    extractTarStream(BufferedInputStream(FileInputStream(file)), destDir, canonicalDest, onProgress)
                lower.endsWith(".gz") -> extractSingleStream(GzipCompressorInputStream(BufferedInputStream(FileInputStream(file))), File(destDir, file.nameWithoutExtension))
                lower.endsWith(".bz2") -> extractSingleStream(BZip2CompressorInputStream(BufferedInputStream(FileInputStream(file))), File(destDir, file.nameWithoutExtension))
                lower.endsWith(".xz") -> extractSingleStream(XZCompressorInputStream(BufferedInputStream(FileInputStream(file))), File(destDir, file.nameWithoutExtension))
                else -> error("Unsupported archive format: ${file.extension}")
            }
        }
    }

    private fun extractSevenZ(
        file: File,
        destDir: File,
        canonicalDest: String,
        onProgress: (String, Int) -> Unit
    ): Int {
        var count = 0
        val buf = ByteArray(16 * 1024)
        SevenZFile.Builder().setFile(file).get().use { sz ->
            var entry = sz.nextEntry
            while (entry != null) {
                val outFile = File(destDir, entry.name)
                if (!outFile.canonicalPath.startsWith(canonicalDest) && outFile.canonicalPath != destDir.canonicalPath) {
                    throw SecurityException("Blocked unsafe 7z path: ${entry.name}")
                }
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    BufferedOutputStream(FileOutputStream(outFile)).use { bos ->
                        var read: Int
                        while (sz.read(buf).also { read = it } > 0) {
                            bos.write(buf, 0, read)
                        }
                    }
                    count++
                    onProgress(entry.name, count)
                }
                entry = sz.nextEntry
            }
        }
        return count
    }

    private fun extractTarStream(
        input: InputStream,
        destDir: File,
        canonicalDest: String,
        onProgress: (String, Int) -> Unit
    ): Int {
        var count = 0
        val buf = ByteArray(16 * 1024)
        TarArchiveInputStream(input).use { tis ->
            var entry = tis.nextEntry
            while (entry != null) {
                val outFile = File(destDir, entry.name)
                if (!outFile.canonicalPath.startsWith(canonicalDest) && outFile.canonicalPath != destDir.canonicalPath) {
                    throw SecurityException("Blocked unsafe tar path: ${entry.name}")
                }
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    BufferedOutputStream(FileOutputStream(outFile)).use { bos ->
                        var read: Int
                        while (tis.read(buf).also { read = it } != -1) {
                            bos.write(buf, 0, read)
                        }
                    }
                    count++
                    onProgress(entry.name, count)
                }
                entry = tis.nextEntry
            }
        }
        return count
    }

    private fun extractSingleStream(input: InputStream, outFile: File): Int {
        outFile.parentFile?.mkdirs()
        input.use { ins ->
            BufferedOutputStream(FileOutputStream(outFile)).use { bos ->
                ins.copyTo(bos)
            }
        }
        return 1
    }

    suspend fun listSevenZEntries(archivePath: String): Result<List<FileEntry>> = withContext(Dispatchers.IO) {
        runCatching {
            val out = mutableListOf<FileEntry>()
            SevenZFile.Builder().setFile(File(archivePath)).get().use { sz ->
                var entry = sz.nextEntry
                while (entry != null) {
                    val name = entry.name.trimEnd('/')
                    val ext = if (entry.isDirectory) "" else name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                    out.add(
                        FileEntry(
                            path = "$archivePath::${entry.name}",
                            name = name.substringAfterLast('/'),
                            isDirectory = entry.isDirectory,
                            size = entry.size.coerceAtLeast(0L),
                            lastModified = if (entry.hasLastModifiedDate) entry.lastModifiedDate.time else 0L,
                            extension = ext,
                            mimeType = FormatUtils.guessMimeType(name, entry.isDirectory),
                            isHidden = name.startsWith("."),
                            isZipEntry = true,
                            zipContainerPath = archivePath,
                            zipEntryPath = entry.name
                        )
                    )
                    entry = sz.nextEntry
                }
            }
            out
        }
    }
}
