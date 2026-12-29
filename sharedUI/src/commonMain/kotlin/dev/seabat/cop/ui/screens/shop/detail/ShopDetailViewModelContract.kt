package dev.seabat.cop.ui.screens.shop.detail

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import kotlinx.coroutines.flow.StateFlow

interface ShopDetailViewModelContract {
    val shop: StateFlow<RunStatus<Shop>>
    val deleteStatus: StateFlow<RunStatus<Unit>>

    fun delete()

    /** 削除の失敗を知らせ終えたら、元の状態に戻す */
    fun clearDeleteError()
}
