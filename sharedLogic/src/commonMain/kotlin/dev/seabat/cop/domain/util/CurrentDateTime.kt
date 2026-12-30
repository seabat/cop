package dev.seabat.cop.domain.util

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/** 端末のタイムゾーンでの、今の日時 */
fun currentDateTime(): LocalDateTime = Clock.System.now().toLocalDateTime(TimeZoneContext.System.currentTimeZone())
