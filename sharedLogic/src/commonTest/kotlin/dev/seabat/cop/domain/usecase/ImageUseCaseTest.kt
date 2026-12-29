package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.datasource.ImageDownloadException
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.fake.FakeImageRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ImageUseCaseTest {
    private val images = FakeImageRepository()

    @Test
    fun ダウンロードした画像を変換して返す() = runTest {
        assertContentEquals(byteArrayOf(2), DownloadImageUseCase(images)("https://example.com/a.jpg").data)
    }

    @Test
    fun httpsでないURLは通信せずに失敗する() = runTest {
        images.download = { error("通信してはいけない") }
        val result = DownloadImageUseCase(images)("http://example.com/a.jpg")
        assertEquals("https:// で始まる URL を入力してください", result.message)
    }

    @Test
    fun 取得に失敗した理由を返す() = runTest {
        images.download = { throw ImageDownloadException("画像が大きすぎます") }
        assertEquals("画像が大きすぎます", DownloadImageUseCase(images)("https://example.com/a.jpg").message)
    }

    @Test
    fun 画像として読めなければ失敗する() = runTest {
        images.converted = null
        assertIs<RunStatus.Error<ByteArray>>(DownloadImageUseCase(images)("https://example.com/a.jpg"))
        assertIs<RunStatus.Error<ByteArray>>(ConvertImageUseCase(images)(byteArrayOf(1)))
    }

    @Test
    fun 選んだ画像を変換して返す() = runTest {
        assertContentEquals(byteArrayOf(2), ConvertImageUseCase(images)(byteArrayOf(1)).data)
    }
}
