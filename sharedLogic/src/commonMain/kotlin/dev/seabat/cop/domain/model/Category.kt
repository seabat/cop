package dev.seabat.cop.domain.model

/**
 * スイーツの種類
 *
 * @property id 未登録なら 0
 */
data class Category(
    val id: Long = 0,
    val name: String
) {
    /** 「その他」か。使用中の種類を削除したときの移し先になるため、変更も削除もできない */
    val isOther: Boolean get() = id == OTHER_ID

    companion object {
        const val OTHER_ID = 1L
    }
}
