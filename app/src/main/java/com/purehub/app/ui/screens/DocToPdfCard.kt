package com.purehub.app.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import com.purehub.app.ui.LocalizedText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.purehub.app.feature.docpdf.CapturedDocPage
import com.purehub.app.feature.docpdf.CropAdjustments
import com.purehub.app.feature.docpdf.DocPdfRepository
import com.purehub.app.feature.docpdf.ExportedPdf
import com.purehub.app.feature.docpdf.ImportedPdf
import com.purehub.app.feature.docpdf.PdfToolboxRepository
import com.purehub.app.feature.docpdf.PdfPageException
import com.purehub.app.feature.docpdf.VisualSignature
import com.purehub.app.ui.LocalSnackbarHostState
import com.purehub.app.ui.LocalAppLanguage
import com.purehub.app.ui.translateUiText
import com.purehub.app.ui.appText
import kotlinx.coroutines.CancellationException
import java.util.concurrent.Executor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class DocToPdfMenuAction { Camera, Images, PdfToolbox }

@Composable
fun DocToPdfCard(
    hasCameraPermission: Boolean,
    onRequestCameraPermission: () -> Unit,
    menuAction: DocToPdfMenuAction? = null,
    onMenuActionHandled: () -> Unit = {},
    innerPadding: PaddingValues = PaddingValues(0.dp),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateAsState()
    val previewsVisible = lifecycleState.isAtLeast(Lifecycle.State.STARTED)
    val repository = remember { DocPdfRepository(context.applicationContext) }
    val pdfToolbox = remember { PdfToolboxRepository(context.applicationContext) }
    val snackbarHostState = LocalSnackbarHostState.current
    val appLanguage = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    val cameraExecutor = remember { ContextCompat.getMainExecutor(context) }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }
    val pages = remember { mutableStateListOf<CapturedDocPage>() }
    var selectedPageIndex by remember { mutableIntStateOf(-1) }
    var crop by remember { mutableStateOf(CropAdjustments(left = 0.04f, top = 0.04f, right = 0.04f, bottom = 0.04f)) }
    var documentTitle by rememberSaveable { mutableStateOf("purehub_doc") }
    var exportMessage by rememberSaveable { mutableStateOf("") }
    var exportedPdf by remember { mutableStateOf<ExportedPdf?>(null) }
    var exportPage by remember { mutableIntStateOf(0) }
    var exportPageCount by remember { mutableIntStateOf(0) }
    var exportFailed by remember { mutableStateOf(false) }
    val importedPdfs = remember { mutableStateListOf<ImportedPdf>() }
    var rangeStart by rememberSaveable { mutableStateOf("1") }
    var rangeEnd by rememberSaveable { mutableStateOf("1") }
    var signerName by rememberSaveable { mutableStateOf("") }
    var signaturePage by rememberSaveable { mutableStateOf("1") }
    var pdfQuality by rememberSaveable { mutableStateOf(0.72f) }
    var pdfBusy by remember { mutableStateOf(false) }
    var cameraMode by rememberSaveable { mutableStateOf(false) }
    var showToolbox by rememberSaveable { mutableStateOf(false) }
    var showPageEdits by rememberSaveable { mutableStateOf(false) }
    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) scope.launch {
            exportMessage = "Importing ${uris.size} image(s)..."
            val imported = withContext(Dispatchers.IO) {
                uris.take(30).mapIndexedNotNull { index, uri ->
                    runCatching { repository.importImage(uri, index) }.getOrNull()
                }
            }
            pages.addAll(imported)
            selectedPageIndex = pages.lastIndex
            exportMessage = "${imported.size} image(s) imported; ${pages.size} page(s) staged locally."
        }
    }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) scope.launch {
            pdfBusy = true
            exportMessage = "Opening ${uris.size} PDF file(s) locally..."
            val imported = withContext(Dispatchers.IO) {
                uris.take(8 - importedPdfs.size).mapIndexedNotNull { index, uri ->
                    runCatching { pdfToolbox.importPdf(uri, importedPdfs.size + index) }.getOrNull()
                }
            }
            importedPdfs.addAll(imported)
            importedPdfs.firstOrNull()?.let { rangeEnd = it.pageCount.toString() }
            exportMessage = "${imported.size} PDF file(s) opened privately."
            pdfBusy = false
        }
    }

    LaunchedEffect(menuAction) {
        when (menuAction) {
            DocToPdfMenuAction.Camera -> {
                cameraMode = true
                if (!hasCameraPermission) onRequestCameraPermission()
            }
            DocToPdfMenuAction.Images -> {
                cameraMode = false
                galleryPicker.launch(arrayOf("image/*"))
            }
            DocToPdfMenuAction.PdfToolbox -> {
                cameraMode = false
                showToolbox = true
                pdfPicker.launch(arrayOf("application/pdf"))
            }
            null -> return@LaunchedEffect
        }
        onMenuActionHandled()
    }

    fun runPdfTool(message: String, action: () -> ExportedPdf) {
        scope.launch {
            pdfBusy = true
            exportMessage = message
            runCatching { withContext(Dispatchers.IO) { action() } }
                .onSuccess {
                    exportedPdf = it
                    exportMessage = "Saved locally to ${it.file.absolutePath}"
                    snackbarHostState.showSnackbar(translateUiText("PDF ready locally.", appLanguage))
                }
                .onFailure { exportMessage = it.message ?: "The PDF operation could not be completed." }
            pdfBusy = false
        }
    }

    LaunchedEffect(Unit) {
        val staged = repository.loadStagedOcrPages()
        if (staged.isNotEmpty()) {
            pages.clear()
            pages.addAll(staged)
            selectedPageIndex = 0
            cameraMode = false
            exportMessage = "Loaded ${pages.size} OCR page(s). Export creates a searchable PDF."
        }
    }

    if (cameraMode) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF07111E)),
        ) {
            if (hasCameraPermission) {
                AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = 60.dp)
                        .fillMaxWidth(0.9f)
                        .aspectRatio(0.59f)
                        .border(3.dp, Color(0xFF67E8F9), RoundedCornerShape(24.dp)),
                )
                LaunchedEffect(previewView) {
                    bindDocumentCamera(
                        context = context,
                        previewView = previewView,
                        lifecycleOwner = lifecycleOwner,
                        imageCapture = imageCapture,
                    )
                }
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(14.dp)
                        .fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LocalizedText("Ready. Capture a page or choose an image.", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { galleryPicker.launch(arrayOf("image/*")) }) { LocalizedText("Image") }
                            Button(onClick = {
                                capturePage(
                                    context = context,
                                    repository = repository,
                                    imageCapture = imageCapture,
                                    executor = cameraExecutor,
                                    onPageCaptured = {
                                        pages += it
                                        selectedPageIndex = pages.lastIndex
                                        exportMessage = "${pages.size} page(s) staged locally."
                                        cameraMode = false
                                    },
                                    onError = { message -> exportMessage = message },
                                )
                            }) { LocalizedText("Capture Page") }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LocalizedText("Camera stays off until you allow it", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Button(onClick = onRequestCameraPermission) { LocalizedText("Allow Camera for Doc Capture") }
                }
            }
        }
    } else Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(innerPadding),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (pages.isEmpty()) {
                LocalizedText("Capture pages, then export a local PDF.", style = MaterialTheme.typography.bodyMedium)
            } else {
                val selectedPage = pages.getOrNull(selectedPageIndex)
                selectedPage?.let { page ->
                    val largeBitmap = if (previewsVisible) {
                        remember(page.file.absolutePath, page.file.lastModified()) { decodePdfPreview(page.file, 960) }
                    } else null
                    largeBitmap?.let {
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = translateUiText("Selected captured page", appLanguage),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pages.forEachIndexed { index, page ->
                        val bitmap = if (previewsVisible) {
                            remember(page.file.absolutePath, page.file.lastModified()) { decodePdfPreview(page.file, 192) }
                        } else null
                        Card(
                            modifier = Modifier.padding(vertical = 4.dp),
                            onClick = { selectedPageIndex = index },
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                bitmap?.let {
                                    Image(
                                        bitmap = it.asImageBitmap(),
                                        contentDescription = translateUiText("Captured page", appLanguage),
                                        modifier = Modifier.size(56.dp),
                                    )
                                }
                                LocalizedText(
                                    text = if (selectedPageIndex == index) "Page ${index + 1} selected" else "Page ${index + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }
            }
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = documentTitle,
                onValueChange = { documentTitle = it },
                label = { LocalizedText("Document title") },
                singleLine = true,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(onClick = { cameraMode = true }) { LocalizedText("Capture Page") }
                OutlinedButton(onClick = { galleryPicker.launch(arrayOf("image/*")) }) {
                    LocalizedText("Import images")
                }
                Button(
                    enabled = pages.isNotEmpty() && exportPage == 0 && !pdfBusy,
                    onClick = {
                        val draft = pages.toList()
                        val title = documentTitle
                        exportPageCount = draft.size
                        exportPage = 1
                        exportFailed = false
                        exportedPdf = null
                        scope.launch {
                            try {
                                exportedPdf = withContext(Dispatchers.IO) {
                                    repository.exportPdf(draft, title) { index -> exportPage = index }
                                }
                                exportMessage = appText(appLanguage, "PDF saved", "Đã lưu PDF", "PDF 已保存", "PDF guardado")
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (error: Exception) {
                                exportFailed = true
                                val page = (error as? PdfPageException)?.pageNumber
                                exportMessage = if (page != null) {
                                    appText(appLanguage, "Check page $page and try again.", "Kiểm tra trang $page rồi thử lại.", "请检查第 $page 页后重试。", "Revisa la página $page y vuelve a intentarlo.")
                                } else {
                                    appText(appLanguage, "Could not save the PDF.", "Không lưu được PDF.", "无法保存 PDF。", "No se pudo guardar el PDF.")
                                }
                            } finally {
                                exportPage = 0
                            }
                        }
                    },
                ) {
                    LocalizedText(
                        when {
                            exportPage > 0 -> {
                                val progress = "$exportPage/$exportPageCount"
                                appText(appLanguage, "Exporting $progress", "Đang xuất $progress", "正在导出 $progress", "Exportando $progress")
                            }
                            exportFailed -> appText(appLanguage, "Retry export", "Xuất lại", "重新导出", "Reintentar")
                            else -> translateUiText("Export PDF", appLanguage)
                        },
                    )
                }
            }

            exportedPdf?.let { pdf ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val openIntent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(pdf.uri, "application/pdf")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(openIntent, "Open PDF"))
                                scope.launch { snackbarHostState.showSnackbar(translateUiText("Opening exported PDF.", appLanguage)) }
                            },
                        ) {
                            LocalizedText("Open PDF")
                        }
                        Button(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, pdf.uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share PDF"))
                                scope.launch { snackbarHostState.showSnackbar(translateUiText("PDF ready to share.", appLanguage)) }
                            },
                        ) {
                            LocalizedText("Share PDF")
                        }
                    }
                }

            if (exportMessage.isNotBlank()) {
                LocalizedText(exportMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (pages.isNotEmpty()) {
                OutlinedButton(onClick = { showPageEdits = !showPageEdits }) {
                    LocalizedText(if (showPageEdits) "Close" else "Crop selected page directly")
                }
                if (showPageEdits) {
                    LocalizedText(
                        text = "Crop selected page directly",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    CropSlider("Left", crop.left) { crop = crop.copy(left = it) }
                    CropSlider("Top", crop.top) { crop = crop.copy(top = it) }
                    CropSlider("Right", crop.right) { crop = crop.copy(right = it) }
                    CropSlider("Bottom", crop.bottom) { crop = crop.copy(bottom = it) }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val index = selectedPageIndex
                                if (index in pages.indices) {
                                    pages[index] = repository.enhancePage(pages[index], crop)
                                    exportMessage = "Applied crop and enhancement to page ${index + 1}."
                                }
                            },
                        ) {
                            LocalizedText("Apply Crop")
                        }
                        Button(
                            onClick = {
                                val index = selectedPageIndex
                                if (index in pages.indices) scope.launch {
                                    exportMessage = "Finding document edges locally..."
                                    val result = withContext(Dispatchers.IO) {
                                        repository.autoCropAndEnhancePage(pages[index])
                                    }
                                    if (result.applied) {
                                        pages[index] = result.page
                                        exportMessage = "Auto-framed page ${index + 1} (${(result.confidence * 100).toInt()}% confidence). Review before export."
                                    } else {
                                        exportMessage = "No reliable page frame found. Use the crop sliders instead."
                                    }
                                }
                            },
                        ) {
                            LocalizedText("Auto crop")
                        }
                        Button(
                            onClick = {
                                val snapshot = pages.toList()
                                scope.launch {
                                    exportMessage = "Cleaning ${snapshot.size} page(s) locally…"
                                    val cleaned = withContext(Dispatchers.IO) {
                                        snapshot.map { repository.enhancePage(it, CropAdjustments()) }
                                    }
                                    pages.clear()
                                    pages.addAll(cleaned)
                                    selectedPageIndex = selectedPageIndex.coerceIn(0, pages.lastIndex)
                                    exportMessage = "Cleaned ${cleaned.size} page(s) locally. Review before export."
                                }
                            },
                        ) {
                            LocalizedText("Clean all pages")
                        }
                        Button(
                            onClick = {
                                val snapshot = pages.toList()
                                scope.launch {
                                    exportMessage = "Auto-framing ${snapshot.size} page(s) locally..."
                                    val results = withContext(Dispatchers.IO) {
                                        snapshot.map(repository::autoCropAndEnhancePage)
                                    }
                                    pages.clear()
                                    pages.addAll(results.map { it.page })
                                    selectedPageIndex = selectedPageIndex.coerceIn(0, pages.lastIndex)
                                    val applied = results.count { it.applied }
                                    exportMessage = "Auto-framed $applied/${results.size} page(s). Pages without a reliable edge were left unchanged."
                                }
                            },
                        ) {
                            LocalizedText("Auto crop all")
                        }
                        Button(
                            onClick = {
                                if (selectedPageIndex > 0) {
                                    val current = pages[selectedPageIndex]
                                    pages[selectedPageIndex] = pages[selectedPageIndex - 1]
                                    pages[selectedPageIndex - 1] = current
                                    selectedPageIndex -= 1
                                }
                            },
                        ) {
                            LocalizedText("Move Left")
                        }
                        Button(
                            onClick = {
                                if (selectedPageIndex in 0 until pages.lastIndex) {
                                    val current = pages[selectedPageIndex]
                                    pages[selectedPageIndex] = pages[selectedPageIndex + 1]
                                    pages[selectedPageIndex + 1] = current
                                    selectedPageIndex += 1
                                }
                            },
                        ) {
                            LocalizedText("Move Right")
                        }
                        Button(
                            onClick = {
                                if (selectedPageIndex in pages.indices) {
                                    pages.removeAt(selectedPageIndex)
                                    selectedPageIndex = if (pages.isEmpty()) -1 else (selectedPageIndex - 1).coerceAtLeast(0)
                                    exportMessage = "Removed selected page."
                                }
                            },
                        ) {
                            LocalizedText("Remove")
                        }
                    }
                }
            }
            OutlinedButton(onClick = { showToolbox = !showToolbox }) {
                LocalizedText(if (showToolbox) "Close" else "PDF toolbox")
            }
            if (showToolbox) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(enabled = !pdfBusy && importedPdfs.size < 8, onClick = { pdfPicker.launch(arrayOf("application/pdf")) }) {
                        LocalizedText("Add PDFs")
                    }
                    Button(
                        enabled = !pdfBusy && importedPdfs.size >= 2,
                        onClick = { runPdfTool("Merging ${importedPdfs.size} PDFs locally...") { pdfToolbox.merge(importedPdfs, "${documentTitle}_merged") } },
                    ) { LocalizedText("Merge PDFs") }
                    Button(enabled = importedPdfs.isNotEmpty() && !pdfBusy, onClick = { importedPdfs.clear(); exportMessage = "PDF toolbox cleared." }) {
                        LocalizedText("Clear PDFs")
                    }
                }
                importedPdfs.forEachIndexed { index, item ->
                    LocalizedText("${index + 1}. ${item.name} · ${item.pageCount} pages · ${item.bytes / 1024} KB", style = MaterialTheme.typography.bodySmall)
                }
                importedPdfs.firstOrNull()?.let { source ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = rangeStart,
                            onValueChange = { rangeStart = it.filter(Char::isDigit).take(4) },
                            label = { LocalizedText("From page") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = rangeEnd,
                            onValueChange = { rangeEnd = it.filter(Char::isDigit).take(4) },
                            label = { LocalizedText("To page") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Button(
                        enabled = !pdfBusy,
                        onClick = {
                            runPdfTool("Extracting pages locally...") {
                                pdfToolbox.split(source, rangeStart.toIntOrNull() ?: 1, rangeEnd.toIntOrNull() ?: source.pageCount, "${documentTitle}_pages")
                            }
                        },
                    ) { LocalizedText("Extract pages") }
                    LocalizedText("Compression quality ${(pdfQuality * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                    Slider(value = pdfQuality, onValueChange = { pdfQuality = it }, valueRange = 0.45f..0.9f)
                    Button(
                        enabled = !pdfBusy,
                        onClick = { runPdfTool("Compressing PDF locally...") { pdfToolbox.compress(source, "${documentTitle}_compressed", pdfQuality) } },
                    ) { LocalizedText("Compress PDF") }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = signerName,
                            onValueChange = { signerName = it.take(42) },
                            label = { LocalizedText("Signer name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = signaturePage,
                            onValueChange = { signaturePage = it.filter(Char::isDigit).take(4) },
                            label = { LocalizedText("Page") },
                            singleLine = true,
                            modifier = Modifier.weight(0.45f),
                        )
                    }
                    Button(
                        enabled = !pdfBusy && signerName.isNotBlank(),
                        onClick = {
                            runPdfTool("Adding a visual signature locally...") {
                                pdfToolbox.sign(source, "${documentTitle}_signed", VisualSignature(signerName, signaturePage.toIntOrNull() ?: 1))
                            }
                        },
                    ) { LocalizedText("Sign PDF") }
                    LocalizedText(
                        "Visual signature only; it is not a certificate-backed digital signature.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun decodePdfPreview(file: java.io.File, longestEdge: Int): android.graphics.Bitmap? {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, options)
    var sample = 1
    while (maxOf(options.outWidth, options.outHeight) / sample > longestEdge * 2) {
        sample *= 2
    }
    options.inJustDecodeBounds = false
    options.inSampleSize = sample
    return BitmapFactory.decodeFile(file.absolutePath, options)
}

@Composable
private fun CropSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LocalizedText(
            text = "$label ${(value * 100).toInt()}%",
            style = MaterialTheme.typography.bodyMedium,
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..0.18f,
        )
    }
}

private fun bindDocumentCamera(
    context: Context,
    previewView: PreviewView,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    imageCapture: ImageCapture,
) {
    val provider = ProcessCameraProvider.getInstance(context).get()
    val preview = Preview.Builder().build().also {
        it.surfaceProvider = previewView.surfaceProvider
    }
    provider.unbindAll()
    provider.bindToLifecycle(
        lifecycleOwner,
        CameraSelector.DEFAULT_BACK_CAMERA,
        preview,
        imageCapture,
    )
}

private fun capturePage(
    context: Context,
    repository: DocPdfRepository,
    imageCapture: ImageCapture,
    executor: Executor,
    onPageCaptured: (CapturedDocPage) -> Unit,
    onError: (String) -> Unit,
) {
    val outputFile = repository.createCaptureFile()
    val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()

    imageCapture.takePicture(
        outputOptions,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                onPageCaptured(repository.wrapCapturedFile(outputFile))
            }

            override fun onError(exception: ImageCaptureException) {
                val message = exception.message ?: "Capture failed"
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                onError(message)
            }
        },
    )
}
