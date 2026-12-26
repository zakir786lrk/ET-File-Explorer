package com.zakir786lrk.etfileexplorer.core.storage

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.os.Environment
import com.zakir786lrk.etfileexplorer.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.util.zip.ZipInputStream

data class SplitInstallResult(val apkCount: Int, val obbCount: Int)

/**
 * Installs split APK bundles (`.apks`, `.xapk`, `.apkm`) via Android `PackageInstaller` sessions
 * and copies embedded `.obb` files into `/Android/obb/<pkg>/` (with Shizuku/Root fallback).
 */
object SplitApkInstaller {

    suspend fun installBundle(
        context: Context,
        bundlePath: String,
        useShizuku: Boolean,
        useRoot: Boolean
    ): Result<SplitInstallResult> = withContext(Dispatchers.IO) {
        runCatching {
            val tempDir = File(context.cacheDir, "et_split_${System.currentTimeMillis()}").apply { mkdirs() }
            val apkFiles = mutableListOf<File>()
            val obbFiles = mutableListOf<Pair<String, File>>()

            ZipInputStream(FileInputStream(bundlePath).buffered()).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val lower = entry.name.lowercase()
                    if (!entry.isDirectory && lower.endsWith(".apk")) {
                        val out = File(tempDir, File(entry.name).name)
                        out.outputStream().use { zis.copyTo(it) }
                        apkFiles.add(out)
                    } else if (!entry.isDirectory && lower.endsWith(".obb")) {
                        val parts = entry.name.replace('\\', '/').split('/')
                        val pkg = parts.dropLast(1).lastOrNull { it.contains('.') }.orEmpty()
                        val out = File(tempDir, File(entry.name).name)
                        out.outputStream().use { zis.copyTo(it) }
                        obbFiles.add(pkg to out)
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }

            if (apkFiles.isEmpty()) error("No APK files found inside bundle")

            // Copy OBBs first when present
            var obbCopied = 0
            val obbRoot = "${Environment.getExternalStorageDirectory().absolutePath}/Android/obb"
            obbFiles.forEach { (pkg, src) ->
                if (pkg.isBlank()) return@forEach
                val targetDir = "$obbRoot/$pkg"
                val targetFile = "$targetDir/${src.name}"
                val ok = runCatching {
                    File(targetDir).mkdirs()
                    src.copyTo(File(targetFile), overwrite = true)
                    true
                }.getOrDefault(false)
                if (ok) {
                    obbCopied++
                } else if (useShizuku && ShizukuManager.hasPermission()) {
                    ShizukuManager.mkdir(targetDir)
                    if (ShizukuManager.copy(src.absolutePath, targetFile).isSuccess) obbCopied++
                } else if (useRoot) {
                    RootManager.mkdirRoot(targetDir)
                    if (RootManager.copyRoot(src.absolutePath, targetFile).isSuccess) obbCopied++
                }
            }

            // Create PackageInstaller multi-APK session
            val installer = context.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            val sessionId = installer.createSession(params)
            installer.openSession(sessionId).use { session ->
                apkFiles.forEach { apk ->
                    session.openWrite(apk.name, 0, apk.length()).use { out ->
                        apk.inputStream().use { it.copyTo(out) }
                        session.fsync(out)
                    }
                }
                val piFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                } else PendingIntent.FLAG_UPDATE_CURRENT
                val statusIntent = Intent(context, MainActivity::class.java).apply {
                    action = "com.zakir786lrk.etfileexplorer.SPLIT_INSTALL_STATUS"
                }
                session.commit(PendingIntent.getActivity(context, sessionId, statusIntent, piFlags).intentSender)
            }

            SplitInstallResult(apkFiles.size, obbCopied)
        }
    }
}
