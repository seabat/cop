package dev.seabat.cop.data.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

class AndroidDatabaseFactory(
    private val context: Context
) : DatabaseFactoryContract {
    override fun getBuilder(): RoomDatabase.Builder<CopDatabase> =
        Room.databaseBuilder<CopDatabase>(
            context = context.applicationContext,
            name = context.getDatabasePath(DATABASE_FILE_NAME).absolutePath
        )
}
