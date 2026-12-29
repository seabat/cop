package dev.seabat.cop.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import dev.seabat.cop.data.database.entity.ReportEntity
import dev.seabat.cop.data.database.entity.ReportWithNames
import kotlinx.coroutines.flow.Flow

private const val SELECT_WITH_NAMES =
    "SELECT reports.*, shops.name AS currentShopName, sweets.name AS currentSweetsName, " +
        "sweets.imageFileName AS sweetsImageFileName FROM reports " +
        "LEFT JOIN shops ON shops.id = reports.shopId " +
        "LEFT JOIN sweets ON sweets.id = reports.sweetsId"

@Dao
interface ReportDao {
    @Insert
    suspend fun insert(report: ReportEntity): Long

    @Update
    suspend fun update(report: ReportEntity): Int

    /** 登録・更新する。[ReportEntity.id] が 0 なら登録する */
    suspend fun save(report: ReportEntity): Long {
        if (report.id == 0L) return insert(report)
        check(update(report) == 1) { "更新するレポートがありません" }
        return report.id
    }

    @Query("DELETE FROM reports WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM reports WHERE id = :id")
    suspend fun findById(id: Long): ReportEntity?

    @Query("$SELECT_WITH_NAMES WHERE reports.id = :id")
    fun observeById(id: Long): Flow<ReportWithNames?>

    /** 食べた日時の新しい順に流す */
    @Query("$SELECT_WITH_NAMES ORDER BY reports.dateTime DESC, reports.id DESC")
    fun observeAll(): Flow<List<ReportWithNames>>
}
