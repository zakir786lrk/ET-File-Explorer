package com.zakir786lrk.etfileexplorer.ui.viewer

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import com.zakir786lrk.etfileexplorer.core.storage.StorageEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageViewerScreen(
    paths: List<String>,
    initialIndex: Int,
    onBack: () -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, (paths.size - 1).coerceAtLeast(0)),
        pageCount = { paths.size }
    )
    val currentName = paths.getOrNull(pagerState.currentPage)?.substringAfterLast('/') ?: "Image"

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black.copy(alpha = 0.72f),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                title = {
                    Column {
                        Text(currentName, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                        Text("${pagerState.currentPage + 1} / ${paths.size}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
        ) { page ->
            val path = paths[page]
            var bitmap by remember(path) { mutableStateOf<Bitmap?>(null) }
            var scale by remember(path) { mutableFloatStateOf(1f) }
            var offset by remember(path) { mutableStateOf(Offset.Zero) }

            LaunchedEffect(path) {
                bitmap = withContext(Dispatchers.IO) {
                    runCatching {
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        BitmapFactory.decodeFile(path, bounds)
                        var sample = 1
                        while (bounds.outWidth / sample > 2200 || bounds.outHeight / sample > 2200) {
                            sample *= 2
                        }
                        BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
                    }.getOrNull()
                }
            }

            val transformState = rememberTransformableState { zoomChange, panChange, _ ->
                scale = (scale * zoomChange).coerceIn(1f, 5f)
                offset = if (scale > 1f) offset + panChange else Offset.Zero
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .transformable(state = transformState),
                contentAlignment = Alignment.Center
            ) {
                val bmp = bitmap
                if (bmp == null) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = path,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextEditorScreen(
    path: String,
    storageEngine: StorageEngine,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val name = path.substringAfterLast('/')
    val isMarkdown = FormatUtils.isMarkdown(name.substringAfterLast('.', ""))
    var text by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var truncated by remember { mutableStateOf(false) }
    var previewMarkdown by remember { mutableStateOf(false) }
    var dirty by remember { mutableStateOf(false) }

    LaunchedEffect(path) {
        loading = true
        storageEngine.readTextFile(path).onSuccess { (content, wasTruncated) ->
            text = content
            truncated = wasTruncated
        }.onFailure { err ->
            Toast.makeText(context, err.message ?: "Failed to read file", Toast.LENGTH_SHORT).show()
        }
        loading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(if (dirty) "$name *" else name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (truncated) {
                            Text("Preview truncated (512 KB)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (isMarkdown) {
                        IconButton(onClick = { previewMarkdown = !previewMarkdown }) {
                            Icon(
                                if (previewMarkdown) Icons.Rounded.Edit else Icons.Rounded.Preview,
                                contentDescription = "Toggle Markdown preview"
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            scope.launch {
                                storageEngine.writeTextFile(path, text).onSuccess {
                                    dirty = false
                                    Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
                                }.onFailure { err ->
                                    Toast.makeText(context, err.message ?: "Save failed", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        enabled = !truncated && dirty
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = "Save")
                    }
                }
            )
        }
    ) { padding ->
        when {
            loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            previewMarkdown -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                SimpleMarkdownPreview(text)
            }
            else -> {
                val lines = text.count { it == '\n' } + 1
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        for (i in 1..lines) {
                            Text(
                                text = i.toString(),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    BasicTextField(
                        value = text,
                        onValueChange = {
                            if (!truncated) {
                                text = it
                                dirty = true
                            }
                        },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun SimpleMarkdownPreview(markdown: String) {
    markdown.lines().forEach { line ->
        when {
            line.startsWith("### ") -> Text(
                line.removePrefix("### "),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
            )
            line.startsWith("## ") -> Text(
                line.removePrefix("## "),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
            line.startsWith("# ") -> Text(
                line.removePrefix("# "),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
            )
            line.startsWith("- ") || line.startsWith("* ") -> Text(
                "• ${line.drop(2)}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(start = 8.dp, top = 2.dp, bottom = 2.dp)
            )
            line.isBlank() -> Text("")
            else -> Text(
                line,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
}
