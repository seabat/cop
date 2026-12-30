package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ReservationNotificationRepositoryContract
import dev.seabat.cop.data.repository.ReservationRepositoryContract
import dev.seabat.cop.domain.model.ReservationNotification
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.currentDateTime
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDateTime

class SyncReservationNotificationsUseCase(
    private val reservationRepository: ReservationRepositoryContract,
    private val notificationRepository: ReservationNotificationRepositoryContract,
    private val getNow: () -> LocalDateTime = ::currentDateTime
) : SyncReservationNotificationsUseCaseContract {
    // 続けて呼ばれたときに、古い予約の内容で上書きしないよう、1つずつ行う
    private val mutex = Mutex()

    override suspend operator fun invoke(): RunStatus<Unit> =
        withContext(NonCancellable) {
            mutex.withLock {
                try {
                    val reservations = reservationRepository.observeReservations().first()
                    notificationRepository.sync(reservations.flatMap { ReservationNotification.from(it) }, getNow())
                    RunStatus.Success(Unit)
                } catch (e: Exception) {
                    logd(message = "予約の通知を登録できませんでした: ${e.message}")
                    RunStatus.Error("予約の通知を登録できませんでした")
                }
            }
        }
}
