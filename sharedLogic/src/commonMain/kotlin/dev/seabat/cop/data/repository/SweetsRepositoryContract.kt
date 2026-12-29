package dev.seabat.cop.data.repository

import dev.seabat.cop.domain.model.Sweets
import kotlinx.coroutines.flow.Flow

interface SweetsRepositoryContract {
    /** スイーツの一覧を、新しく登録した順に流す */
    fun observeSweetsList(): Flow<List<Sweets>>

    /** 該当するスイーツがなければ null を流す */
    fun observeSweets(id: Long): Flow<Sweets?>

    /** 保存している画像のファイル名を返す。画像がないか、スイーツがなければ null */
    suspend fun findImageFileName(id: Long): String?

    /**
     * スイーツを登録・更新する。[Sweets.id] が 0 なら登録する
     *
     * @param shouldRegisterShop [Sweets.shopName] のお店を新しく登録し、そのお店につなぐか
     * @return スイーツの ID
     */
    suspend fun save(sweets: Sweets, imageFileName: String?, shouldRegisterShop: Boolean): Long

    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    /** 削除する。そのスイーツのレポートと予約は、スイーツ名を残してスイーツだけを外す */
    suspend fun delete(id: Long)

    /**
     * 同じお店の、同じ名前のスイーツを探す。違うお店の同じ名前のスイーツ（ショートケーキなど）は対象にしない
     *
     * @param shopId null なら、お店につながっていないスイーツを [shopName] で探す
     */
    suspend fun findByName(name: String, shopId: Long?, shopName: String): Sweets?
}
