package dev.seabat.cop.data.repository

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime

/** DB に保存する日時の文字にする。文字の順で並べられるよう、秒以下を落として長さをそろえる */
internal fun LocalDateTime.toMinuteText(): String = date.atTime(LocalTime(hour, minute)).toString()
