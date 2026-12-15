package com.purehub.app.feature.docpdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CapturedDocPage(
    val uri: Uri,
    val file: File,
    val recognizedText: String = "",
)

data class ExportedPdf(
    val uri: Uri,
    val file: File,
)

class PdfPageException(val pageNumber: Int) : java.io.IOException()

data class CropAdjustments(
    val left: Float = 0f,
    val top: Float = 0f,
    val right: Float = 0f,
    val bottom: Float = 0f,
)

data class AutoCropResult(
    val page: CapturedDocPage,
    val confidence: Float,
    val applied: Boolean,
)

class DocPdfRepository(
    private val context: Context,
) {
    private val timestampFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)

    fun createCaptureFile(): File {
        val directory = File(context.cacheDir, "doc_captures").apply { mkdirs() }
        return File(directory, "capture_${timestampFormat.format(Date())}.jpg")
    }

    fun wrapCapturedFile(file: File, recognizedText: String = ""): CapturedDocPage {
        return CapturedDocPage(
            uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            ),
            file = file,
            recognizedText = recognizedText,
        )
    }

    fun importImage(uri: Uri, index: Int): CapturedDocPage {
        val bitmap = context.contentResolver.openInputStream(uri)?.use(BitmapFactory::decodeStream)
            ?: error("The selected image could not be decoded")
        val directory = File(context.cacheDir, "doc_imports").apply { mkdirs() }
        val file = File(directory, "import_${timestampFormat.format(Date())}_$index.jpg")
        try {
            FileOutputStream(file).use { output ->
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, 94, output)) { "Image import failed" }
            }
        } finally {
            bitmap.recycle()
        }
        return wrapCapturedFile(file)
    }

    fun stageOcrPages(pages: List<Pair<Bitmap, String>>): List<CapturedDocPage> {
        val directory = File(context.cacheDir, "doc_ocr_session").apply {
            deleteRecursively()
            mkdirs()
        }
        return pages.mapIndexed { index, (bitmap, text) ->
            val file = File(directory, "ocr_${index + 1}.jpg")
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 94, it) }
            File(directory, "ocr_${index + 1}.txt").writeText(text, Charsets.UTF_8)
            wrapCapturedFile(file, text)
        }
    }

    fun loadStagedOcrPages(): List<CapturedDocPage> {
        val directory = File(context.cacheDir, "doc_ocr_session")
        return directory.listFiles { file -> file.extension.equals("jpg", true) }
            ?.sortedBy { it.nameWithoutExtension.substringAfter("ocr_").toIntOrNull() ?: Int.MAX_VALUE }
            ?.map { file ->
                val text = File(file.parentFile, "${file.nameWithoutExtension}.txt")
                    .takeIf(File::exists)?.readText(Charsets.UTF_8).orEmpty()
                wrapCapturedFile(file, text)
            }.orEmpty()
    }

    fun enhancePage(page: CapturedDocPage, crop: CropAdjustments): CapturedDocPage {
        val original = BitmapFactory.decodeFile(page.file.absolutePath) ?: return page
        val rotated = autoRotateIfLandscape(original)
        val trimmed = cropBitmap(rotated, crop)
        val enhanced = enhanceBitmap(trimmed)

        FileOutputStream(page.file).use { stream ->
            enhanced.compress(Bitmap.CompressFormat.JPEG, 92, stream)
        }

        if (rotated !== original) rotated.recycle()
        if (trimmed !== rotated) trimmed.recycle()
        enhanced.recycle()
        original.recycle()
        return wrapCapturedFile(page.file, page.recognizedText)
    }

    fun autoCropAndEnhancePage(page: CapturedDocPage): AutoCropResult {
        val original = BitmapFactory.decodeFile(page.file.absolutePath)
            ?: return AutoCropResult(page, 0f, false)
        return try {
            val frame = DocumentEdgeDetector.detect(original)
            if (frame.confidence <= 0f) {
                AutoCropResult(page, 0f, false)
            } else {
                val updated = enhancePage(page, frame.crop)
                AutoCropResult(updated, frame.confidence, true)
            }
        } finally {
            original.recycle()
        }
    }

    fun exportPdf(
        pages: List<CapturedDocPage>,
        title: String,
        onPage: (Int) -> Unit = {},
    ): ExportedPdf {
        val outputDirectory = File(
            context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOCUMENTS),
            "PureHub",
        ).apply { mkdirs() }
        val outputFile = File(
            outputDirectory,
            "${sanitizeFileName(title)}_${timestampFormat.format(Date())}.pdf",
        )

        require(pages.isNotEmpty())
        val document = PdfDocument()
        try {
            pages.forEachIndexed { index, page ->
                onPage(index + 1)
                val bitmap = BitmapFactory.decodeFile(page.file.absolutePath) ?: throw PdfPageException(index + 1)
                try {
                    val info = PdfDocument.PageInfo.Builder(1240, 1754, index + 1).create()
                    val pdfPage = document.startPage(info)
                    try {
                        drawBitmapCentered(pdfPage.canvas, bitmap, info.pageWidth, info.pageHeight)
                        if (page.recognizedText.isNotBlank()) {
                            drawSearchableTextLayer(pdfPage.canvas, page.recognizedText)
                        }
                    } finally {
                        document.finishPage(pdfPage)
                    }
                } finally {
                    bitmap.recycle()
                }
            }

            val temporaryFile = File.createTempFile("purehub_", ".tmp", outputDirectory)
            try {
                FileOutputStream(temporaryFile).use(document::writeTo)
                check(temporaryFile.renameTo(outputFile)) { "Could not save PDF" }
            } finally {
                temporaryFile.delete()
            }
        } finally {
            document.close()
        }

        return ExportedPdf(
            uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outputFile,
            ),
            file = outputFile,
        )
    }

    private fun drawSearchableTextLayer(canvas: Canvas, text: String) {
        // Keep a nearly transparent text layer in the PDF so viewers can search/copy OCR output.
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            alpha = 2
            textSize = 10f
        }
        text.lines().flatMap { it.chunked(110) }.take(120).forEachIndexed { index, line ->
            canvas.drawText(line, 28f, 30f + index * 12f, paint)
        }
    }

    private fun drawBitmapCentered(
        canvas: Canvas,
        bitmap: Bitmap,
        width: Int,
        height: Int,
    ) {
        canvas.drawColor(Color.WHITE)

        val safeBitmap = autoRotateIfLandscape(bitmap)
        val scale = minOf(
            width.toFloat() / safeBitmap.width.toFloat(),
            height.toFloat() / safeBitmap.height.toFloat(),
        ) * 0.92f
        val destinationWidth = safeBitmap.width * scale
        val destinationHeight = safeBitmap.height * scale
        val left = (width - destinationWidth) / 2f
        val top = (height - destinationHeight) / 2f

        canvas.drawBitmap(
            safeBitmap,
            null,
            android.graphics.RectF(left, top, left + destinationWidth, top + destinationHeight),
            Paint(Paint.ANTI_ALIAS_FLAG),
        )

        if (safeBitmap !== bitmap) {
            safeBitmap.recycle()
        }
    }

    private fun autoRotateIfLandscape(bitmap: Bitmap): Bitmap {
        if (bitmap.height >= bitmap.width) return bitmap
        val matrix = Matrix().apply { postRotate(90f) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun sanitizeFileName(input: String): String {
        return input.trim()
            .ifBlank { "purehub_doc" }
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .lowercase(Locale.US)
    }

    private fun cropBitmap(bitmap: Bitmap, crop: CropAdjustments): Bitmap {
        val safeLeft = crop.left.coerceIn(0f, 0.3f)
        val safeTop = crop.top.coerceIn(0f, 0.3f)
        val safeRight = crop.right.coerceIn(0f, 0.3f)
        val safeBottom = crop.bottom.coerceIn(0f, 0.3f)
        if (safeLeft + safeRight >= 0.9f || safeTop + safeBottom >= 0.9f) return bitmap
        if (safeLeft == 0f && safeTop == 0f && safeRight == 0f && safeBottom == 0f) return bitmap
        val leftPx = (bitmap.width * safeLeft).toInt()
        val topPx = (bitmap.height * safeTop).toInt()
        val rightPx = (bitmap.width * safeRight).toInt()
        val bottomPx = (bitmap.height * safeBottom).toInt()
        val croppedWidth = (bitmap.width - leftPx - rightPx).coerceAtLeast(1)
        val croppedHeight = (bitmap.height - topPx - bottomPx).coerceAtLeast(1)
        return Bitmap.createBitmap(bitmap, leftPx, topPx, croppedWidth, croppedHeight)
    }

    private fun enhanceBitmap(bitmap: Bitmap): Bitmap {
        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        for (index in pixels.indices) {
            val pixel = pixels[index]
            val gray = (Color.red(pixel) + Color.green(pixel) + Color.blue(pixel)) / 3f
            val contrasted = if (gray > 150f) 255 else (gray * 0.72f).toInt().coerceIn(0, 255)
            pixels[index] = Color.rgb(contrasted, contrasted, contrasted)
        }
        result.setPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        return result
    }
}
