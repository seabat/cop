package dev.seabat.cop.ui.screens.sweets.edit

import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import kotlinx.serialization.Serializable

/**
 * スイーツの登録画面の入力内容
 *
 * @property shopId 候補から選んだお店。店名を手で変えたら null に戻す
 * @property savedShopName 保存済みの店名。新しく登録するときは null
 * @property price 半角の数字だけの文字。空なら値段なし
 */
@Serializable
data class SweetsForm(
    val name: String = "",
    val shopId: Long? = null,
    val shopName: String = "",
    val savedShopName: String? = null,
    val url: String = "",
    val imageUrl: String = "",
    val memo: String = "",
    val price: String = "",
    val size: String = "",
    val categoryId: Long = Category.OTHER_ID
) {
    val canSave: Boolean get() = name.isNotBlank() && shopName.isNotBlank()

    /** 保存すると、お店も新しく登録されるか */
    fun registersShop(shops: List<Shop>): Boolean {
        val shopName = shopName.trim()
        return shopId == null &&
            shopName.isNotEmpty() &&
            shopName != savedShopName &&
            shops.none { it.name == shopName }
    }

    fun toSweets(id: Long) =
        Sweets(
            id = id,
            name = name.trim(),
            shopId = shopId,
            shopName = shopName.trim(),
            url = url.trim(),
            imageUrl = imageUrl,
            memo = memo.trim(),
            price = price.toIntOrNull(),
            size = size.trim(),
            categoryId = categoryId
        )

    companion object {
        fun from(sweets: Sweets) =
            SweetsForm(
                name = sweets.name,
                shopId = sweets.shopId,
                shopName = sweets.shopName,
                savedShopName = sweets.shopName,
                url = sweets.url,
                imageUrl = sweets.imageUrl,
                memo = sweets.memo,
                price = sweets.price?.toString().orEmpty(),
                size = sweets.size,
                categoryId = sweets.categoryId
            )
    }
}
