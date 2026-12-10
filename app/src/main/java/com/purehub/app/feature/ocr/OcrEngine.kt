package com.purehub.app.feature.ocr

import android.graphics.Bitmap
import java.io.Closeable

enum class OcrScript { LATIN, ENGLISH, VIETNAMESE, SPANISH, CHINESE }

interface OcrEngine : Closeable {
    fun recognize(bitmap: Bitmap, onResult: (Result<String>) -> Unit)
}
