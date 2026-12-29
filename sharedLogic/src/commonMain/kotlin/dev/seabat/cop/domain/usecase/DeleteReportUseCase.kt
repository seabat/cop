package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ImageRepositoryContract
import dev.seabat.cop.data.repository.ReportRepositoryContract
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class DeleteReportUseCase(
    private val reportRepository: ReportRepositoryContract,
    private val imageRepository: ImageRepositoryContract
) : DeleteReportUseCaseContract {
    override suspend operator fun invoke(reportId: Long): RunStatus<Unit> =
        withContext(NonCancellable) {
            try {
                val fileName = reportRepository.findImageFileName(reportId)
                reportRepository.delete(reportId)
                fileName?.let { imageRepository.deleteQuietly(it) }
                RunStatus.Success(Unit)
            } catch (e: Exception) {
                logd(message = "レポートを削除できませんでした: ${e.message}")
                RunStatus.Error("レポートを削除できませんでした")
            }
        }
}
