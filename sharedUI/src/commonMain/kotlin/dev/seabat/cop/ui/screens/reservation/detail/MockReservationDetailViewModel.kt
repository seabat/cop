package dev.seabat.cop.ui.screens.reservation.detail

import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDateTime

class MockReservationDetailViewModel : ReservationDetailViewModelContract {
    override val reservation: StateFlow<RunStatus<Reservation>> =
        MutableStateFlow(
            RunStatus.Success(
                Reservation(
                    id = 1,
                    dateTime = LocalDateTime(2026, 12, 31, 14, 0),
                    shopId = 1,
                    shopName = "パティスリー さくら",
                    sweetsId = 1,
                    sweetsName = "いちごのタルト",
                    phoneNumber = "03-1234-5678",
                    url = "https://example.com/tart"
                )
            )
        )
    override val deleteStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Idle())

    override fun delete() = Unit

    override fun clearDeleteError() = Unit
}
