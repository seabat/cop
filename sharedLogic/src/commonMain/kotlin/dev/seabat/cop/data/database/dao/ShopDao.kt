package dev.seabat.cop.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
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

    /** お店につながっているスイーツから、お店を外す。店名は最新のものを残す */
    @Query(
        "UPDATE sweets SET shopName = COALESCE((SELECT name FROM shops WHERE id = :shopId), shopName), shopId = NULL " +
            "WHERE shopId = :shopId"
    )
    suspend fun detachSweets(shopId: Long)

    /** お店につながっているレポートから、お店を外す。店名は最新のものを残す */
    @Query(
        "UPDATE reports SET shopName = COALESCE((SELECT name FROM shops WHERE id = :shopId), shopName), shopId = NULL " +
            "WHERE shopId = :shopId"
    )
    suspend fun detachReports(shopId: Long)

    /** お店につながっている予約から、お店を外す。店名は最新のものを残す */
    @Query(
        "UPDATE reservations SET shopName = COALESCE((SELECT name FROM shops WHERE id = :shopId), shopName), " +
            "shopId = NULL WHERE shopId = :shopId"
    )
    suspend fun detachReservations(shopId: Long)

    /** お店を削除する。そのお店のスイーツ・レポート・予約は、店名を残してお店だけを外す */
    @Transaction
    suspend fun delete(id: Long) {
        detachSweets(id)
        detachReports(id)
        detachReservations(id)
        deleteById(id)
    }

    @Query("SELECT * FROM shops WHERE name = :name ORDER BY id LIMIT 1")
    suspend fun findByName(name: String): ShopEntity?

    @Query("SELECT * FROM shops WHERE id = :id")
    suspend fun findById(id: Long): ShopEntity?

    @Query("SELECT * FROM shops WHERE id = :id")
    fun observeById(id: Long): Flow<ShopEntity?>

    @Query("SELECT * FROM shops ORDER BY name COLLATE NOCASE, id")
    fun observeAll(): Flow<List<ShopEntity>>
}
