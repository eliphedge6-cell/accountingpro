package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.UiState
import com.example.ui.components.AiResponseCard
import com.example.ui.components.GoldBadge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DocumentSolverScreen(
    solverState: UiState<String>?,
    onSolve: (List<Bitmap>, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val loadedBitmaps = remember { mutableStateListOf<Bitmap>() }
    var sourceLabel by remember { mutableStateOf("") }
    var instruction by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = decodeScaledBitmap(context, uri)
                if (bmp != null) {
                    loadedBitmaps.clear()
                    loadedBitmaps.add(bmp)
                    sourceLabel = "Uploaded Problem Image"
                    localError = null
                } else {
                    localError = "Unable to decode selected image."
                }
            }
        }
    }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val mime = context.contentResolver.getType(uri) ?: ""
                if (mime.contains("pdf")) {
                    val pages = renderPdfPages(context, uri)
                    if (pages.isNotEmpty()) {
                        loadedBitmaps.clear()
                        loadedBitmaps.addAll(pages)
                        sourceLabel = "PDF Document (${pages.size} page${if (pages.size > 1) "s" else ""})"
                        localError = null
                    } else {
                        localError = "Could not render PDF pages. Ensure it is a valid PDF."
                    }
                } else {
                    val textBytes = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()?.take(6000)
                    }
                    if (!textBytes.isNullOrBlank()) {
                        instruction = textBytes
                        sourceLabel = "Loaded Text Material"
                        localError = null
                    } else {
                        localError = "Select a PDF file or text document."
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Document & Image Solver", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Upload handwritten or printed accounting questions, assignment sheets, or authorised PDF lecture notes for step-by-step AI solutions.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_image_button")
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pick Image")
                        }
                        OutlinedButton(
                            onClick = {
                                pdfPicker.launch(arrayOf("application/pdf", "text/plain"))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_pdf_button")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pick PDF")
                        }
                    }

                    if (loadedBitmaps.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            GoldBadge(text = sourceLabel)
                            OutlinedButton(onClick = {
                                loadedBitmaps.clear()
                                sourceLabel = ""
                            }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clear")
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(loadedBitmaps) { bmp ->
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Uploaded accounting page",
                                    modifier = Modifier
                                        .size(width = 160.dp, height = 200.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = instruction,
                        onValueChange = { instruction = it },
                        label = { Text("Specific question or instructions (optional)") },
                        placeholder = { Text("e.g., Solve Question 2(b) and show the Bank Reconciliation Statement") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (localError != null) {
                        Text(localError ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }

                    Button(
                        onClick = { onSolve(loadedBitmaps.toList(), instruction) },
                        enabled = loadedBitmaps.isNotEmpty() && solverState !is UiState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("solve_doc_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analyse & Solve Step-by-Step", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (solverState != null) {
            item {
                AiResponseCard(title = "Accounting Document Solution", state = solverState)
            }
        }
    }
}

private suspend fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
    try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val original = BitmapFactory.decodeStream(stream) ?: return@withContext null
            scaleBitmap(original, maxDim = 1280)
        }
    } catch (_: Exception) {
        null
    }
}

private suspend fun renderPdfPages(context: Context, uri: Uri): List<Bitmap> = withContext(Dispatchers.IO) {
    val result = mutableListOf<Bitmap>()
    try {
        context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                val count = renderer.pageCount.coerceAtMost(4)
                for (i in 0 until count) {
                    renderer.openPage(i).use { page ->
                        val width = 1080
                        val height = ((page.height.toFloat() / page.width.coerceAtLeast(1)) * width).toInt().coerceIn(400, 1600)
                        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        Canvas(bmp).drawColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        result.add(bmp)
                    }
                }
            }
        }
    } catch (_: Exception) {
        return@withContext emptyList()
    }
    result
}

private fun scaleBitmap(bmp: Bitmap, maxDim: Int): Bitmap {
    val w = bmp.width
    val h = bmp.height
    if (w <= maxDim && h <= maxDim) return bmp
    val ratio = w.toFloat() / h.toFloat()
    val targetW = if (w >= h) maxDim else (maxDim * ratio).toInt().coerceAtLeast(1)
    val targetH = if (h > w) maxDim else (maxDim / ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bmp, targetW, targetH, true)
}
