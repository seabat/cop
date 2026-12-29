package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ShopRepositoryContract
import dev.seabat.cop.data.repository.SweetsRepositoryContract
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import kotlinx.coroutines.flow.first

/** 記録をつなぐお店を探す。[shopId] のお店がなければ、同じ店名のお店を返す。それもなければ null */
internal suspend fun ShopRepositoryContract.findLinkedShop(shopId: Long?, shopName: String): Shop? =
    shopId?.let { observeShop(it).first() } ?: findByName(shopName)

/** 記録をつなぐスイーツを探す。[sweetsId] のスイーツがなければ、同じお店の同じ名前のものを返す。それもなければ null */
internal suspend fun SweetsRepositoryContract.findLinkedSweets(
    sweetsId: Long?,
    sweetsName: String,
    shopId: Long?,
    shopName: String
): Sweets? = sweetsId?.let { observeSweets(it).first() } ?: findByName(sweetsName, shopId, shopName)
