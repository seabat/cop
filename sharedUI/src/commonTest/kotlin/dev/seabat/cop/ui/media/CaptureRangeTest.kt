package dev.seabat.cop.ui.media

import kotlin.test.Test
import kotlin.test.assertEquals

class CaptureRangeTest {
    @Test
    fun 動かしても見えている部分からはみ出さず高さは変わらない() {
        assertEquals(CaptureRange(top = 0.25f, height = 0.5f), CaptureRange.Half.movedBy(0.25f))
        assertEquals(CaptureRange(top = 0.5f, height = 0.5f), CaptureRange.Half.movedBy(3f))
        assertEquals(CaptureRange.Half, CaptureRange.Half.movedBy(0.25f).movedBy(-3f))
        assertEquals(CaptureRange.Full, CaptureRange.Full.movedBy(0.25f))
    }

    @Test
    fun 高さが奇数でも範囲の大きさは位置によらず同じで下端を超えない() {
        val pageHeight = 1001
        assertEquals(0, CaptureRange.Full.topPx(pageHeight))
        assertEquals(pageHeight, CaptureRange.Full.bottomPx(pageHeight))
        listOf(0f, 0.1f, 0.333f, 1f).map { CaptureRange.Half.movedBy(it) }.forEach {
            assertEquals(500, it.bottomPx(pageHeight) - it.topPx(pageHeight))
        }
        assertEquals(pageHeight, CaptureRange.Half.movedBy(1f).bottomPx(pageHeight))
    }
}
