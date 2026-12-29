package dev.seabat.cop.data.repository

import dev.seabat.cop.data.datasource.ImageDownloadDataSource
import dev.seabat.cop.data.datasource.ImageDownloadException
import dev.seabat.cop.data.datasource.ImageProcessorDataSourceContract
import dev.seabat.cop.fake.FakeImageStorageDataSource
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class ImageRepositoryTest {
    private val storage = FakeImageStorageDataSource()

    private fun repository(
        body: ByteArray = byteArrayOf(1, 2, 3),
        status: HttpStatusCode = HttpStatusCode.OK,
        contentType: String = "image/jpeg"
    ) = ImageRepository(
        storage,
        object : ImageProcessorDataSourceContract {
            override suspend fun toJpeg(imageBytes: ByteArray) = imageBytes
        },
        ImageDownloadDataSource(
            HttpClient(MockEngine { respond(body, status, headersOf(HttpHeaders.ContentType, contentType)) })
        )
    )

    @Test
    fun 画像をダウンロードできる() = runTest {
        assertContentEquals(byteArrayOf(1, 2, 3), repository().download("https://example.com/a.jpg"))
    }

    @Test
    fun エラー応答とWebページは失敗にする() = runTest {
        assertFailsWith<ImageDownloadException> {
            repository(status = HttpStatusCode.NotFound).download("https://example.com/a.jpg")
        }
        val e = assertFailsWith<ImageDownloadException> {
            repository(contentType = "text/html; charset=UTF-8").download("https://example.com/")
        }
        assertEquals("画像の URL ではありません", e.message)
    }

    @Test
    fun 大きすぎる画像は失敗にする() = runTest {
        val tooLarge = ByteArray(ImageDownloadDataSource.MAX_DOWNLOAD_BYTES.toInt() + 1)
        val e = assertFailsWith<ImageDownloadException> { repository(tooLarge).download("https://example.com/a.jpg") }
        assertEquals("画像が大きすぎます", e.message)
    }

    @Test
    fun 保存のたびに違うファイル名になる() = runTest {
        val first = repository().save(byteArrayOf(1))
        val second = repository().save(byteArrayOf(1))
        assertNotEquals(first, second)

        repository().delete(first)
        assertEquals(setOf(second), storage.files.keys)
    }
}
