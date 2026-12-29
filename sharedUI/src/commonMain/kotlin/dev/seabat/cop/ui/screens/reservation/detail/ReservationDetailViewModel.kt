package dev.seabat.cop.ui.screens.reservation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.usecase.DeleteReservationUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveReservationUseCaseContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReservationDetailViewModel(
    private val reservationId: Long,
    observeReservationUseCase: ObserveReservationUseCaseContract,
    private val deleteReservationUseCase: DeleteReservationUseCaseContract
) : ViewModel(),
    ReservationDetailViewModelContract {
    private val _reservation = MutableStateFlow<RunStatus<Reservation>>(RunStatus.Loading())
    override val reservation: StateFlow<RunStatus<Reservation>> = _reservation.asStateFlow()

    private val _deleteStatus = MutableStateFlow<RunStatus<Unit>>(RunStatus.Idle())
    override val deleteStatus: StateFlow<RunStatus<Unit>> = _deleteStatus.asStateFlow()

    init {
        viewModelScope.launch {
            observeReservationUseCase(reservationId).collect { status ->
                // 自分で削除した後は「見つかりません」を出さず、画面が閉じるまで今の内容を残す
                val isDeleting = _deleteStatus.value is RunStatus.Loading || _deleteStatus.value is RunStatus.Success
                if (!(status is RunStatus.Error && isDeleting)) _reservation.value = status
            }
        }
    }

    override fun delete() {
        if (_deleteStatus.value !is RunStatus.Idle) return
        _deleteStatus.value = RunStatus.Loading()
        viewModelScope.launch { _deleteStatus.value = deleteReservationUseCase(reservationId) }
    }

    override fun clearDeleteError() {
        if (_deleteStatus.value is RunStatus.Error) _deleteStatus.value = RunStatus.Idle()
    }
}
