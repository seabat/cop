package dev.seabat.cop.data.datasource

import android.content.Context
import java.io.File

class AndroidImageStorageDataSource(
    context: Context
) : ImageStorageDataSourceContract {
    private val directory = File(context.filesDir, "images")

    override suspend fun write(fileName: String, imageBytes: ByteArray) {
        directory.mkdirs()
        File(directory, fileName).writeBytes(imageBytes)
    }

    override suspend fun delete(fileName: String) {
        File(directory, fileName).delete()
    }

    override fun pathOf(fileName: String): String = File(directory, fileName).absolutePath
}
