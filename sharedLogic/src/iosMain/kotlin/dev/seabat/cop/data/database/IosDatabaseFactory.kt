package dev.seabat.cop.data.database

import androidx.room.Room
import androidx.room.RoomDatabase
import dev.seabat.cop.data.util.documentDirectory

class IosDatabaseFactory : DatabaseFactoryContract {
    override fun getBuilder(): RoomDatabase.Builder<CopDatabase> =
        Room.databaseBuilder<CopDatabase>(name = "${documentDirectory()}/$DATABASE_FILE_NAME")
}
