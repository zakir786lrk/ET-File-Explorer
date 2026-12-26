package com.zakir786lrk.etfileexplorer.core.storage

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.zakir786lrk.etfileexplorer.core.model.TrashItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class TrashManager(private val context: Context) {
    private val gson = Gson()
    private val trashDir: File by lazy {
        val dir = File(context.getExternalFilesDir(null) ?: context.filesDir, ".ETTrash")
        dir.mkdirs()
        dir
    }
    private val manifestFile: File by lazy { File(trashDir, "manifest.json") }

    private val _items = MutableStateFlow(loadManifest())
    val items: StateFlow<List<TrashItem>> = _items.asStateFlow()

    private fun loadManifest(): List<TrashItem> = runCatching {
        if (!manifestFile.exists()) return emptyList()
        val type = object : TypeToken<List<TrashItem>>() {}.type
        gson.fromJson<List<TrashItem>>(manifestFile.readText(), type) ?: emptyList()
    }.getOrDefault(emptyList())

    private fun saveManifest(list: List<TrashItem>) {
        trashDir.mkdirs()
        manifestFile.writeText(gson.toJson(list))
        _items.value = list
    }

    suspend fun moveToTrash(paths: List<String>): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val current = _items.value.toMutableList()
            var moved = 0
            for (path in paths) {
                val src = File(path)
                if (!src.exists()) continue
                val id = UUID.randomUUID().toString()
                val target = File(trashDir, "${id}_${src.name}")
                val size = if (src.isDirectory) src.walkTopDown().filter { it.isFile }.sumOf { it.length() } else src.length()
                val ok = src.renameTo(target) || runCatching {
                    if (src.isDirectory) {
                        src.copyRecursively(target, overwrite = true) && src.deleteRecursively()
                    } else {
                        src.copyTo(target, overwrite = true)
                        src.delete()
                    }
                }.getOrDefault(false)
                if (ok) {
                    current.add(
                        0,
                        TrashItem(
                            id = id,
                            originalPath = src.absolutePath,
                            trashPath = target.absolutePath,
                            name = src.name,
                            isDirectory = target.isDirectory,
                            size = size,
                            deletedAt = System.currentTimeMillis()
                        )
                    )
                    moved++
                }
            }
            saveManifest(current)
            moved
        }
    }

    suspend fun moveToTrashReturningIds(paths: List<String>): Result<List<String>> = withContext(Dispatchers.IO) {
        runCatching {
            val current = _items.value.toMutableList()
            val addedIds = mutableListOf<String>()
            for (path in paths) {
                val src = File(path)
                if (!src.exists()) continue
                val id = UUID.randomUUID().toString()
                val target = File(trashDir, "${id}_${src.name}")
                val size = if (src.isDirectory) src.walkTopDown().filter { it.isFile }.sumOf { it.length() } else src.length()
                val ok = src.renameTo(target) || runCatching {
                    if (src.isDirectory) {
                        src.copyRecursively(target, overwrite = true) && src.deleteRecursively()
                    } else {
                        src.copyTo(target, overwrite = true)
                        src.delete()
                    }
                }.getOrDefault(false)
                if (ok) {
                    current.add(
                        0,
                        TrashItem(
                            id = id,
                            originalPath = src.absolutePath,
                            trashPath = target.absolutePath,
                            name = src.name,
                            isDirectory = target.isDirectory,
                            size = size,
                            deletedAt = System.currentTimeMillis()
                        )
                    )
                    addedIds.add(id)
                }
            }
            saveManifest(current)
            addedIds
        }
    }

    suspend fun restoreByIds(ids: List<String>): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            var restored = 0
            ids.forEach { id ->
                val item = _items.value.firstOrNull { it.id == id } ?: return@forEach
                if (restore(item).isSuccess) restored++
            }
            restored
        }
    }

    suspend fun restore(item: TrashItem): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val src = File(item.trashPath)
            val dest = File(item.originalPath)
            dest.parentFile?.mkdirs()
            if (!src.exists()) error("Trash item no longer exists")
            val finalDest = if (dest.exists()) {
                File(dest.parentFile, "${dest.nameWithoutExtension}_restored${if (dest.extension.isEmpty()) "" else ".${dest.extension}"}")
            } else dest
            val ok = src.renameTo(finalDest) || runCatching {
                if (src.isDirectory) {
                    src.copyRecursively(finalDest, overwrite = true) && src.deleteRecursively()
                } else {
                    src.copyTo(finalDest, overwrite = true)
                    src.delete()
                }
            }.getOrDefault(false)
            if (!ok) error("Restore failed")
            saveManifest(_items.value.filterNot { it.id == item.id })
        }
    }

    suspend fun deleteForever(item: TrashItem): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val f = File(item.trashPath)
            if (f.exists()) {
                if (f.isDirectory) f.deleteRecursively() else f.delete()
            }
            saveManifest(_items.value.filterNot { it.id == item.id })
        }
    }

    suspend fun emptyTrash(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _items.value.forEach { item ->
                val f = File(item.trashPath)
                if (f.exists()) {
                    if (f.isDirectory) f.deleteRecursively() else f.delete()
                }
            }
            saveManifest(emptyList())
        }
    }
}
