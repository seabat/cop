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
                fileName?.let { deleteImage(it) }
                RunStatus.Success(Unit)
            } catch (e: Exception) {
                logd(message = "お店を削除できませんでした: ${e.message}")
                RunStatus.Error("お店を削除できませんでした")
            }
        }

    /** 画像を消せなくても、お店は削除済みのため成功として扱う */
    private suspend fun deleteImage(fileName: String) {
        try {
            imageRepository.delete(fileName)
        } catch (e: Exception) {
            logd(message = "画像を削除できませんでした: ${e.message}")
        }
    }
}
