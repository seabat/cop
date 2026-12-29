package dev.seabat.cop.ui.screens.reservation.list

import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.StateFlow

interface ReservationListViewModelContract {
    val reservations: StateFlow<RunStatus<ReservationGroups>>

    /** 今の日時で分け直す。日時を過ぎた予約が「レポート待ち」に移る */
    fun refresh()
}
