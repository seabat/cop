package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ImageRepositoryContract
import dev.seabat.cop.data.repository.ShopRepositoryContract
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class SaveShopUseCase(
    private val shopRepository: ShopRepositoryContract,
    private val imageRepository: ImageRepositoryContract
) : SaveShopUseCaseContract {
    override suspend operator fun invoke(shop: Shop, imageChange: ImageChange): RunStatus<Long> {
        if (shop.name.isBlank()) return RunStatus.Error("店名を入力してください")
        // 途中で画面を閉じても、画像だけが残る・記録だけが変わる状態にしない
        return withContext(NonCancellable) { save(shop, imageChange) }
    }

    private suspend fun save(shop: Shop, imageChange: ImageChange): RunStatus<Long> =
        try {
            val oldFileName = shopRepository.findImageFileName(shop.id)
            val shopId =
                imageRepository.saveWithImage(oldFileName, imageChange) { fileName ->
                    shopRepository.save(shop, fileName)
                }
            RunStatus.Success(shopId)
        } catch (e: Exception) {
            logd(message = "お店を保存できませんでした: ${e.message}")
            RunStatus.Error("お店を保存できませんでした")
        }
}
