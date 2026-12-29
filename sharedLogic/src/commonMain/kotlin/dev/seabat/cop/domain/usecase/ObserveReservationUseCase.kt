package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ReservationRepositoryContract
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class ObserveReservationUseCase(
    private val reservationRepository: ReservationRepositoryContract
) : ObserveReservationUseCaseContract {
    override operator fun invoke(reservationId: Long): Flow<RunStatus<Reservation>> =
        reservationRepository
            .observeReservation(reservationId)
            .map { reservation -> if (reservation == null) RunStatus.Error("予約が見つかりません") else RunStatus.Success(reservation) }
            .catch { e ->
                logd(message = "予約を読み込めませんでした: ${e.message}")
                emit(RunStatus.Error("予約を読み込めませんでした"))
            }
}
