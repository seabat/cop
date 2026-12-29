package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.RunStatus

interface DeleteCategoryUseCaseContract {
    /** 種類を削除する。使っていたスイーツは「その他」に移る。「その他」は削除できない */
    suspend operator fun invoke(categoryId: Long): RunStatus<Unit>
}
