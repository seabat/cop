package dev.seabat.cop.ui.screens.sweets.detail

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import kotlinx.coroutines.flow.StateFlow

interface SweetsDetailViewModelContract {
    val sweets: StateFlow<RunStatus<Sweets>>
    val deleteStatus: StateFlow<RunStatus<Unit>>

    /** お気に入りの変更 */
    val favoriteStatus: StateFlow<RunStatus<Unit>>

    fun setFavorite(isFavorite: Boolean)

    fun delete()

    /** 削除・お気に入りの変更の失敗を知らせ終えたら、元の状態に戻す */
    fun clearErrors()
}
