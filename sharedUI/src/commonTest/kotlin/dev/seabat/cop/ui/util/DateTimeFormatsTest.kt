package dev.seabat.cop.ui.util

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals

class DateTimeFormatsTest {
    @Test
    fun 時刻の分を2桁にそろえる() {
        assertEquals("9:05", formatTime(LocalTime(9, 5)))
        assertEquals("0:00", formatTime(LocalTime(0, 0)))
        assertEquals("23:59", formatTime(LocalTime(23, 59)))
    }

    @Test
    fun 日付の選択画面の値と行き来しても日付が変わらない() {
        listOf(LocalDate(2026, 12, 29), LocalDate(1970, 1, 1), LocalDate(1969, 12, 31)).forEach { date ->
            assertEquals(date, date.toPickerMillis().toLocalDate())
        }
        assertEquals(LocalDate(1969, 12, 31), (-1L).toLocalDate())
    }
}
