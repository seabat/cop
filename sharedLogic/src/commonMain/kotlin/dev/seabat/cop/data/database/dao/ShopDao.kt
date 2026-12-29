package dev.seabat.cop.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import dev.seabat.cop.data.database.entity.ShopEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopDao {
    @Insert
    suspend fun insert(shop: ShopEntity): Long

    @Update
    suspend fun update(shop: ShopEntity): Int

    @Query("DELETE FROM shops WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM shops WHERE id = :id")
    suspend fun findById(id: Long): ShopEntity?

    @Query("SELECT * FROM shops WHERE id = :id")
    fun observeById(id: Long): Flow<ShopEntity?>

    @Query("SELECT * FROM shops ORDER BY name COLLATE NOCASE, id")
    fun observeAll(): Flow<List<ShopEntity>>
}
