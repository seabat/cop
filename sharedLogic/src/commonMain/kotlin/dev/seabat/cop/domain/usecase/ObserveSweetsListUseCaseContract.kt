package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import kotlinx.coroutines.flow.Flow

interface ObserveSweetsListUseCaseContract {
    /** スイーツの一覧を、新しく登録した順に流す */
    operator fun invoke(): Flow<RunStatus<List<Sweets>>>
}
