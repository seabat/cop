package dev.seabat.cop.ui.screens.report.list

import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.StateFlow

interface ReportListViewModelContract {
    /** レポートの一覧。食べた日時の新しい順 */
    val reports: StateFlow<RunStatus<List<Report>>>
}
