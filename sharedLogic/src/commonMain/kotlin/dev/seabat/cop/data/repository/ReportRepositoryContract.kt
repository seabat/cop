package dev.seabat.cop.data.repository

import dev.seabat.cop.domain.model.Report
import kotlinx.coroutines.flow.Flow

interface ReportRepositoryContract {
    /** レポートの一覧を、食べた日時の新しい順に流す */
    fun observeReports(): Flow<List<Report>>

    /** 該当するレポートがなければ null を流す */
    fun observeReport(id: Long): Flow<Report?>

    /** 保存している画像のファイル名を返す。画像がないか、レポートがなければ null */
    suspend fun findImageFileName(id: Long): String?

    /**
     * レポートを登録・更新する。[Report.id] が 0 なら登録する
     *
     * @param reservationId レポートの元になった予約。保存と一緒に削除する。なければ null
     * @return レポートの ID
     */
    suspend fun save(report: Report, imageFileName: String?, reservationId: Long?): Long

    suspend fun delete(id: Long)
}
