package dev.seabat.cop.ui.util

import kotlin.test.Test
import kotlin.test.assertEquals

class FormatsTest {
    @Test
    fun 値段の入力を半角の数字だけにする() {
        assertEquals("1200", toPriceInput("1,200円"))
        assertEquals("480", toPriceInput("４８０"))
        assertEquals("", toPriceInput("-"))
        assertEquals(99_999_999, toPriceInput("9999999999").toInt())
    }

    @Test
    fun 値段を3桁ごとに区切る() {
        assertEquals("0", formatPrice(0))
        assertEquals("680", formatPrice(680))
        assertEquals("1,200", formatPrice(1200))
        assertEquals("99,999,999", formatPrice(99_999_999))
    }

    @Test
    fun 評価の平均を小数第1位までにする() {
        assertEquals("4.0", formatRating(4.0))
        assertEquals("4.3", formatRating(13 / 3.0))
        assertEquals("5.0", formatRating(4.96))
    }
}
