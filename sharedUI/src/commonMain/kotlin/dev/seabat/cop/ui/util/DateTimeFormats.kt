package dev.seabat.cop.ui.util

import androidx.compose.runtime.Composable
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.date_time_value
import cop.sharedui.generated.resources.date_value
import cop.sharedui.generated.resources.day_of_week
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

private const val MILLIS_PER_DAY = 24 * 60 * 60 * 1000L

/** 「2026年12月29日（火）」の形にする */
@Composable
fun dateText(date: LocalDate): String {
    // 文字列を読み込み終わるまでは、配列が空のことがある
    val dayOfWeek = stringArrayResource(Res.array.day_of_week).getOrElse(date.dayOfWeek.isoDayNumber - 1) { "" }
    return stringResource(Res.string.date_value, date.year, date.month.number, date.day, dayOfWeek)
}

/** 「2026年12月29日（火） 14:05」の形にする */
@Composable
fun dateTimeText(dateTime: LocalDateTime): String =
    stringResource(Res.string.date_time_value, dateText(dateTime.date), formatTime(dateTime.time))

/** 「14:05」の形にする */
fun formatTime(time: LocalTime): String = "${time.hour}:${time.minute.toString().padStart(2, '0')}"

/** 日付の選択画面に渡す値にする。選択画面は、日付を UTC の0時として扱う */
fun LocalDate.toPickerMillis(): Long = toEpochDays() * MILLIS_PER_DAY

fun Long.toLocalDate(): LocalDate = LocalDate.fromEpochDays(floorDiv(MILLIS_PER_DAY))
