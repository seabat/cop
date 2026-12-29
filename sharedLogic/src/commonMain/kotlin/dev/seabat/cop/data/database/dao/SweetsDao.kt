package dev.seabat.cop.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.seabat.cop.data.database.entity.ShopEntity
import dev.seabat.cop.data.database.entity.SweetsEntity
import dev.seabat.cop.data.database.entity.SweetsWithNames
import kotlinx.coroutines.flow.Flow

private const val SELECT_WITH_NAMES =
    "SELECT sweets.*, shops.name AS currentShopName, categories.name AS categoryName FROM sweets " +
        "LEFT JOIN shops ON shops.id = sweets.shopId " +
        "LEFT JOIN categories ON categories.id = sweets.categoryId"

@Dao
interface SweetsDao {
    @Insert
    suspend fun insert(sweets: SweetsEntity): Long

    @Update
    suspend fun update(sweets: SweetsEntity): Int

    @Insert
    suspend fun insertShop(shop: ShopEntity): Long

    /** 登録・更新する。[SweetsEntity.id] が 0 なら登録する */
    suspend fun save(sweets: SweetsEntity): Long {
        if (sweets.id == 0L) return insert(sweets)
        check(update(sweets) == 1) { "更新するスイーツがありません" }
        return sweets.id
    }

    /** お店を登録し、そのお店につないで保存する。片方だけが残らないよう、まとめて行う */
    @Transaction
    suspend fun saveWithNewShop(sweets: SweetsEntity, shop: ShopEntity): Long = save(sweets.copy(shopId = insertShop(shop)))

    @Query("UPDATE sweets SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM sweets WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM sweets WHERE id = :id")
    suspend fun findById(id: Long): SweetsEntity?

    @Query("$SELECT_WITH_NAMES WHERE sweets.id = :id")
    fun observeById(id: Long): Flow<SweetsWithNames?>

    /** 新しく登録した順に流す */
    @Query("$SELECT_WITH_NAMES ORDER BY sweets.id DESC")
    fun observeAll(): Flow<List<SweetsWithNames>>
}
