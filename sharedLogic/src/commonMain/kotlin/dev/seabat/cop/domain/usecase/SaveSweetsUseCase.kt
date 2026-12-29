package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ImageRepositoryContract
import dev.seabat.cop.data.repository.ShopRepositoryContract
import dev.seabat.cop.data.repository.SweetsRepositoryContract
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class SaveSweetsUseCase(
    private val sweetsRepository: SweetsRepositoryContract,
    private val shopRepository: ShopRepositoryContract,
    private val imageRepository: ImageRepositoryContract
) : SaveSweetsUseCaseContract {
    override suspend operator fun invoke(sweets: Sweets, imageChange: ImageChange): RunStatus<Long> {
        if (sweets.name.isBlank()) return RunStatus.Error("スイーツ名を入力してください")
        if (sweets.shopName.isBlank()) return RunStatus.Error("店名を入力してください")
        // 途中で画面を閉じても、画像だけが残る・記録だけが変わる状態にしない
        return withContext(NonCancellable) { save(sweets, imageChange) }
    }

    private suspend fun save(sweets: Sweets, imageChange: ImageChange): RunStatus<Long> =
        try {
            val shop =
                sweets.shopId?.let { shopRepository.observeShop(it).first() }
                    ?: shopRepository.findByName(sweets.shopName)
            val linkedSweets = sweets.copy(shopId = shop?.id, shopName = shop?.name ?: sweets.shopName)
            val shouldRegisterShop = shop == null && isShopNameChanged(sweets)
            val oldFileName = sweetsRepository.findImageFileName(sweets.id)
            val sweetsId =
                imageRepository.saveWithImage(oldFileName, imageChange) { fileName ->
                    sweetsRepository.save(linkedSweets, fileName, shouldRegisterShop)
                }
            RunStatus.Success(sweetsId)
        } catch (e: Exception) {
            logd(message = "スイーツを保存できませんでした: ${e.message}")
            RunStatus.Error("スイーツを保存できませんでした")
        }

    /** 店名を変えていなければ、未登録でもお店を登録しない（削除したお店が、編集のたびに復活するのを防ぐ） */
    private suspend fun isShopNameChanged(sweets: Sweets): Boolean =
        sweets.id == 0L || sweetsRepository.observeSweets(sweets.id).first()?.shopName != sweets.shopName
}
