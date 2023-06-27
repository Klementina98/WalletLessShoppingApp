package com.example.walletless.presentation.camera

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.walletless.domain.ScannedCard
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.aztec.AztecWriter
import com.google.zxing.datamatrix.DataMatrixWriter
import com.google.zxing.oned.CodaBarWriter
import com.google.zxing.oned.Code128Writer
import com.google.zxing.oned.Code39Writer
import com.google.zxing.oned.EAN13Writer
import com.google.zxing.oned.EAN8Writer
import com.google.zxing.oned.ITFWriter
import com.google.zxing.pdf417.PDF417Writer
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*


@Composable
fun CreateQRCode(scannedCard: ScannedCard) {
    Column(
        modifier = Modifier
            .padding(top = 10.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = scannedCard.name,
            style = MaterialTheme.typography.h5,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Image(
            painter = rememberQrBitmapPainter(content = scannedCard.scannedCode, typeOfCode = scannedCard.typeOfCode),
            contentDescription = scannedCard.scannedCode,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        )

        Text(
            text = scannedCard.scannedCode,
            style = MaterialTheme.typography.h6,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}

@Composable
fun rememberQrBitmapPainter(
    content: String,
    typeOfCode: BarcodeType,
    size: Dp = 250.dp,
    padding: Dp = 0.dp,
): BitmapPainter {
    val density = LocalDensity.current
    val sizePx = with(density) { size.roundToPx() }
    val paddingPx = with(density) { padding.roundToPx() }

    var bitmap by remember(content) {
        mutableStateOf<Bitmap?>(null)
    }

    LaunchedEffect(bitmap) {
        if (bitmap != null) return@LaunchedEffect

        launch(Dispatchers.IO) {
            val encodeHints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java)
            encodeHints[EncodeHintType.MARGIN] = paddingPx

            val bitmapMatrix = try {
                val writer = when (typeOfCode) {
                    BarcodeType.QR_CODE -> QRCodeWriter()
                    BarcodeType.CODE_128 -> Code128Writer()
                    BarcodeType.AZTEC -> AztecWriter()
                    BarcodeType.CODE_39 -> Code39Writer()
                    BarcodeType.CODE_93 -> Code39Writer()
                    BarcodeType.EAN8 -> EAN8Writer()
                    BarcodeType.EAN13 -> EAN13Writer()
                    BarcodeType.ITF -> ITFWriter()
                    BarcodeType.DATAMATRIX -> DataMatrixWriter()
                    BarcodeType.PDF_417 -> PDF417Writer()
                    BarcodeType.CODABAR -> CodaBarWriter()

                }
                writer.encode(content, typeOfCode.toZxingBarcodeFormat(), sizePx, sizePx, encodeHints)
            } catch (ex: WriterException) {
                null
            }

            val matrixWidth = bitmapMatrix?.width ?: sizePx
            val matrixHeight = bitmapMatrix?.height ?: sizePx

            val newBitmap = Bitmap.createBitmap(
                matrixWidth,
                matrixHeight,
                Bitmap.Config.ARGB_8888
            )

            for (x in 0 until matrixWidth) {
                for (y in 0 until matrixHeight) {
                    val shouldColorPixel = bitmapMatrix?.get(x, y) ?: false
                    val pixelColor = if (shouldColorPixel) Color.BLACK else Color.WHITE

                    newBitmap.setPixel(x, y, pixelColor)
                }
            }
            bitmap = newBitmap
        }
    }

    return remember(bitmap) {
        val currentBitmap = bitmap ?: Bitmap.createBitmap(
            sizePx, sizePx,
            Bitmap.Config.ARGB_8888
        ).apply { eraseColor(Color.TRANSPARENT) }

        BitmapPainter(currentBitmap.asImageBitmap())
    }
}

enum class BarcodeType {
    QR_CODE,
    CODE_128,
    AZTEC,
    CODE_39,
    CODE_93,
    ITF,
    EAN8,
    EAN13,
    DATAMATRIX,
    PDF_417,
    CODABAR,
}

private fun BarcodeType.toZxingBarcodeFormat(): BarcodeFormat{
    return when(this) {
        BarcodeType.QR_CODE -> BarcodeFormat.QR_CODE
        BarcodeType.CODE_128 -> BarcodeFormat.CODE_128
        BarcodeType.AZTEC -> BarcodeFormat.AZTEC
        BarcodeType.CODE_39 -> BarcodeFormat.CODE_39
        BarcodeType.CODE_93 -> BarcodeFormat.CODE_93
        BarcodeType.ITF -> BarcodeFormat.ITF
        BarcodeType.EAN8 -> BarcodeFormat.EAN_8
        BarcodeType.EAN13 -> BarcodeFormat.EAN_13
        BarcodeType.DATAMATRIX -> BarcodeFormat.DATA_MATRIX
        BarcodeType.PDF_417 -> BarcodeFormat.PDF_417
        BarcodeType.CODABAR -> BarcodeFormat.CODABAR
    }
}