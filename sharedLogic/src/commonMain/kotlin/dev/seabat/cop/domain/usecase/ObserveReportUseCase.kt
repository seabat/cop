package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ReportRepositoryContract
import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class ObserveReportUseCase(
    private val reportRepository: ReportRepositoryContract
) : ObserveReportUseCaseContract {
    override operator fun invoke(reportId: Long): Flow<RunStatus<Report>> =
        reportRepository
            .observeReport(reportId)
            .map { report -> if (report == null) RunStatus.Error("レポートが見つかりません") else RunStatus.Success(report) }
            .catch { e ->
                logd(message = "レポートを読み込めませんでした: ${e.message}")
                emit(RunStatus.Error("レポートを読み込めませんでした"))
            }
}
