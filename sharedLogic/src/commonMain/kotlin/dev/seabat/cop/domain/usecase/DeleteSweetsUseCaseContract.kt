package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.RunStatus

interface DeleteSweetsUseCaseContract {
    /** スイーツと、その画像を削除する */
    suspend operator fun invoke(sweetsId: Long): RunStatus<Unit>
}
