package dev.seabat.cop.data.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.seabat.cop.data.database.dao.CategoryDao
import dev.seabat.cop.data.database.dao.ReportDao
import dev.seabat.cop.data.database.dao.ReservationDao
import dev.seabat.cop.data.database.dao.ShopDao
import dev.seabat.cop.data.database.dao.SweetsDao
import dev.seabat.cop.data.database.entity.CategoryEntity
import dev.seabat.cop.data.database.entity.ReportEntity
import dev.seabat.cop.data.database.entity.ReservationEntity
import dev.seabat.cop.data.database.entity.ShopEntity
import dev.seabat.cop.data.database.entity.SweetsEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

const val DATABASE_FILE_NAME = "cop.db"

@Database(
    entities = [
        CategoryEntity::class,
        ShopEntity::class,
        SweetsEntity::class,
        ReportEntity::class,
        ReservationEntity::class
    ],
    version = 6,
    exportSchema = false
)
@ConstructedBy(CopDatabaseConstructor::class)
abstract class CopDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao

    abstract fun shopDao(): ShopDao

    abstract fun sweetsDao(): SweetsDao

    abstract fun reportDao(): ReportDao

    abstract fun reservationDao(): ReservationDao
}

@Suppress("KotlinNoActualForExpect")
expect object CopDatabaseConstructor : RoomDatabaseConstructor<CopDatabase> {
    override fun initialize(): CopDatabase
}

fun createCopDatabase(factory: DatabaseFactoryContract): CopDatabase =
    factory
        .getBuilder()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .addCallback(InitialCategoryCallback())
        // ストア公開までは DB の作り直しを許す。公開時に削除し、以後はマイグレーションを書く
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
