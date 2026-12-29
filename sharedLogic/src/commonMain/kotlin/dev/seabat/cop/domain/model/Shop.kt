package dev.seabat.cop.domain.model

/**
 * お店
 *
 * @property id 未登録なら 0
 * @property imageUrl 画像を URL から取り込んだときの、取り込み元
 * @property imagePath 端末内に保存した画像の絶対パス。読み出したときだけ値が入り、保存時には使わない
 * @property rating 手で付ける評価（1〜5）。未評価なら null
 */
data class Shop(
    val id: Long = 0,
    val name: String,
    val area: String = "",
    val phoneNumber: String = "",
    val url: String = "",
    val mapUrl: String = "",
    val imageUrl: String = "",
    val imagePath: String? = null,
    val rating: Int? = null,
    val memo: String = ""
)
