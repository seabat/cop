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
    "SELECT sweets.*, shops.name AS currentShopName, categories.name AS categoryName, " +
        "(SELECT AVG(reports.rating) FROM reports WHERE reports.sweetsId = sweets.id) AS averageRating FROM sweets " +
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

    /** スイーツにつながっているレポートから、スイーツを外す。スイーツ名は最新のものを残す */
    @Query(
        "UPDATE reports SET sweetsName = COALESCE((SELECT name FROM sweets WHERE id = :sweetsId), sweetsName), " +
            "sweetsId = NULL WHERE sweetsId = :sweetsId"
    )
    suspend fun detachReports(sweetsId: Long)

    /** スイーツにつながっている予約から、スイーツを外す。スイーツ名は最新のものを残す */
    @Query(
        "UPDATE reservations SET sweetsName = COALESCE((SELECT name FROM sweets WHERE id = :sweetsId), sweetsName), " +
            "sweetsId = NULL WHERE sweetsId = :sweetsId"
    )
    suspend fun detachReservations(sweetsId: Long)

    /** スイーツを削除する。そのスイーツのレポートと予約は、スイーツ名を残してスイーツだけを外す */
    @Transaction
    suspend fun delete(id: Long) {
        detachReports(id)
        detachReservations(id)
        deleteById(id)
    }

    /** 同じお店の、同じ名前のスイーツを探す。[shopId] が null なら、お店につながっていないものを店名で探す */
    @Query(
        "SELECT * FROM sweets WHERE name = :name AND shopId IS :shopId AND (shopId IS NOT NULL OR shopName = :shopName) " +
            "ORDER BY id LIMIT 1"
    )
    suspend fun findByName(name: String, shopId: Long?, shopName: String): SweetsEntity?

    @Query("SELECT * FROM sweets WHERE id = :id")
    suspend fun findById(id: Long): SweetsEntity?

    @Query("$SELECT_WITH_NAMES WHERE sweets.id = :id")
    fun observeById(id: Long): Flow<SweetsWithNames?>

    /** 新しく登録した順に流す */
    @Query("$SELECT_WITH_NAMES ORDER BY sweets.id DESC")
    fun observeAll(): Flow<List<SweetsWithNames>>
}
