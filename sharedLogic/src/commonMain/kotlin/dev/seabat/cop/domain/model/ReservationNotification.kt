package dev.seabat.cop.domain.model

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.hours

/**
 * 予約を知らせる通知
 *
 * @property key 通知を区別する文字。予約の日時が変わると、別の通知になる
 * @property dateTime 通知を出す日時
 */
data class ReservationNotification(
    val key: String,
    val reservationId: Long,
    val dateTime: LocalDateTime,
    val title: String,
    val body: String
) {
    companion object {
        private const val DAY_BEFORE_HOUR = 20
        private val HOURS_BEFORE = 2.hours

        /** 前日の20時と、2時間前の通知を作る */
        fun from(reservation: Reservation): List<ReservationNotification> {
            val dateTime = reservation.dateTime
            val dayBefore = dateTime.date.minus(1, DateTimeUnit.DAY).atTime(DAY_BEFORE_HOUR, 0)
            // 時計の表示どおりに2時間戻すため、時差のない UTC として計算する
            val hoursBefore = (dateTime.toInstant(TimeZone.UTC) - HOURS_BEFORE).toLocalDateTime(TimeZone.UTC)
            return listOf(
                create(reservation, kind = "day", dateTime = dayBefore, title = "明日の予約です"),
                create(reservation, kind = "hours", dateTime = hoursBefore, title = "もうすぐ予約の時間です")
            )
        }

        private fun create(reservation: Reservation, kind: String, dateTime: LocalDateTime, title: String) =
            ReservationNotification(
                key = "${reservation.id}_${kind}_$dateTime",
                reservationId = reservation.id,
                dateTime = dateTime,
                title = title,
                body = createBody(reservation)
            )

        /** 「1月2日 14:05 いちごのタルト（パティスリー さくら）」の形にする */
        private fun createBody(reservation: Reservation): String {
            val dateTime = reservation.dateTime
            val time = "${dateTime.hour}:${dateTime.minute.toString().padStart(2, '0')}"
            return "${dateTime.month.number}月${dateTime.day}日 $time ${reservation.sweetsName}（${reservation.shopName}）"
        }
    }
}
