package dev.seabat.cop.ui.screens.reservation.detail

import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.StateFlow

interface ReservationDetailViewModelContract {
    val reservation: StateFlow<RunStatus<Reservation>>
    val deleteStatus: StateFlow<RunStatus<Unit>>

    fun delete()

    /** 削除の失敗を知らせ終えたら、元の状態に戻す */
    fun clearDeleteError()
}
