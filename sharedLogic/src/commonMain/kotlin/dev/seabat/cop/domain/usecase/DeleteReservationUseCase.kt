package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ImageRepositoryContract
import dev.seabat.cop.data.repository.ReservationRepositoryContract
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class DeleteReservationUseCase(
    private val reservationRepository: ReservationRepositoryContract,
    private val imageRepository: ImageRepositoryContract
) : DeleteReservationUseCaseContract {
    override suspend operator fun invoke(reservationId: Long): RunStatus<Unit> =
        withContext(NonCancellable) {
            try {
                val fileName = reservationRepository.findImageFileName(reservationId)
                reservationRepository.delete(reservationId)
                fileName?.let { imageRepository.deleteQuietly(it) }
                RunStatus.Success(Unit)
            } catch (e: Exception) {
                logd(message = "予約を削除できませんでした: ${e.message}")
                RunStatus.Error("予約を削除できませんでした")
            }
        }
}
