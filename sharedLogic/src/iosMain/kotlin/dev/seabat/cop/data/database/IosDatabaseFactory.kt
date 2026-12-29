package dev.seabat.cop.data.database

import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

class IosDatabaseFactory : DatabaseFactoryContract {
    override fun getBuilder(): RoomDatabase.Builder<CopDatabase> =
        Room.databaseBuilder<CopDatabase>(name = "${documentDirectory()}/$DATABASE_FILE_NAME")

    @OptIn(ExperimentalForeignApi::class)
    private fun documentDirectory(): String {
        val url =
            NSFileManager.defaultManager.URLForDirectory(
                directory = NSDocumentDirectory,
                inDomain = NSUserDomainMask,
                appropriateForURL = null,
                create = false,
                error = null
            )
        return requireNotNull(url?.path)
    }
}
