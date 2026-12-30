package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ImageRepositoryContract
import dev.seabat.cop.data.repository.ReservationRepositoryContract
import dev.seabat.cop.data.repository.ShopRepositoryContract
import dev.seabat.cop.data.repository.SweetsRepositoryContract
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class SaveReservationUseCase(
    private val reservationRepository: ReservationRepositoryContract,
    private val shopRepository: ShopRepositoryContract,
    private val sweetsRepository: SweetsRepositoryContract,
    private val imageRepository: ImageRepositoryContract
) : SaveReservationUseCaseContract {
    override suspend operator fun invoke(reservation: Reservation, imageChange: ImageChange): RunStatus<Long> {
        if (reservation.shopName.isBlank()) return RunStatus.Error("店名を入力してください")
        if (reservation.sweetsName.isBlank()) return RunStatus.Error("スイーツ名を入力してください")
        // 途中で画面を閉じても、画像だけが残る・記録だけが変わる状態にしない
        return withContext(NonCancellable) { save(reservation, imageChange) }
    }

    private suspend fun save(reservation: Reservation, imageChange: ImageChange): RunStatus<Long> =
        try {
            val linkedReservation = link(reservation)
            val oldFileName = reservationRepository.findImageFileName(reservation.id)
            val reservationId =
                imageRepository.saveWithImage(oldFileName, imageChange) { fileName ->
                    reservationRepository.save(linkedReservation, fileName)
                }
            RunStatus.Success(reservationId)
        } catch (e: Exception) {
            logd(message = "予約を保存できませんでした: ${e.message}")
            RunStatus.Error("予約を保存できませんでした")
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
