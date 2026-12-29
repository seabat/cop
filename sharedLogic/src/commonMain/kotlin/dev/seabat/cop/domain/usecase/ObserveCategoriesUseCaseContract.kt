package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.Flow

interface ObserveCategoriesUseCaseContract {
    /** 種類の一覧を登録順に流す。「その他」は最後 */
    operator fun invoke(): Flow<RunStatus<List<Category>>>
}
