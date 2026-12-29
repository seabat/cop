package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.RunStatus

interface DeleteReportUseCaseContract {
    /** レポートと、その画像を削除する */
    suspend operator fun invoke(reportId: Long): RunStatus<Unit>
}
