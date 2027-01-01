package dev.seabat.cop.ui.components

import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import kotlinx.serialization.Serializable

/**
 * [ShopAndSweetsInput] で入力する、お店とスイーツ
 *
 * @property shopId 候補から選んだお店。店名を手で変えたら null に戻す
 * @property sweetsId 候補から選んだスイーツ。スイーツ名かお店を変えたら null に戻す
 */
@Serializable
data class ShopAndSweets(
    val shopId: Long? = null,
    val shopName: String = "",
    val sweetsId: Long? = null,
    val sweetsName: String = ""
) {
    val isFilled: Boolean get() = shopName.isNotBlank() && sweetsName.isNotBlank()

    // お店が変わると、同じ名前でも別のスイーツになるため、スイーツの選択も外す
    fun withShopName(text: String) = copy(shopId = null, shopName = text, sweetsId = null)

    fun withShop(shop: Shop) = copy(shopId = shop.id, shopName = shop.name, sweetsId = null)

    fun withSweetsName(text: String) = copy(sweetsId = null, sweetsName = text)

    /** スイーツを選ぶ。お店も、そのスイーツのお店にする */
    fun withSweets(sweets: Sweets) =
        copy(
            sweetsId = sweets.id,
            sweetsName = sweets.name,
            shopId = sweets.shopId,
            shopName = sweets.shopName
        )

    /** スイーツ名の候補。店名を入れていれば、そのお店のスイーツだけにする */
    fun sweetsCandidates(sweets: List<Sweets>): List<Sweets> {
        if (sweetsId != null) return emptyList()
        return sweets.filter { isSameShop(it) && it.name.contains(sweetsName.trim(), ignoreCase = true) }
    }

    /** 保存しても、登録済みのお店につながらないか */
    fun isUnregisteredShop(shops: List<Shop>): Boolean =
        shopId == null && shopName.isNotBlank() && shops.none { it.name == shopName.trim() }

    /** 保存しても、登録済みのスイーツにつながらないか */
    fun isUnregisteredSweets(sweets: List<Sweets>): Boolean =
        sweetsId == null && isFilled && sweets.none { it.name == sweetsName.trim() && isExactShop(it) }

    private fun isSameShop(sweets: Sweets): Boolean =
        if (shopId != null) sweets.shopId == shopId else sweets.shopName.contains(shopName.trim(), ignoreCase = true)

    private fun isExactShop(sweets: Sweets): Boolean =
        if (shopId != null) sweets.shopId == shopId else sweets.shopName == shopName.trim()
}
