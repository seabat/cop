package dev.seabat.cop.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import dev.seabat.cop.data.database.entity.ReservationEntity
import dev.seabat.cop.data.database.entity.ReservationWithNames
import kotlinx.coroutines.flow.Flow

private const val SELECT_WITH_NAMES =
    "SELECT reservations.*, shops.name AS currentShopName, sweets.name AS currentSweetsName FROM reservations " +
        "LEFT JOIN shops ON shops.id = reservations.shopId " +
        "LEFT JOIN sweets ON sweets.id = reservations.sweetsId"

@Dao
interface ReservationDao {
    @Insert
    suspend fun insert(reservation: ReservationEntity): Long

    @Update
    suspend fun update(reservation: ReservationEntity): Int

    /** 登録・更新する。[ReservationEntity.id] が 0 なら登録する */
    suspend fun save(reservation: ReservationEntity): Long {
        if (reservation.id == 0L) return insert(reservation)
        check(update(reservation) == 1) { "更新する予約がありません" }
        return reservation.id
    }

    @Query("DELETE FROM reservations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM reservations WHERE id = :id")
    suspend fun findById(id: Long): ReservationEntity?

    @Query("$SELECT_WITH_NAMES WHERE reservations.id = :id")
    fun observeById(id: Long): Flow<ReservationWithNames?>

    /** 日時の早い順に流す */
    @Query("$SELECT_WITH_NAMES ORDER BY reservations.dateTime, reservations.id")
    fun observeAll(): Flow<List<ReservationWithNames>>
}
