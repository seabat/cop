package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ReservationRepositoryContract
import dev.seabat.cop.data.repository.ShopRepositoryContract
import dev.seabat.cop.data.repository.SweetsRepositoryContract
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class SaveReservationUseCase(
    private val reservationRepository: ReservationRepositoryContract,
    private val shopRepository: ShopRepositoryContract,
    private val sweetsRepository: SweetsRepositoryContract
) : SaveReservationUseCaseContract {
    override suspend operator fun invoke(reservation: Reservation): RunStatus<Long> {
        if (reservation.shopName.isBlank()) return RunStatus.Error("店名を入力してください")
        if (reservation.sweetsName.isBlank()) return RunStatus.Error("スイーツ名を入力してください")
        return withContext(NonCancellable) {
            try {
                RunStatus.Success(reservationRepository.save(link(reservation)))
            } catch (e: Exception) {
                logd(message = "予約を保存できませんでした: ${e.message}")
                RunStatus.Error("予約を保存できませんでした")
            }
        }
    }

    private suspend fun link(reservation: Reservation): Reservation {
        val shop = shopRepository.findLinkedShop(reservation.shopId, reservation.shopName)
        val shopName = shop?.name ?: reservation.shopName
        val sweets =
            sweetsRepository.findLinkedSweets(reservation.sweetsId, reservation.sweetsName, shop?.id, shopName)
        return reservation.copy(
            shopId = shop?.id,
            shopName = shopName,
            sweetsId = sweets?.id,
            sweetsName = sweets?.name ?: reservation.sweetsName
        )
    }
}
