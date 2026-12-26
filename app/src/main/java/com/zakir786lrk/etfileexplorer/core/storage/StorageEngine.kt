package com.zakir786lrk.etfileexplorer.core.storage

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import android.provider.MediaStore
import com.zakir786lrk.etfileexplorer.core.model.AppInfoEntry
import com.zakir786lrk.etfileexplorer.core.model.ConflictAction
import com.zakir786lrk.etfileexplorer.core.model.DiskUsageNode
import com.zakir786lrk.etfileexplorer.core.model.FileCategory
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import com.zakir786lrk.etfileexplorer.core.model.SearchFilters
import com.zakir786lrk.etfileexplorer.core.model.SortField
import com.zakir786lrk.etfileexplorer.core.model.SortOrder
import com.zakir786lrk.etfileexplorer.core.model.TempItem
import com.zakir786lrk.etfileexplorer.core.model.StorageVolumeInfo
import com.zakir786lrk.etfileexplorer.core.model.TransferProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.LinkOption
import java.security.MessageDigest
import java.util.Locale
import kotlin.coroutines.coroutineContext

class StorageEngine(private val context: Context) {

    fun primaryStoragePath(): String = Environment.getExternalStorageDirectory().absolutePath

    fun hasAllFilesAccess(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            true
        }
    }

    suspend fun getStorageVolumes(): List<StorageVolumeInfo> = withContext(Dispatchers.IO) {
        val result = mutableListOf<StorageVolumeInfo>()
        val seenPaths = linkedSetOf<String>()

        val primary = Environment.getExternalStorageDirectory()
        if (primary.exists() && seenPaths.add(primary.absolutePath)) {
            val stats = safeStatFs(primary.absolutePath)
            result.add(
                StorageVolumeInfo(
                    id = "primary",
                    label = "Internal Storage",
                    path = primary.absolutePath,
                    totalBytes = stats.first,
                    freeBytes = stats.second,
                    isRemovable = false
                )
            )
        }

        val sm = context.getSystemService(Context.STORAGE_SERVICE) as? StorageManager
        if (sm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            sm.storageVolumes.forEach { vol ->
                val dir = vol.directory ?: return@forEach
                if (!dir.exists() || !seenPaths.add(dir.absolutePath)) return@forEach
                val stats = safeStatFs(dir.absolutePath)
                if (stats.first <= 0L) return@forEach
                result.add(
                    StorageVolumeInfo(
                        id = vol.uuid ?: dir.name,
                        label = vol.getDescription(context)?.takeIf { it.isNotBlank() }
                            ?: if (vol.isRemovable) "SD / USB Storage" else "Storage",
                        path = dir.absolutePath,
                        totalBytes = stats.first,
                        freeBytes = stats.second,
                        isRemovable = vol.isRemovable
                    )
                )
            }
        }
        result
    }

    private fun safeStatFs(path: String): Pair<Long, Long> = runCatching {
        val stat = StatFs(path)
        stat.totalBytes to stat.availableBytes
    }.getOrDefault(0L to 0L)

    suspend fun listDirectory(
        path: String,
        showHidden: Boolean,
        sortField: SortField,
        sortOrder: SortOrder,
        foldersFirst: Boolean
    ): Result<List<FileEntry>> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(path)
            if (!dir.exists()) error("Folder does not exist")
            if (!dir.canRead()) error("Access denied to $path")
            val children = dir.listFiles() ?: error("Unable to read folder contents")
            val entries = children
                .asSequence()
                .filter { showHidden || !it.name.startsWith(".") }
                .map { toFileEntry(it) }
                .toList()
            sortEntries(entries, sortField, sortOrder, foldersFirst)
        }
    }

    fun toFileEntry(file: File): FileEntry {
        val nioPath = runCatching { file.toPath() }.getOrNull()
        val isSymlink = nioPath?.let { runCatching { Files.isSymbolicLink(it) }.getOrDefault(false) } ?: false
        val symlinkTarget = if (isSymlink && nioPath != null) {
            runCatching { Files.readSymbolicLink(nioPath).toString() }.getOrNull()
        } else null
        val isDir = if (isSymlink && nioPath != null) {
            runCatching { Files.isDirectory(nioPath) }.getOrDefault(file.isDirectory)
        } else file.isDirectory
        val ext = if (isDir) "" else file.name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        val childCount = if (isDir) runCatching { file.list()?.size }.getOrNull() else null
        val size = if (isDir) 0L else runCatching {
            if (nioPath != null && !isSymlink) Files.size(nioPath) else file.length()
        }.getOrDefault(file.length())
        val modified = runCatching {
            if (nioPath != null && !isSymlink) {
                Files.getLastModifiedTime(nioPath, LinkOption.NOFOLLOW_LINKS).toMillis()
            } else file.lastModified()
        }.getOrDefault(file.lastModified())

        val perms = buildString {
            append(if (isDir) 'd' else '-')
            append(if (file.canRead()) 'r' else '-')
            append(if (file.canWrite()) 'w' else '-')
            if (file.canExecute() && !isDir) append('x')
        }

        return FileEntry(
            path = file.absolutePath,
            name = file.name,
            isDirectory = isDir,
            size = size,
            lastModified = modified,
            extension = ext,
            mimeType = FormatUtils.guessMimeType(file.name, isDir),
            isHidden = file.name.startsWith("."),
            permissions = perms,
            isSymlink = isSymlink,
            symlinkTarget = symlinkTarget,
            childCount = childCount
        )
    }

    fun sortEntries(
        entries: List<FileEntry>,
        sortField: SortField,
        sortOrder: SortOrder,
        foldersFirst: Boolean
    ): List<FileEntry> {
        val baseComparator: Comparator<FileEntry> = when (sortField) {
            SortField.NAME -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
            SortField.DATE -> compareBy<FileEntry> { it.lastModified }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }
            SortField.SIZE -> compareBy<FileEntry> { if (it.isDirectory) it.childCount?.toLong() ?: -1L else it.size }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }
            SortField.TYPE -> compareBy<FileEntry> { it.extension.lowercase(Locale.ROOT) }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }
        }
        val ordered = if (sortOrder == SortOrder.DESC) baseComparator.reversed() else baseComparator
        val finalComparator = if (foldersFirst) {
            compareByDescending<FileEntry> { it.isDirectory }.then(ordered)
        } else ordered
        return entries.sortedWith(finalComparator)
    }

    suspend fun listCategory(
        category: FileCategory,
        showHidden: Boolean,
        sortField: SortField,
        sortOrder: SortOrder,
        limit: Int = 500
    ): List<FileEntry> = withContext(Dispatchers.IO) {
        when (category) {
            FileCategory.DOWNLOADS -> {
                val dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (dl.exists()) {
                    listDirectory(dl.absolutePath, showHidden, sortField, sortOrder, true).getOrDefault(emptyList())
                } else emptyList()
            }
            FileCategory.IMAGES -> queryMediaStore(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                showHidden,
                limit
            )
            FileCategory.VIDEOS -> queryMediaStore(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                showHidden,
                limit
            )
            FileCategory.AUDIO -> queryMediaStore(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                showHidden,
                limit
            )
            FileCategory.RECENT -> queryRecentFiles(showHidden, limit)
            FileCategory.DOCUMENTS, FileCategory.APPS, FileCategory.APKS, FileCategory.ARCHIVES -> {
                scanByCategory(category, showHidden, sortField, sortOrder, limit)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun queryMediaStore(
        uri: android.net.Uri,
        showHidden: Boolean,
        limit: Int
    ): List<FileEntry> = runCatching {
        val list = mutableListOf<FileEntry>()
        val projection = arrayOf(MediaStore.MediaColumns.DATA)
        val sort = "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
        context.contentResolver.query(uri, projection, null, null, sort)?.use { cursor ->
            val dataCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
            while (cursor.moveToNext() && list.size < limit) {
                if (dataCol < 0) continue
                val path = cursor.getString(dataCol) ?: continue
                val f = File(path)
                if (!f.exists() || (!showHidden && f.name.startsWith("."))) continue
                list.add(toFileEntry(f))
            }
        }
        list
    }.getOrDefault(emptyList())

    private fun queryRecentFiles(showHidden: Boolean, limit: Int): List<FileEntry> {
        val root = Environment.getExternalStorageDirectory()
        val collected = mutableListOf<File>()
        fun walk(dir: File, depth: Int) {
            if (depth > 4 || collected.size >= 1500) return
            val children = dir.listFiles() ?: return
            for (f in children) {
                if (!showHidden && f.name.startsWith(".")) continue
                if (f.name == "Android" && depth == 0) continue
                if (f.isDirectory) {
                    walk(f, depth + 1)
                } else {
                    collected.add(f)
                }
            }
        }
        walk(root, 0)
        return collected
            .sortedByDescending { it.lastModified() }
            .take(limit)
            .map { toFileEntry(it) }
    }

    private fun scanByCategory(
        category: FileCategory,
        showHidden: Boolean,
        sortField: SortField,
        sortOrder: SortOrder,
        limit: Int
    ): List<FileEntry> {
        val root = Environment.getExternalStorageDirectory()
        val hits = mutableListOf<FileEntry>()
        fun walk(dir: File, depth: Int) {
            if (depth > 5 || hits.size >= limit) return
            val children = dir.listFiles() ?: return
            for (f in children) {
                if (hits.size >= limit) return
                if (!showHidden && f.name.startsWith(".")) continue
                if (f.name == "Android" && depth == 0) continue
                if (f.isDirectory) {
                    walk(f, depth + 1)
                } else {
                    val ext = f.name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                    if (FormatUtils.categoryForExtension(ext) == category) {
                        hits.add(toFileEntry(f))
                    }
                }
            }
        }
        walk(root, 0)
        return sortEntries(hits, sortField, sortOrder, foldersFirst = false)
    }

    suspend fun search(
        rootPath: String,
        filters: SearchFilters,
        maxResults: Int = 300
    ): List<FileEntry> = withContext(Dispatchers.IO) {
        val root = File(rootPath)
        if (!root.exists()) return@withContext emptyList()
        val query = filters.query.trim()
        val regex = if (filters.useRegex && query.isNotEmpty()) {
            runCatching { Regex(query, RegexOption.IGNORE_CASE) }.getOrNull()
        } else null
        val minAgeMs = filters.maxAgeDays?.let { System.currentTimeMillis() - it * 86_400_000L }
        val results = mutableListOf<FileEntry>()

        suspend fun walk(dir: File, depth: Int) {
            coroutineContext.ensureActive()
            if (depth > 8 || results.size >= maxResults) return
            val children = dir.listFiles() ?: return
            for (f in children) {
                coroutineContext.ensureActive()
                if (results.size >= maxResults) return
                if (!filters.includeHidden && f.name.startsWith(".")) continue
                val isDir = f.isDirectory

                val matchesFilters = run {
                    if (filters.category != null && isDir) return@run false
                    if (filters.category != null) {
                        val ext = f.name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                        if (FormatUtils.categoryForExtension(ext) != filters.category) return@run false
                    }
                    if (!isDir && f.length() < filters.minSizeBytes) return@run false
                    if (minAgeMs != null && f.lastModified() < minAgeMs) return@run false
                    if (query.isEmpty()) return@run true

                    val nameMatch = if (regex != null) {
                        regex.containsMatchIn(f.name)
                    } else {
                        f.name.contains(query, ignoreCase = true)
                    }
                    if (nameMatch) return@run true
                    if (filters.searchContent && !isDir) {
                        val ext = f.name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                        if (FormatUtils.isText(ext) && f.length() in 1..2_000_000L) {
                            return@run fileContainsQuery(f, query, regex)
                        }
                    }
                    false
                }

                if (matchesFilters) {
                    results.add(toFileEntry(f))
                }
                if (isDir) {
                    walk(f, depth + 1)
                }
            }
        }
        walk(root, 0)
        results
    }

    private fun fileContainsQuery(file: File, query: String, regex: Regex?): Boolean = runCatching {
        file.bufferedReader().useLines { lines ->
            lines.any { line ->
                if (regex != null) regex.containsMatchIn(line)
                else line.contains(query, ignoreCase = true)
            }
        }
    }.getOrDefault(false)

    suspend fun createFolder(parentPath: String, name: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            require(FormatUtils.isValidFileName(name)) { "Invalid folder name" }
            val dir = File(parentPath, name)
            if (dir.exists()) error("Already exists")
            if (!dir.mkdirs()) error("Could not create folder")
            dir
        }
    }

    suspend fun createFile(parentPath: String, name: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            require(FormatUtils.isValidFileName(name)) { "Invalid file name" }
            val file = File(parentPath, name)
            if (file.exists()) error("Already exists")
            if (!file.createNewFile()) error("Could not create file")
            file
        }
    }

    suspend fun rename(path: String, newName: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            require(FormatUtils.isValidFileName(newName)) { "Invalid name" }
            val src = File(path)
            if (!src.exists()) error("Source does not exist")
            val dest = File(src.parentFile, newName)
            if (dest.exists()) error("A file with that name already exists")
            if (!src.renameTo(dest)) error("Rename failed")
            dest
        }
    }

    suspend fun batchRename(items: List<Pair<String, String>>): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            var renamed = 0
            for ((srcPath, newName) in items) {
                val src = File(srcPath)
                if (!src.exists() || src.name == newName) continue
                if (!FormatUtils.isValidFileName(newName)) continue
                val dest = uniqueFile(File(src.parentFile, newName))
                if (src.renameTo(dest)) renamed++
            }
            renamed
        }
    }

    suspend fun toggleHiddenNames(paths: List<String>): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            var changed = 0
            paths.forEach { p ->
                val src = File(p)
                if (!src.exists()) return@forEach
                val nextName = if (src.name.startsWith(".")) src.name.removePrefix(".") else ".${src.name}"
                if (nextName.isBlank()) return@forEach
                val dest = File(src.parentFile, nextName)
                if (!dest.exists() && src.renameTo(dest)) changed++
            }
            changed
        }
    }

    suspend fun toggleNoMedia(dirPath: String): Result<Boolean> = withContext(Dispatchers.IO) {
        runCatching {
            val noMedia = File(dirPath, ".nomedia")
            if (noMedia.exists()) {
                noMedia.delete()
                false
            } else {
                noMedia.createNewFile()
                true
            }
        }
    }

    suspend fun copyOrMove(
        sourcePaths: List<String>,
        destDirPath: String,
        move: Boolean,
        conflictAction: ConflictAction = ConflictAction.RENAME,
        onProgress: (TransferProgress) -> Unit = {}
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val destDir = File(destDirPath)
            if (!destDir.exists()) destDir.mkdirs()

            val expanded = mutableListOf<Pair<File, File>>()
            fun collect(src: File, target: File) {
                if (src.isDirectory) {
                    if (target.canonicalPath.startsWith(src.canonicalPath + File.separator)) {
                        throw IllegalArgumentException("Cannot copy a folder into itself: ${src.name}")
                    }
                    expanded.add(src to target)
                    src.listFiles()?.forEach { child -> collect(child, File(target, child.name)) }
                } else if (src.exists()) {
                    expanded.add(src to target)
                }
            }

            sourcePaths.forEach { sp ->
                val src = File(sp)
                val target = resolveConflict(src, File(destDir, src.name), conflictAction) ?: return@forEach
                collect(src, target)
            }

            val totalBytes = expanded.filter { !it.first.isDirectory }.sumOf { it.first.length() }
            var processedBytes = 0L
            var completed = 0
            val title = if (move) "Moving" else "Copying"

            for ((src, rawTarget) in expanded) {
                coroutineContext.ensureActive()
                if (src.isDirectory) {
                    rawTarget.mkdirs()
                    continue
                }
                if (src.canonicalPath == rawTarget.canonicalPath) continue

                onProgress(
                    TransferProgress(
                        title = title,
                        currentFile = src.name,
                        processedItems = completed,
                        totalItems = expanded.size,
                        processedBytes = processedBytes,
                        totalBytes = totalBytes,
                        isRunning = true
                    )
                )

                rawTarget.parentFile?.mkdirs()

                if (move && src.renameTo(rawTarget)) {
                    processedBytes += rawTarget.length()
                    completed++
                    continue
                }

                // Atomic verified copy via .etpart temp file to prevent 0-byte corruption
                val tempTarget = File(rawTarget.parentFile, ".${rawTarget.name}.etpart")
                val expectedSize = src.length()
                val buffer = ByteArray(32 * 1024)
                var copiedForFile = 0L

                BufferedInputStream(FileInputStream(src)).use { input ->
                    BufferedOutputStream(FileOutputStream(tempTarget)).use { output ->
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            coroutineContext.ensureActive()
                            output.write(buffer, 0, read)
                            copiedForFile += read
                            processedBytes += read
                        }
                        output.flush()
                    }
                }

                if (copiedForFile != expectedSize) {
                    tempTarget.delete()
                    error("Verification failed for ${src.name} (expected $expectedSize, got $copiedForFile)")
                }

                if (rawTarget.exists()) rawTarget.delete()
                if (!tempTarget.renameTo(rawTarget)) {
                    tempTarget.delete()
                    error("Failed to finalize ${rawTarget.name}")
                }
                rawTarget.setLastModified(src.lastModified())

                if (move) {
                    src.delete()
                }
                completed++
            }

            if (move) {
                sourcePaths.forEach { sp ->
                    val f = File(sp)
                    if (f.isDirectory) f.deleteRecursively()
                }
            }
            completed
        }
    }

    private fun resolveConflict(src: File, target: File, action: ConflictAction): File? {
        if (!target.exists()) return target
        return when (action) {
            ConflictAction.OVERWRITE -> target
            ConflictAction.SKIP -> null
            ConflictAction.OVERWRITE_IF_NEWER -> if (src.lastModified() > target.lastModified()) target else null
            ConflictAction.RENAME -> uniqueFile(target)
        }
    }

    private fun uniqueFile(target: File): File {
        if (!target.exists()) return target
        val parent = target.parentFile
        val base = target.nameWithoutExtension
        val ext = target.extension.let { if (it.isEmpty()) "" else ".$it" }
        var counter = 1
        while (true) {
            val candidate = File(parent, "$base ($counter)$ext")
            if (!candidate.exists()) return candidate
            counter++
        }
    }

    suspend fun deletePermanently(paths: List<String>): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            var count = 0
            paths.forEach { path ->
                val f = File(path)
                if (!f.exists()) return@forEach
                val ok = if (f.isDirectory) f.deleteRecursively() else f.delete()
                if (ok) count++
            }
            count
        }
    }

    suspend fun computeDirectorySize(path: String): Pair<Long, Int> = withContext(Dispatchers.IO) {
        var bytes = 0L
        var count = 0
        fun walk(f: File) {
            val children = f.listFiles() ?: return
            for (c in children) {
                if (c.isDirectory) {
                    walk(c)
                } else {
                    bytes += c.length()
                    count++
                }
            }
        }
        val root = File(path)
        if (root.isDirectory) walk(root) else {
            bytes = root.length()
            count = 1
        }
        bytes to count
    }

    suspend fun computeChecksum(path: String, algorithm: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val md = MessageDigest.getInstance(algorithm)
            val buffer = ByteArray(16 * 1024)
            BufferedInputStream(FileInputStream(path)).use { bis ->
                var len: Int
                while (bis.read(buffer).also { len = it } != -1) {
                    coroutineContext.ensureActive()
                    md.update(buffer, 0, len)
                }
            }
            md.digest().joinToString("") { "%02x".format(it) }
        }
    }

    suspend fun analyzeDisk(path: String): List<DiskUsageNode> = withContext(Dispatchers.IO) {
        val dir = File(path)
        val children = dir.listFiles() ?: return@withContext emptyList()
        children.map { child ->
            coroutineContext.ensureActive()
            if (child.isDirectory) {
                val (sz, cnt) = computeDirectorySize(child.absolutePath)
                DiskUsageNode(child.absolutePath, child.name, true, sz, cnt)
            } else {
                DiskUsageNode(child.absolutePath, child.name, false, child.length(), 1)
            }
        }.sortedByDescending { it.sizeBytes }
    }

    suspend fun findLargeFiles(minSizeBytes: Long = 50L * 1024 * 1024, limit: Int = 200): List<FileEntry> =
        withContext(Dispatchers.IO) {
            val root = Environment.getExternalStorageDirectory()
            val hits = mutableListOf<File>()
            fun walk(dir: File, depth: Int) {
                if (depth > 7) return
                val children = dir.listFiles() ?: return
                for (f in children) {
                    if (f.name == "Android" && depth == 0) continue
                    if (f.isDirectory) walk(f, depth + 1)
                    else if (f.length() >= minSizeBytes) hits.add(f)
                }
            }
            walk(root, 0)
            hits.sortedByDescending { it.length() }.take(limit).map { toFileEntry(it) }
        }

    suspend fun findTempAndEmptyItems(): List<TempItem> = withContext(Dispatchers.IO) {
        val root = Environment.getExternalStorageDirectory()
        val items = mutableListOf<TempItem>()
        val tempExtensions = setOf("tmp", "temp", "log", "bak", "etpart")

        fun walk(dir: File, depth: Int) {
            if (depth > 6 || items.size >= 400) return
            val children = dir.listFiles() ?: return
            if (children.isEmpty() && depth > 0) {
                items.add(TempItem(dir.absolutePath, dir.name, "Empty folder", 0L, true))
                return
            }
            for (f in children) {
                if (f.name == "Android" && depth == 0) continue
                if (f.isDirectory) {
                    walk(f, depth + 1)
                } else {
                    val ext = f.name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                    if (ext in tempExtensions) {
                        items.add(TempItem(f.absolutePath, f.name, ".$ext temp file", f.length(), false))
                    }
                }
            }
        }
        walk(root, 0)
        items.sortedByDescending { it.sizeBytes }
    }

    suspend fun listInstalledApps(includeSystem: Boolean = false): List<AppInfoEntry> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val packages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getInstalledPackages(0)
            }
            packages.mapNotNull { pkg ->
                val appInfo = pkg.applicationInfo ?: return@mapNotNull null
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                if (!includeSystem && isSystem) return@mapNotNull null
                val baseApk = File(appInfo.sourceDir)
                val splits = appInfo.splitSourceDirs?.toList().orEmpty()
                val totalSize = baseApk.length() + splits.sumOf { runCatching { File(it).length() }.getOrDefault(0L) }
                val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    pkg.longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    pkg.versionCode.toLong()
                }
                AppInfoEntry(
                    packageName = pkg.packageName,
                    label = appInfo.loadLabel(pm).toString(),
                    versionName = pkg.versionName.orEmpty().ifEmpty { "?" },
                    versionCode = versionCode,
                    sourceDir = appInfo.sourceDir,
                    splitSourceDirs = splits,
                    sizeBytes = totalSize,
                    firstInstallTime = pkg.firstInstallTime,
                    lastUpdateTime = pkg.lastUpdateTime,
                    isSystemApp = isSystem
                )
            }.sortedBy { it.label.lowercase(Locale.ROOT) }
        }

    suspend fun exportApk(app: AppInfoEntry, targetDir: File? = null): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val outDir = targetDir ?: File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "ETFileExplorer/Backups"
            )
            outDir.mkdirs()
            val safeLabel = app.label.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val dest = File(outDir, "${safeLabel}_v${app.versionName}.apk")
            File(app.sourceDir).copyTo(dest, overwrite = true)
            dest
        }
    }

    suspend fun readTextFile(path: String, maxBytes: Int = 512 * 1024): Result<Pair<String, Boolean>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val f = File(path)
                if (!f.exists()) error("File not found")
                val truncated = f.length() > maxBytes
                val text = if (truncated) {
                    val bytes = ByteArray(maxBytes)
                    FileInputStream(f).use { it.read(bytes) }
                    String(bytes, Charsets.UTF_8)
                } else {
                    f.readText(Charsets.UTF_8)
                }
                text to truncated
            }
        }

    suspend fun writeTextFile(path: String, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(path)
            val temp = File(file.parentFile, ".${file.name}.etpart")
            temp.writeText(content, Charsets.UTF_8)
            if (file.exists()) file.delete()
            if (!temp.renameTo(file)) {
                temp.copyTo(file, overwrite = true)
                temp.delete()
            }
        }
    }
}
