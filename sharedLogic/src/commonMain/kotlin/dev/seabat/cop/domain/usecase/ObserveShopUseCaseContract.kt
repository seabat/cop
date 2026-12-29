package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import kotlinx.coroutines.flow.Flow

interface ObserveShopUseCaseContract {
    /** お店を1件流す。該当するお店がなければ [RunStatus.Error] を流す */
    operator fun invoke(shopId: Long): Flow<RunStatus<Shop>>
}
