package dev.seabat.cop.data.datasource

import dev.seabat.cop.data.util.documentDirectory
import dev.seabat.cop.data.util.toNSData
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.writeToFile

@OptIn(ExperimentalForeignApi::class)
class IosImageStorageDataSource : ImageStorageDataSourceContract {
    private val directory = "${documentDirectory()}/images"

    override suspend fun write(fileName: String, imageBytes: ByteArray) {
        NSFileManager.defaultManager.createDirectoryAtPath(
            path = directory,
            withIntermediateDirectories = true,
            attributes = null,
            error = null
        )
        val isWritten = imageBytes.toNSData().writeToFile(pathOf(fileName), atomically = true)
        check(isWritten) { "画像を保存できませんでした" }
    }

    override suspend fun delete(fileName: String) {
        NSFileManager.defaultManager.removeItemAtPath(pathOf(fileName), error = null)
    }

    override fun pathOf(fileName: String): String = "$directory/$fileName"
}
