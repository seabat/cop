package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import kotlinx.coroutines.flow.Flow

interface ObserveSweetsUseCaseContract {
    /** スイーツを1件流す。該当するスイーツがなければ [RunStatus.Error] を流す */
    operator fun invoke(sweetsId: Long): Flow<RunStatus<Sweets>>
}
