package dev.seabat.cop.data.database

import androidx.room.RoomDatabase

interface DatabaseFactoryContract {
    fun getBuilder(): RoomDatabase.Builder<CopDatabase>
}
