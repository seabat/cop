package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.RunStatus

interface DeleteShopUseCaseContract {
    /** お店と、その画像を削除する */
    suspend operator fun invoke(shopId: Long): RunStatus<Unit>
}
