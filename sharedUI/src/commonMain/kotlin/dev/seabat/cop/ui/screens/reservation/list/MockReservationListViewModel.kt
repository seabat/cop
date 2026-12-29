package dev.seabat.cop.ui.screens.reservation.list

import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDateTime

class MockReservationListViewModel : ReservationListViewModelContract {
    override val reservations: StateFlow<RunStatus<ReservationGroups>> =
        MutableStateFlow(
            RunStatus.Success(
                ReservationGroups(
                    upcoming =
                        listOf(
                            Reservation(
                                id = 2,
                                dateTime = LocalDateTime(2026, 12, 31, 14, 0),
                                shopName = "パティスリー さくら",
                                sweetsName = "いちごのタルト"
                            )
                        ),
                    waiting =
                        listOf(
                            Reservation(
                                id = 1,
                                dateTime = LocalDateTime(2026, 12, 24, 17, 30),
                                shopName = "甘味処 こまち",
                                sweetsName = "豆大福"
                            )
                        )
                )
            )
        )

    override fun refresh() = Unit
}
