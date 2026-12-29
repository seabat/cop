package dev.seabat.cop.ui.screens.settings.category

import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.StateFlow

interface CategoryListViewModelContract {
    val categories: StateFlow<RunStatus<List<Category>>>

    /** 追加・名前の変更 */
    val saveStatus: StateFlow<RunStatus<Unit>>
    val deleteStatus: StateFlow<RunStatus<Unit>>

    /** 種類を追加する・名前を変える。[Category.id] が 0 なら追加する */
    fun save(category: Category)

    fun delete(categoryId: Long)

    /** 追加・変更・削除の結果を扱い終えたら、元の状態に戻す */
    fun clearStatus()
}
