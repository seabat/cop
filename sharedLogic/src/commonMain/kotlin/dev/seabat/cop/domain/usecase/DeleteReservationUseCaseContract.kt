package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.RunStatus

interface DeleteReservationUseCaseContract {
    suspend operator fun invoke(reservationId: Long): RunStatus<Unit>
}
