package dev.seabat.cop.data.repository

import dev.seabat.cop.domain.model.Reservation
import kotlinx.coroutines.flow.Flow

interface ReservationRepositoryContract {
    /** 予約の一覧を、日時の早い順に流す */
    fun observeReservations(): Flow<List<Reservation>>

    /** 該当する予約がなければ null を流す */
    fun observeReservation(id: Long): Flow<Reservation?>

    /**
     * 予約を登録・更新する。[Reservation.id] が 0 なら登録する
     *
     * @return 予約の ID
     */
    suspend fun save(reservation: Reservation): Long

    suspend fun delete(id: Long)
}
