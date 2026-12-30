package dev.seabat.cop.ui.screens.reservation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.usecase.ObserveReservationsUseCaseContract
import dev.seabat.cop.domain.util.currentDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime

class ReservationListViewModel(
    observeReservationsUseCase: ObserveReservationsUseCaseContract,
    private val getNow: () -> LocalDateTime = ::currentDateTime
) : ViewModel(),
    ReservationListViewModelContract {
    private val now = MutableStateFlow(getNow())

    private val _reservations = MutableStateFlow<RunStatus<ReservationGroups>>(RunStatus.Loading())
    override val reservations: StateFlow<RunStatus<ReservationGroups>> = _reservations.asStateFlow()

    init {
        viewModelScope.launch {
            combine(observeReservationsUseCase(), now) { status, now ->
                val list = status.data
                if (list == null) {
                    RunStatus.Error(status.message.orEmpty())
                } else {
                    RunStatus.Success(ReservationGroups.from(list, now))
                }
            }.collect { _reservations.value = it }
        }
    }

    override fun refresh() {
        now.value = getNow()
    }
}
