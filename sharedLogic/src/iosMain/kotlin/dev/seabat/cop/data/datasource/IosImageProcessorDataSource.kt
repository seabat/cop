package dev.seabat.cop.data.datasource

import dev.seabat.cop.data.util.toByteArray
import dev.seabat.cop.data.util.toNSData
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.UIKit.UIColor
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation

class IosImageProcessorDataSource : ImageProcessorDataSourceContract {
    @OptIn(ExperimentalForeignApi::class)
    override suspend fun toJpeg(imageBytes: ByteArray): ByteArray? {
        val image = UIImage.imageWithData(imageBytes.toNSData()) ?: return null
        val (width, height) = image.size.useContents { width to height }
        if (width <= 0.0 || height <= 0.0) return null

        val ratio = minOf(1.0, MAX_IMAGE_SIDE / maxOf(width, height))
        val targetWidth = maxOf(1.0, width * ratio)
        val targetHeight = maxOf(1.0, height * ratio)
        val format =
            UIGraphicsImageRendererFormat.defaultFormat().apply {
                scale = 1.0
                opaque = true
            }
        val renderer = UIGraphicsImageRenderer(size = CGSizeMake(targetWidth, targetHeight), format = format)
        val rect = CGRectMake(0.0, 0.0, targetWidth, targetHeight)
        // drawInRect は画像の向きを反映して描く。JPEG は透過を持てないため、先に白で塗る
        val resized =
            renderer.imageWithActions { context ->
                UIColor.whiteColor.setFill()
                context?.fillRect(rect)
                image.drawInRect(rect)
            }
        return UIImageJPEGRepresentation(resized, JPEG_QUALITY / 100.0)?.toByteArray()
    }
}
