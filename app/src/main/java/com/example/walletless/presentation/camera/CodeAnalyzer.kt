package com.example.walletless.presentation.camera

import android.graphics.ImageFormat
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer

class CodeAnalyzer(
    private val onScanned: (String, String) -> Unit,
) : ImageAnalysis.Analyzer {

    private val supportedImageFormats = listOf(ImageFormat.YUV_420_888)

    private val scope = CoroutineScope(Dispatchers.Default)

    override fun analyze(image: ImageProxy) {
        if (image.format in supportedImageFormats) {
            val bytes = image.planes.first().buffer.toByteArray()
            val source = PlanarYUVLuminanceSource(
                bytes,
                image.width,
                image.height,
                0,
                0,
                image.width,
                image.height,
                false
            )
            val binaryBmp = BinaryBitmap(HybridBinarizer(source))
            scope.launch {
                try {
                    val result = MultiFormatReader().apply {
                        setHints(
                            mapOf(
                                DecodeHintType.POSSIBLE_FORMATS to arrayListOf(
                                    BarcodeFormat.CODE_128,
                                    BarcodeFormat.CODE_39,
                                    BarcodeFormat.CODE_93,
                                    BarcodeFormat.PDF_417,
                                    BarcodeFormat.DATA_MATRIX,
                                    BarcodeFormat.ITF,
                                    BarcodeFormat.AZTEC,
                                    BarcodeFormat.EAN_13,
                                    BarcodeFormat.EAN_8
                                )
                            )
                        )
                    }.decode(binaryBmp)
                    withContext(Dispatchers.Main) {
                        onScanned(result.text, result.barcodeFormat.name)
                        image.close()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    image.close()
                }
            }
        }
    }

    private fun ByteBuffer.toByteArray(): ByteArray {
        rewind()
        return ByteArray(remaining()).also {
            get(it)
        }
    }
}
