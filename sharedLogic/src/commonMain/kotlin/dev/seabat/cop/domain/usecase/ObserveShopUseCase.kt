package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ShopRepositoryContract
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class ObserveShopUseCase(
    private val shopRepository: ShopRepositoryContract
) : ObserveShopUseCaseContract {
    override operator fun invoke(shopId: Long): Flow<RunStatus<Shop>> =
        shopRepository
            .observeShop(shopId)
            .map { shop -> if (shop == null) RunStatus.Error("お店が見つかりません") else RunStatus.Success(shop) }
            .catch { e ->
                logd(message = "お店を読み込めませんでした: ${e.message}")
                emit(RunStatus.Error("お店を読み込めませんでした"))
            }
}
