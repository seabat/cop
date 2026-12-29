package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.Flow

interface ObserveReportUseCaseContract {
    /** レポートを1件流す。該当するレポートがなければ [RunStatus.Error] を流す */
    operator fun invoke(reportId: Long): Flow<RunStatus<Report>>
}
