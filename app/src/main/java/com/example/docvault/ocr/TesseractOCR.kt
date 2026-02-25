package com.example.docvault.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import com.googlecode.tesseract.android.TessBaseAPI
import java.io.File
import java.io.FileOutputStream

class TesseractOCR(private val context: Context) {

    private val tessApi = TessBaseAPI()

    fun init() {
        val dataPath = context.filesDir.absolutePath

        copyTessDataIfNeeded(dataPath)

        tessApi.init(dataPath, "eng")
        tessApi.setPageSegMode(TessBaseAPI.PageSegMode.PSM_AUTO)
    }

    fun extractText(uri: Uri): String {

        val source = ImageDecoder.createSource(context.contentResolver, uri)

        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
            decoder.isMutableRequired = true
        }.copy(Bitmap.Config.ARGB_8888, true)

        val scaled = resizeBitmap(bitmap)

        tessApi.setImage(scaled)
        return tessApi.utF8Text ?: ""
    }

    fun close() {
        tessApi.end()
    }
    fun resizeBitmap(
        bitmap: Bitmap,
        maxDimension: Int = 2000   // sweet spot for OCR
    ): Bitmap {

        val width = bitmap.width
        val height = bitmap.height

        if (width <= maxDimension && height <= maxDimension) {
            return bitmap   // already small enough
        }

        val scale = minOf(
            maxDimension.toFloat() / width,
            maxDimension.toFloat() / height
        )

        val newWidth = (width * scale).toInt()
        val newHeight = (height * scale).toInt()

        return Bitmap.createScaledBitmap(
            bitmap,
            newWidth,
            newHeight,
            true   // bilinear filter (important for OCR)
        )
    }
    private fun copyTessDataIfNeeded(dataPath: String) {
        val tessDir = File("$dataPath/tessdata")
        if (!tessDir.exists()) tessDir.mkdirs()

        val trainedData = File(tessDir, "eng.traineddata")
        if (trainedData.exists()) return

        context.assets.open("tessdata/eng.traineddata").use { input ->
            FileOutputStream(trainedData).use { output ->
                input.copyTo(output)
            }
        }
    }
}
