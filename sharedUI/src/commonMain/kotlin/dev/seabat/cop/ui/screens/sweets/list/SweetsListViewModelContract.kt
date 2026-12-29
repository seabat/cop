package dev.seabat.cop.ui.screens.sweets.list

import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import kotlinx.coroutines.flow.StateFlow

/** スイーツの一覧の並び順 */
enum class SweetsSort {
    /** 新しく登録した順 */
    NEWEST,

    /** 評価の高い順。評価なしは最後 */
    RATING
}

/**
 * スイーツの一覧の表示内容
 *
 * @property sweets 絞り込みと並べ替えをした一覧。空になるのは、スイーツが1件もないときだけ
 * @property categories 絞り込みに使える種類。スイーツがある種類だけを並べる
 * @property selectedCategoryId 絞り込んでいる種類。null なら絞り込まない
 */
data class SweetsListState(
    val sweets: List<Sweets>,
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val sort: SweetsSort = SweetsSort.NEWEST
)

interface SweetsListViewModelContract {
    val state: StateFlow<RunStatus<SweetsListState>>

    /** お気に入りの変更 */
    val favoriteStatus: StateFlow<RunStatus<Unit>>

    /** 種類で絞り込む。null なら絞り込みをやめる */
    fun selectCategory(categoryId: Long?)

    fun selectSort(sort: SweetsSort)

    fun setFavorite(sweetsId: Long, isFavorite: Boolean)

    /** お気に入りの変更の失敗を知らせ終えたら、元の状態に戻す */
    fun clearFavoriteError()
}
