package dev.seabat.cop.data.datasource

/** URL から画像をダウンロードする */
interface ImageDownloadDataSourceContract {
    /** @throws ImageDownloadException 画像を取得できなかったとき */
    suspend fun download(url: String): ByteArray
}

class ImageDownloadException(
    message: String
) : Exception(message)
