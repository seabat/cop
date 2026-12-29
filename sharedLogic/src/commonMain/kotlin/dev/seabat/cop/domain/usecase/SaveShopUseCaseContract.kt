package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop

interface SaveShopUseCaseContract {
    /** お店を登録・更新し、画像を保存する。成功したらお店の ID を返す */
    suspend operator fun invoke(shop: Shop, imageChange: ImageChange): RunStatus<Long>
}
