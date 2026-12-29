package dev.seabat.cop.data.repository

import dev.seabat.cop.data.datasource.ImageDownloadDataSourceContract
import dev.seabat.cop.data.datasource.ImageProcessorDataSourceContract
import dev.seabat.cop.data.datasource.ImageStorageDataSourceContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class ImageRepository(
    private val storageDataSource: ImageStorageDataSourceContract,
    private val processorDataSource: ImageProcessorDataSourceContract,
    private val downloadDataSource: ImageDownloadDataSourceContract
) : ImageRepositoryContract {
    override suspend fun download(url: String): ByteArray =
        withContext(Dispatchers.IO) { downloadDataSource.download(url) }

    override suspend fun convert(imageBytes: ByteArray): ByteArray? =
        withContext(Dispatchers.Default) { processorDataSource.toJpeg(imageBytes) }

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun save(imageBytes: ByteArray): String =
        withContext(Dispatchers.IO) {
            // 同じ名前で上書きすると、表示側のキャッシュに古い画像が残るため、毎回新しい名前にする
            val fileName = "${Uuid.random()}.jpg"
            storageDataSource.write(fileName, imageBytes)
            fileName
        }

    override suspend fun delete(fileName: String) {
        withContext(Dispatchers.IO) { storageDataSource.delete(fileName) }
    }
}
