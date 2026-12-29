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

    private suspend fun save(shop: Shop, imageChange: ImageChange): RunStatus<Long> {
        var newFileName: String? = null
        return try {
            val oldFileName = if (shop.id == 0L) null else shopRepository.findImageFileName(shop.id)
            val fileName =
                when (imageChange) {
                    ImageChange.Keep -> oldFileName
                    ImageChange.Remove -> null
                    is ImageChange.Replace -> imageRepository.save(imageChange.imageBytes).also { newFileName = it }
                }
            val shopId = shopRepository.save(shop, fileName)
            if (oldFileName != null && oldFileName != fileName) deleteImage(oldFileName)
            RunStatus.Success(shopId)
        } catch (e: Exception) {
            logd(message = "お店を保存できませんでした: ${e.message}")
            newFileName?.let { deleteImage(it) }
            RunStatus.Error("お店を保存できませんでした")
        }
    }

    /** 不要になった画像を消す。失敗しても記録は正しいため、保存は成功として扱う */
    private suspend fun deleteImage(fileName: String) {
        try {
            imageRepository.delete(fileName)
        } catch (e: Exception) {
            logd(message = "画像を削除できませんでした: ${e.message}")
        }
    }
}
