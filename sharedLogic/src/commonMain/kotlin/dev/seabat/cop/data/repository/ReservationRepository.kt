package dev.seabat.cop.data.repository

import dev.seabat.cop.data.database.dao.ReservationDao
import dev.seabat.cop.data.database.entity.ReservationEntity
import dev.seabat.cop.data.database.entity.ReservationWithNames
import dev.seabat.cop.domain.model.Reservation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDateTime

class ReservationRepository(
    private val reservationDao: ReservationDao
) : ReservationRepositoryContract {
    override fun observeReservations(): Flow<List<Reservation>> =
        reservationDao.observeAll().map { list -> list.map { it.toDomainModel() } }

    override fun observeReservation(id: Long): Flow<Reservation?> =
        reservationDao.observeById(id).map { it?.toDomainModel() }

    override suspend fun save(reservation: Reservation): Long = reservationDao.save(reservation.toEntity())

    override suspend fun delete(id: Long) {
        reservationDao.deleteById(id)
    }

    private fun ReservationWithNames.toDomainModel() =
        Reservation(
            id = reservation.id,
            dateTime = LocalDateTime.parse(reservation.dateTime),
            shopId = reservation.shopId,
            shopName = currentShopName ?: reservation.shopName,
            sweetsId = reservation.sweetsId,
            sweetsName = currentSweetsName ?: reservation.sweetsName,
            phoneNumber = reservation.phoneNumber,
            url = reservation.url
        )

    private fun Reservation.toEntity() =
        ReservationEntity(
            id = id,
            dateTime = dateTime.toMinuteText(),
            shopId = shopId,
            shopName = shopName,
            sweetsId = sweetsId,
            sweetsName = sweetsName,
            phoneNumber = phoneNumber,
            url = url
        )
}
