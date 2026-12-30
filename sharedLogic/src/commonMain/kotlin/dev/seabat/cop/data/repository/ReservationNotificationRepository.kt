package dev.seabat.cop.data.repository

import dev.seabat.cop.data.datasource.ReservationNotificationDataSourceContract
import dev.seabat.cop.domain.model.ReservationNotification
import kotlinx.datetime.LocalDateTime

class ReservationNotificationRepository(
    private val dataSource: ReservationNotificationDataSourceContract
) : ReservationNotificationRepositoryContract {
    override suspend fun sync(notifications: List<ReservationNotification>, now: LocalDateTime) {
        val (upcoming, passed) = notifications.partition { it.dateTime > now }
        dataSource.sync(
            upcoming = upcoming.sortedBy { it.dateTime }.take(MAX_COUNT),
            passedKeys = passed.map { it.key }.toSet()
        )
    }

    private companion object {
        /** iOS が登録できる通知は64件まで。入りきらない分は、次にアプリを開いたときに登録される */
        const val MAX_COUNT = 64
    }
}
