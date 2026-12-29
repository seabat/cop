package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ReservationRepositoryContract
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class ObserveReservationsUseCase(
    private val reservationRepository: ReservationRepositoryContract
) : ObserveReservationsUseCaseContract {
    override operator fun invoke(): Flow<RunStatus<List<Reservation>>> =
        reservationRepository
            .observeReservations()
            .map<List<Reservation>, RunStatus<List<Reservation>>> { RunStatus.Success(it) }
            .catch { e ->
                logd(message = "予約を読み込めませんでした: ${e.message}")
                emit(RunStatus.Error("予約を読み込めませんでした"))
            }
}
