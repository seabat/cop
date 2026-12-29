package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.Flow

interface ObserveReservationsUseCaseContract {
    /** 予約の一覧を、日時の早い順に流す */
    operator fun invoke(): Flow<RunStatus<List<Reservation>>>
}
