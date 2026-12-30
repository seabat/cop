package dev.seabat.cop.data.repository

import dev.seabat.cop.domain.model.ReservationNotification
import kotlinx.datetime.LocalDateTime

interface ReservationNotificationRepositoryContract {
    /**
     * 端末に登録した通知を、[notifications] に合わせる。ここにない通知は取り消す
     *
     * @param notifications 今ある予約の、すべての通知
     * @param now 今の日時。過ぎた時刻の通知は、新しく登録しない
     */
    suspend fun sync(notifications: List<ReservationNotification>, now: LocalDateTime)
}
