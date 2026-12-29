package dev.seabat.cop.data.datasource

import dev.seabat.cop.data.util.toByteArray
import dev.seabat.cop.data.util.toNSData
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.test.runTest
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.dataWithContentsOfFile
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat
import platform.UIKit.UIImage
import platform.UIKit.UIImagePNGRepresentation
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@OptIn(ExperimentalForeignApi::class)
class IosImageDataSourceTest {
    @Test
    fun `大きな画像を縦横比を保って縮小しJPEGにする`() =
        runTest {
            val format = UIGraphicsImageRendererFormat.defaultFormat().apply { scale = 1.0 }
            val png =
                UIGraphicsImageRenderer(size = CGSizeMake(3200.0, 1600.0), format = format).imageWithActions { }
            val bytes = assertNotNull(UIImagePNGRepresentation(png)).toByteArray()

            val jpeg = assertNotNull(IosImageProcessorDataSource().toJpeg(bytes))
            assertContentEquals(byteArrayOf(0xFF.toByte(), 0xD8.toByte()), jpeg.copyOf(2))
            val size = assertNotNull(UIImage.imageWithData(jpeg.toNSData())).size.useContents { width to height }
            assertEquals(1600.0 to 800.0, size)
        }

    @Test
    fun `画像でないデータはnullになる`() =
        runTest {
            assertNull(IosImageProcessorDataSource().toJpeg("画像ではない".encodeToByteArray()))
            assertNull(IosImageProcessorDataSource().toJpeg(ByteArray(0)))
        }

    @Test
    fun `画像を保存して削除できる`() =
        runTest {
            val storage = IosImageStorageDataSource()
            storage.write("test.jpg", byteArrayOf(1, 2, 3))
            val path = storage.pathOf("test.jpg")
            assertContentEquals(byteArrayOf(1, 2, 3), NSData.dataWithContentsOfFile(path)?.toByteArray())

            storage.delete("test.jpg")
            assertFalse(NSFileManager.defaultManager.fileExistsAtPath(path))
        }
}
