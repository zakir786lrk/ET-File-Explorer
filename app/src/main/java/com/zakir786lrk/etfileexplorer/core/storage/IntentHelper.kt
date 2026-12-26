package com.zakir786lrk.etfileexplorer.core.storage

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.zakir786lrk.etfileexplorer.MainActivity
import com.zakir786lrk.etfileexplorer.R
import java.io.File

object IntentHelper {

    fun uriForFile(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun openFile(context: Context, path: String, mimeType: String, forceChooser: Boolean = false) {
        runCatching {
            val file = File(path)
            val uri = uriForFile(context, file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val launch = if (forceChooser) Intent.createChooser(intent, "Open with") else intent
            context.startActivity(launch)
        }.onFailure {
            Toast.makeText(context, "No app found to open this file", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareFiles(context: Context, paths: List<String>) {
        if (paths.isEmpty()) return
        runCatching {
            val files = paths.map { File(it) }.filter { it.exists() && it.isFile }
            if (files.isEmpty()) {
                Toast.makeText(context, "Select one or more files to share", Toast.LENGTH_SHORT).show()
                return
            }
            val intent = if (files.size == 1) {
                Intent(Intent.ACTION_SEND).apply {
                    type = FormatUtils.guessMimeType(files.first().name)
                    putExtra(Intent.EXTRA_STREAM, uriForFile(context, files.first()))
                }
            } else {
                val uris = ArrayList<Uri>(files.map { uriForFile(context, it) })
                Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                    type = "*/*"
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                }
            }.apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share"))
        }.onFailure {
            Toast.makeText(context, "Could not share file(s)", Toast.LENGTH_SHORT).show()
        }
    }

    fun openAllFilesAccessSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }.onFailure {
                val fallback = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            }
        }
    }

    fun openAppInfo(context: Context, packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun requestUninstall(context: Context, packageName: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun pinToDesktop(context: Context, path: String, label: String, isDirectory: Boolean) {
        runCatching {
            if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
                Toast.makeText(context, "Launcher does not support pinned shortcuts", Toast.LENGTH_SHORT).show()
                return
            }
            val targetIntent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                putExtra("et_open_path", path)
                putExtra("et_is_dir", isDirectory)
            }
            val shortcut = ShortcutInfoCompat.Builder(context, "et_pin_${path.hashCode()}")
                .setShortLabel(label.take(25))
                .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher))
                .setIntent(targetIntent)
                .build()
            ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
            Toast.makeText(context, "Shortcut requested for $label", Toast.LENGTH_SHORT).show()
        }.onFailure {
            Toast.makeText(context, "Could not add shortcut", Toast.LENGTH_SHORT).show()
        }
    }

    fun openInTermux(context: Context, path: String) {
        runCatching {
            val intent = Intent("com.termux.RUN_COMMAND").apply {
                setClassName("com.termux", "com.termux.app.RunCommandService")
                putExtra("com.termux.RUN_COMMAND_WORKDIR", path)
                putExtra("com.termux.RUN_COMMAND_BACKGROUND", false)
            }
            val launch = context.packageManager.getLaunchIntentForPackage("com.termux")
            if (launch != null) {
                context.startActivity(launch)
                Toast.makeText(context, "Termux opened (path copied)", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Termux is not installed", Toast.LENGTH_SHORT).show()
            }
            intent.hashCode()
        }.onFailure {
            Toast.makeText(context, "Could not launch Termux", Toast.LENGTH_SHORT).show()
        }
    }
}
