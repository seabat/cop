package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.Flow

interface ObserveReservationUseCaseContract {
    /** 予約を1件流す。該当する予約がなければ [RunStatus.Error] を流す */
    operator fun invoke(reservationId: Long): Flow<RunStatus<Reservation>>
}
