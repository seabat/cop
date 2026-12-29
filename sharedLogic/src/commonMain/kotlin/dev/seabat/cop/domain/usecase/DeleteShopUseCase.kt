package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ImageRepositoryContract
import dev.seabat.cop.data.repository.ShopRepositoryContract
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class DeleteShopUseCase(
    private val shopRepository: ShopRepositoryContract,
    private val imageRepository: ImageRepositoryContract
) : DeleteShopUseCaseContract {
    override suspend operator fun invoke(shopId: Long): RunStatus<Unit> =
        withContext(NonCancellable) {
            try {
                val fileName = shopRepository.findImageFileName(shopId)
                shopRepository.delete(shopId)
                fileName?.let { imageRepository.deleteQuietly(it) }
                RunStatus.Success(Unit)
            } catch (e: Exception) {
                logd(message = "お店を削除できませんでした: ${e.message}")
                RunStatus.Error("お店を削除できませんでした")
            }
        }
}
