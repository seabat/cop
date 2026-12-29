package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.Flow

interface ObserveReportsUseCaseContract {
    /** レポートの一覧を、食べた日時の新しい順に流す */
    operator fun invoke(): Flow<RunStatus<List<Report>>>
}
