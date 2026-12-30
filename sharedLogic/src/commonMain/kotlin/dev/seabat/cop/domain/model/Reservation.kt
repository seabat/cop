package dev.seabat.cop.domain.model

import kotlinx.datetime.LocalDateTime

/**
 * スイーツの予約
 *
 * @property id 未登録なら 0
 * @property dateTime 受け取る日時。端末のタイムゾーンが変わっても動かないよう、時差を持たない日時にする
 * @property shopId お店の ID。登録済みのお店につながっていなければ null
 * @property shopName 店名。[shopId] があれば、読み出したときのお店の最新の名前
 * @property sweetsId スイーツの ID。登録済みのスイーツにつながっていなければ null
 * @property sweetsName スイーツ名。[sweetsId] があれば、読み出したときのスイーツの最新の名前
 * @property url スイーツの URL
 * @property imagePath 予約画面を撮った画像の絶対パス。読み出したときだけ値が入り、保存時には使わない
 */
data class Reservation(
    val id: Long = 0,
    val dateTime: LocalDateTime,
    val shopId: Long? = null,
    val shopName: String,
    val sweetsId: Long? = null,
    val sweetsName: String,
    val phoneNumber: String = "",
    val url: String = "",
    val imagePath: String? = null
)
