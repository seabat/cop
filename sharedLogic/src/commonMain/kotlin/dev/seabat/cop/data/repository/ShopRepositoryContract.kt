package dev.seabat.cop.data.repository

import dev.seabat.cop.domain.model.Shop
import kotlinx.coroutines.flow.Flow

interface ShopRepositoryContract {
    fun observeShops(): Flow<List<Shop>>

    /** 該当するお店がなければ null を流す */
    fun observeShop(id: Long): Flow<Shop?>

    /** 保存している画像のファイル名を返す。画像がないか、お店がなければ null */
    suspend fun findImageFileName(id: Long): String?

    /**
     * お店を登録・更新する。[Shop.id] が 0 なら登録する
     *
     * @return お店の ID
     */
    suspend fun save(shop: Shop, imageFileName: String?): Long

    suspend fun delete(id: Long)
}
