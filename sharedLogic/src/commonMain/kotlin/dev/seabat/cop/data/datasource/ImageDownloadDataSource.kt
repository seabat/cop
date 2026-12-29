package dev.seabat.cop.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.utils.io.readRemaining
import kotlinx.io.readByteArray

class ImageDownloadDataSource(
    private val httpClient: HttpClient
) : ImageDownloadDataSourceContract {
    override suspend fun download(url: String): ByteArray =
        httpClient.prepareGet(url).execute { response ->
            if (!response.status.isSuccess()) {
                throw ImageDownloadException("画像を取得できませんでした（${response.status.value}）")
            }
            // 画像の URL ではなく、画像が載っているページの URL を入れた場合に気づけるようにする
            if (response.contentType()?.match(ContentType.Text.Any) == true) {
                throw ImageDownloadException("画像の URL ではありません")
            }
            // 1バイト多く読み、上限を超えたかを確かめる
            val bytes = response.bodyAsChannel().readRemaining(MAX_DOWNLOAD_BYTES + 1).readByteArray()
            if (bytes.size > MAX_DOWNLOAD_BYTES) {
                throw ImageDownloadException("画像が大きすぎます")
            }
            bytes
        }

    companion object {
        const val MAX_DOWNLOAD_BYTES = 20L * 1024 * 1024
    }
}
