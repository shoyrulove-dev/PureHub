package com.purehub.app.feature

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import androidx.test.core.app.ApplicationProvider
import com.purehub.app.feature.docpdf.DocPdfRepository
import com.purehub.app.feature.docpdf.PdfPageException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File

class DocumentPdfInstrumentedTest {
    @Test
    fun exportsAndOpensFiveAndFifteenPageDocuments() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = DocPdfRepository(context)
        val source = File(context.cacheDir, "beta67-document-test.jpg")
        val bitmap = Bitmap.createBitmap(1080, 1600, Bitmap.Config.ARGB_8888)
        try {
            bitmap.eraseColor(Color.WHITE)
            source.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)) }
        } finally {
            bitmap.recycle()
        }
        try {
            for (pageCount in listOf(5, 15)) {
                val pages = (1..pageCount).reversed().map { number ->
                    repository.wrapCapturedFile(source, "Trang $number — tiếng Việt")
                }
                val progress = mutableListOf<Int>()
                val pdf = repository.exportPdf(pages, "beta67-test-$pageCount") { progress.add(it) }
                assertEquals((1..pageCount).toList(), progress)
                val descriptor = checkNotNull(context.contentResolver.openFileDescriptor(pdf.uri, "r"))
                PdfRenderer(descriptor).use { renderer ->
                    assertEquals(pageCount, renderer.pageCount)
                    for (index in 0 until pageCount) {
                        renderer.openPage(index).use { page -> assertEquals(1240, page.width) }
                    }
                }
                val brokenPages = pages.toMutableList().apply {
                    this[2] = this[2].copy(file = File(source.parentFile, "missing-beta67-test.jpg"))
                }
                val failed = assertThrows(PdfPageException::class.java) {
                    repository.exportPdf(brokenPages, "beta67-corrupt-$pageCount")
                }
                assertEquals(3, failed.pageNumber)
            }
        } finally {
            source.delete()
        }
    }
}
