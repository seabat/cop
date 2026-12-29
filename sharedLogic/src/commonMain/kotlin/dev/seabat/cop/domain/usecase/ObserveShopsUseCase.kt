package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ShopRepositoryContract
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class ObserveShopsUseCase(
    private val shopRepository: ShopRepositoryContract
) : ObserveShopsUseCaseContract {
    override operator fun invoke(): Flow<RunStatus<List<Shop>>> =
        shopRepository
            .observeShops()
            .map<List<Shop>, RunStatus<List<Shop>>> { RunStatus.Success(it) }
            .catch { e ->
                logd(message = "お店の一覧を読み込めませんでした: ${e.message}")
                emit(RunStatus.Error("お店を読み込めませんでした"))
            }
}
