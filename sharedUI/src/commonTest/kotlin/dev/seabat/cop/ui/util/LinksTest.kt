package dev.seabat.cop.ui.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LinksTest {
    @Test
    fun URLの先頭を補う() {
        assertEquals("https://example.com", toOpenableUrl(" example.com "))
        assertEquals("https://example.com", toOpenableUrl("https://example.com"))
        assertEquals("http://example.com", toOpenableUrl("http://example.com"))
    }

    @Test
    fun ブラウザーで開かない形式は開かない() {
        assertNull(toOpenableUrl(""))
        assertNull(toOpenableUrl("お店 ホームページ"))
        assertNull(toOpenableUrl("file:///etc/hosts"))
    }

    @Test
    fun 電話番号から記号を除く() {
        assertEquals("tel:0312345678", toTelUri("03-1234-5678"))
        assertEquals("tel:+81312345678", toTelUri("+81 3 1234 5678"))
        assertNull(toTelUri("不明"))
    }
}
