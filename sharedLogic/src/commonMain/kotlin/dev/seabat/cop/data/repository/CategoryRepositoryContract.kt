package dev.seabat.cop.data.repository

import dev.seabat.cop.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepositoryContract {
    /** 種類の一覧を登録順に流す。「その他」は最後 */
    fun observeCategories(): Flow<List<Category>>

    suspend fun findByName(name: String): Category?

    /** 種類を登録・更新する。[Category.id] が 0 なら登録する */
    suspend fun save(category: Category)

    /** 種類を削除する。使っていたスイーツは「その他」に移る */
    suspend fun delete(id: Long)
}
