package dev.seabat.cop.ui.screens.shop.edit

import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.Shop
import kotlinx.serialization.Serializable

/** お店の登録画面の入力内容 */
@Serializable
data class ShopForm(
    val name: String = "",
    val area: String = "",
    val phoneNumber: String = "",
    val url: String = "",
    val mapUrl: String = "",
    val imageUrl: String = "",
    val rating: Int? = null,
    val memo: String = ""
) {
    val canSave: Boolean get() = name.isNotBlank()

    fun toShop(id: Long) =
        Shop(
            id = id,
            name = name.trim(),
            area = area.trim(),
            phoneNumber = phoneNumber.trim(),
            url = url.trim(),
            mapUrl = mapUrl.trim(),
            imageUrl = imageUrl,
            rating = rating,
            memo = memo.trim()
        )

    companion object {
        fun from(shop: Shop) =
            ShopForm(
                name = shop.name,
                area = shop.area,
                phoneNumber = shop.phoneNumber,
                url = shop.url,
                mapUrl = shop.mapUrl,
                imageUrl = shop.imageUrl,
                rating = shop.rating,
                memo = shop.memo
            )
    }
}

/**
 * 登録画面の画像
 *
 * @property savedPath 保存済みの画像のパス
 * @property change 保存するときの画像の扱い
 */
data class ShopImageState(
    val savedPath: String? = null,
    val change: ImageChange = ImageChange.Keep
) {
    /** 画面に表示する画像（ファイルのパスか、画像のデータ） */
    val preview: Any?
        get() =
            when (change) {
                ImageChange.Keep -> savedPath
                ImageChange.Remove -> null
                is ImageChange.Replace -> change.imageBytes
            }
}
