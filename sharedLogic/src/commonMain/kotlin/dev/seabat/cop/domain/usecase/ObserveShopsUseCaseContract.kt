package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import kotlinx.coroutines.flow.Flow

interface ObserveShopsUseCaseContract {
    /** お店の一覧を店名順に流す */
    operator fun invoke(): Flow<RunStatus<List<Shop>>>
}
