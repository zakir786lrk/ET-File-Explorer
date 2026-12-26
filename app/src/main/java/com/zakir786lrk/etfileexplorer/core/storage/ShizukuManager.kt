package com.zakir786lrk.etfileexplorer.core.storage

import android.content.pm.PackageManager
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.lang.reflect.Method
import java.util.Locale

/**
 * Non-root access to `/Android/data` and `/Android/obb` on Android 11-15+ via Shizuku.
 * Mirrors the proven `dev.rikka.shizuku:api:13.1.0` setup.
 */
object ShizukuManager {

    const val REQ_CODE = 4201

    fun isBinderAlive(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasPermission(): Boolean = runCatching {
        isBinderAlive() && !Shizuku.isPreV11() &&
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun requestPermission() {
        runCatching {
            if (isBinderAlive() && !Shizuku.isPreV11()) {
                Shizuku.requestPermission(REQ_CODE)
            }
        }
    }

    private fun newShizukuProcess(cmd: Array<String>): Process {
        val method: Method = Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        )
        method.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        return method.invoke(null, cmd, null, null) as Process
    }

    private fun quote(s: String): String = "'" + s.replace("'", "'\\''") + "'"

    suspend fun exec(command: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (!hasPermission()) error("Shizuku permission not granted")
            val proc = newShizukuProcess(arrayOf("sh", "-c", command))
            val out = proc.inputStream.bufferedReader().readText()
            val err = proc.errorStream.bufferedReader().readText()
            val code = proc.waitFor()
            if (code != 0) error(err.ifBlank { out.ifBlank { "Shizuku command failed ($code)" } })
            out
        }
    }

    suspend fun listDirectory(path: String, showHidden: Boolean): Result<List<FileEntry>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val flags = if (showHidden) "-la" else "-l"
                val out = exec("ls $flags ${quote(path)}").getOrThrow()
                val entries = mutableListOf<FileEntry>()
                out.lineSequence().forEach { line ->
                    if (line.startsWith("total ") || line.isBlank()) return@forEach
                    val parts = line.trim().split(Regex("\\s+"), limit = 8)
                    if (parts.size < 8) return@forEach
                    val perms = parts[0]
                    val size = parts[4].toLongOrNull() ?: 0L
                    val rawName = parts[7]
                    val isLink = perms.startsWith('l')
                    val name = if (isLink && rawName.contains(" -> ")) rawName.substringBefore(" -> ") else rawName
                    if (name == "." || name == "..") return@forEach
                    val linkTarget = if (isLink && rawName.contains(" -> ")) rawName.substringAfter(" -> ") else null
                    val isDir = perms.startsWith('d')
                    val fullPath = if (path == "/") "/$name" else "$path/$name"
                    val ext = if (isDir) "" else name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                    entries.add(
                        FileEntry(
                            path = fullPath,
                            name = name,
                            isDirectory = isDir,
                            size = size,
                            lastModified = 0L,
                            extension = ext,
                            mimeType = FormatUtils.guessMimeType(name, isDir),
                            isHidden = name.startsWith("."),
                            permissions = perms.take(10),
                            isSymlink = isLink,
                            symlinkTarget = linkTarget
                        )
                    )
                }
                entries
            }
        }

    suspend fun mkdir(path: String): Result<Unit> = exec("mkdir -p ${quote(path)}").map { }
    suspend fun rename(src: String, dst: String): Result<Unit> = exec("mv ${quote(src)} ${quote(dst)}").map { }
    suspend fun copy(src: String, dst: String): Result<Unit> = exec("cp -r ${quote(src)} ${quote(dst)}").map { }
    suspend fun delete(paths: List<String>): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            var count = 0
            paths.forEach { p -> if (exec("rm -rf ${quote(p)}").isSuccess) count++ }
            count
        }
    }
}
