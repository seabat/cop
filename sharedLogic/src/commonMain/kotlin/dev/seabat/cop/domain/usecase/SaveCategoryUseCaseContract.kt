package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus

interface SaveCategoryUseCaseContract {
    /** 種類を追加する・名前を変える。同じ名前の種類があれば失敗する */
    suspend operator fun invoke(category: Category): RunStatus<Unit>
}
