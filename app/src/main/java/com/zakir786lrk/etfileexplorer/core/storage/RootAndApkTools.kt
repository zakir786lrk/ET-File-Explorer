package com.zakir786lrk.etfileexplorer.core.storage

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.zakir786lrk.etfileexplorer.core.model.ApkFileEntry
import com.zakir786lrk.etfileexplorer.core.model.ApkMetadata
import com.zakir786lrk.etfileexplorer.core.model.FileEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/**
 * Lightweight, zero-dependency root shell helper (`su`) for Root Explorer & Root App Manager.
 * Falls back gracefully when the device is not rooted or permission is denied.
 */
object RootManager {

    suspend fun checkRoot(): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val proc = ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start()
            val out = proc.inputStream.bufferedReader().readText()
            proc.waitFor() == 0 && out.contains("uid=0")
        }.getOrDefault(false)
    }

    suspend fun exec(command: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val proc = ProcessBuilder("su", "-c", command).redirectErrorStream(true).start()
            val out = proc.inputStream.bufferedReader().readText()
            val code = proc.waitFor()
            if (code != 0) error(out.ifBlank { "Root command exited with code $code" })
            out
        }
    }

    private fun quote(s: String): String = "'" + s.replace("'", "'\\''") + "'"

    suspend fun listDirectoryRoot(path: String, showHidden: Boolean): Result<List<FileEntry>> =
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

    suspend fun chmod(path: String, octal: String): Result<Unit> =
        exec("chmod $octal ${quote(path)}").map { }

    suspend fun chown(path: String, ownerGroup: String): Result<Unit> =
        exec("chown $ownerGroup ${quote(path)}").map { }

    suspend fun remountRw(mountPoint: String): Result<Unit> =
        exec("mount -o rw,remount ${quote(mountPoint)}").map { }

    suspend fun remountRo(mountPoint: String): Result<Unit> =
        exec("mount -o ro,remount ${quote(mountPoint)}").map { }

    suspend fun installApkSilent(apkPath: String): Result<String> =
        exec("pm install -r ${quote(apkPath)}")

    suspend fun uninstallAppSilent(packageName: String): Result<String> =
        exec("pm uninstall ${quote(packageName)}")

    suspend fun uninstallSystemAppForUser(packageName: String): Result<String> =
        exec("pm uninstall -k --user 0 ${quote(packageName)}")

    suspend fun deleteRoot(paths: List<String>): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            var count = 0
            paths.forEach { p ->
                exec("rm -rf ${quote(p)}").onSuccess { count++ }
            }
            count
        }
    }

    suspend fun mkdirRoot(path: String): Result<Unit> = exec("mkdir -p ${quote(path)}").map { }
    suspend fun renameRoot(src: String, dst: String): Result<Unit> = exec("mv ${quote(src)} ${quote(dst)}").map { }
    suspend fun copyRoot(src: String, dst: String): Result<Unit> = exec("cp -r ${quote(src)} ${quote(dst)}").map { }
}

object ApkTools {

    fun inspectApk(context: Context, path: String): ApkMetadata? = runCatching {
        val pm = context.packageManager
        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(path, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(path, 0)
        } ?: return null
        val appInfo = pkgInfo.applicationInfo ?: return null
        appInfo.sourceDir = path
        appInfo.publicSourceDir = path
        val label = appInfo.loadLabel(pm).toString()
        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) pkgInfo.longVersionCode
        else @Suppress("DEPRECATION") pkgInfo.versionCode.toLong()
        val installedPkg = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(pkgInfo.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(pkgInfo.packageName, 0)
            }
        }.getOrNull()
        val installedVersionCode = installedPkg?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) it.longVersionCode
            else @Suppress("DEPRECATION") it.versionCode.toLong()
        }
        ApkMetadata(
            label = label,
            packageName = pkgInfo.packageName,
            versionName = pkgInfo.versionName.orEmpty().ifEmpty { "?" },
            versionCode = versionCode,
            minSdk = appInfo.minSdkVersion,
            targetSdk = appInfo.targetSdkVersion,
            isInstalled = installedPkg != null,
            installedVersionName = installedPkg?.versionName,
            installedVersionCode = installedVersionCode
        )
    }.getOrNull()

    fun getAppSignatureMd5(context: Context, packageName: String): String? = runCatching {
        val pm = context.packageManager
        val sigBytes: ByteArray? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            }
            info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
        } else {
            @Suppress("DEPRECATION")
            val info = pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
            @Suppress("DEPRECATION")
            info.signatures?.firstOrNull()?.toByteArray()
        }
        sigBytes ?: return null
        val md = java.security.MessageDigest.getInstance("MD5")
        md.digest(sigBytes).joinToString("") { "%02x".format(it) }
    }.getOrNull()

    fun launchApp(context: Context, packageName: String): Boolean = runCatching {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    suspend fun scanApkFiles(context: Context, rootPath: String): List<ApkFileEntry> =
        withContext(Dispatchers.IO) {
            val root = File(rootPath)
            val hits = mutableListOf<File>()
            fun walk(dir: File, depth: Int) {
                if (depth > 6 || hits.size >= 300) return
                val children = dir.listFiles() ?: return
                for (f in children) {
                    if (hits.size >= 300) return
                    if (f.name == "Android" && depth == 0) continue
                    if (f.isDirectory) {
                        walk(f, depth + 1)
                    } else if (f.extension.lowercase(Locale.ROOT) in setOf("apk", "apks", "xapk")) {
                        hits.add(f)
                    }
                }
            }
            walk(root, 0)
            hits.sortedByDescending { it.lastModified() }.map { f ->
                val meta = if (f.extension.equals("apk", true)) inspectApk(context, f.absolutePath) else null
                ApkFileEntry(
                    path = f.absolutePath,
                    fileName = f.name,
                    sizeBytes = f.length(),
                    lastModified = f.lastModified(),
                    extension = f.extension.lowercase(Locale.ROOT),
                    metadata = meta
                )
            }
        }
}
