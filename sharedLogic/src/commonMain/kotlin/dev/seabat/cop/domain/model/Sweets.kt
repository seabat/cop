package dev.seabat.cop.domain.model

/**
 * スイーツ
 *
 * @property id 未登録なら 0
 * @property shopId お店の ID。登録済みのお店につながっていなければ null
 * @property shopName 店名。[shopId] があれば、読み出したときのお店の最新の名前
 * @property imageUrl 画像を URL から取り込んだときの、取り込み元
 * @property imagePath 端末内に保存した画像の絶対パス。読み出したときだけ値が入り、保存時には使わない
 * @property price 値段（円）
 * @property categoryName 種類の名前。読み出したときだけ値が入り、保存時には使わない
 * @property isFavorite お気に入りか。保存時には使わない（お気に入りの切り替えだけで変わる）
 * @property rating レポートの評価の平均。レポートがなければ null。読み出したときだけ値が入り、保存時には使わない
 */
data class Sweets(
    val id: Long = 0,
    val name: String,
    val shopId: Long? = null,
    val shopName: String,
    val url: String = "",
    val imageUrl: String = "",
    val imagePath: String? = null,
    val memo: String = "",
    val price: Int? = null,
    val size: String = "",
    val categoryId: Long = Category.OTHER_ID,
    val categoryName: String = "",
    val isFavorite: Boolean = false,
    val rating: Double? = null
)
