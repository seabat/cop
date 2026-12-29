package dev.seabat.cop.ui.screens.reservation.list

import dev.seabat.cop.domain.model.Reservation
import kotlinx.datetime.LocalDateTime

/**
 * 日時で分けた予約
 *
 * @property upcoming これからの予約。近い順
 * @property waiting 日時を過ぎて、レポートを待っている予約。新しい順
 */
data class ReservationGroups(
    val upcoming: List<Reservation>,
    val waiting: List<Reservation>
) {
    val isEmpty: Boolean get() = upcoming.isEmpty() && waiting.isEmpty()

    companion object {
        /** @param reservations 日時の早い順に並んだ予約 */
        fun from(reservations: List<Reservation>, now: LocalDateTime): ReservationGroups {
            val (upcoming, past) = reservations.partition { it.dateTime > now }
            return ReservationGroups(upcoming = upcoming, waiting = past.reversed())
        }
    }
}
