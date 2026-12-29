package dev.seabat.cop.data.datasource

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import dev.seabat.cop.domain.util.logd
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.nio.ByteBuffer

class AndroidImageProcessorDataSource : ImageProcessorDataSourceContract {
    override suspend fun toJpeg(imageBytes: ByteArray): ByteArray? {
        val decoded =
            try {
                // ImageDecoder は EXIF の向きを反映して読み込む
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(ByteBuffer.wrap(imageBytes))) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val longSide = maxOf(info.size.width, info.size.height)
                    if (longSide > MAX_IMAGE_SIDE) {
                        decoder.setTargetSize(
                            (info.size.width * MAX_IMAGE_SIDE / longSide).coerceAtLeast(1),
                            (info.size.height * MAX_IMAGE_SIDE / longSide).coerceAtLeast(1)
                        )
                    }
                }
            } catch (e: IOException) {
                logd(message = "画像を読み込めませんでした: ${e.message}")
                return null
            }

        // JPEG は透過を持てず、透明な部分が黒くなるため、白い背景に重ねる
        val opaque = Bitmap.createBitmap(decoded.width, decoded.height, Bitmap.Config.ARGB_8888)
        Canvas(opaque).apply {
            drawColor(Color.WHITE)
            drawBitmap(decoded, 0f, 0f, null)
        }
        decoded.recycle()

        return ByteArrayOutputStream().use { stream ->
            opaque.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)
            opaque.recycle()
            stream.toByteArray()
        }
    }
}
