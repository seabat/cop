package dev.seabat.cop.ui.util

import kotlin.math.roundToInt

// Int に収まる桁数
private const val MAX_PRICE_LENGTH = 8

/** 値段の入力を、半角の数字だけに直す。全角の数字は半角にする */
fun toPriceInput(input: String): String =
    input
        .map { if (it in '０'..'９') '0' + (it - '０') else it }
        .filter { it in '0'..'9' }
        .joinToString("")
        .take(MAX_PRICE_LENGTH)

/** 値段を3桁ごとに区切る */
fun formatPrice(price: Int): String =
    price
        .toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()

/** 評価の平均を小数第1位までにする */
fun formatRating(rating: Double): String {
    val tenths = (rating * 10).roundToInt()
    return "${tenths / 10}.${tenths % 10}"
}
