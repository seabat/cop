package dev.seabat.cop.ui.screens.report.detail

import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.StateFlow

interface ReportDetailViewModelContract {
    val report: StateFlow<RunStatus<Report>>
    val deleteStatus: StateFlow<RunStatus<Unit>>

    fun delete()

    /** 削除の失敗を知らせ終えたら、元の状態に戻す */
    fun clearDeleteError()
}
