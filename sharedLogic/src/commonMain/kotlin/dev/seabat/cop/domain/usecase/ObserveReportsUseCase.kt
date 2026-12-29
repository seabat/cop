package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ReportRepositoryContract
import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class ObserveReportsUseCase(
    private val reportRepository: ReportRepositoryContract
) : ObserveReportsUseCaseContract {
    override operator fun invoke(): Flow<RunStatus<List<Report>>> =
        reportRepository
            .observeReports()
            .map<List<Report>, RunStatus<List<Report>>> { RunStatus.Success(it) }
            .catch { e ->
                logd(message = "レポートを読み込めませんでした: ${e.message}")
                emit(RunStatus.Error("レポートを読み込めませんでした"))
            }
}
