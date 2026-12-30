package dev.seabat.cop.data.datasource

import android.app.NotificationManager
import android.content.Context
import dev.seabat.cop.domain.model.ReservationNotification
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 登録したアラームは OS から一覧で取り出せないため、[ReservationNotification.key] を自分で覚えておく */
class AndroidReservationNotificationDataSource(
    private val context: Context
) : ReservationNotificationDataSourceContract {
    private val preferences = context.getSharedPreferences("reservation_notification", Context.MODE_PRIVATE)

    // 通知の件数だけ OS に登録するため、メインスレッドでは行わない
    override suspend fun sync(upcoming: List<ReservationNotification>, passedKeys: Set<String>) =
        withContext(Dispatchers.IO) {
            val registeredKeys = preferences.getStringSet(PREFERENCE_KEYS, null).orEmpty()
            val upcomingKeys = upcoming.map { it.key }.toSet()
            val notificationManager = context.getSystemService(NotificationManager::class.java)
            (registeredKeys - upcomingKeys - passedKeys).forEach { key ->
                ReservationAlarm.cancel(context, key)
                // すでに出ている通知も、予約がなくなったら消す
                notificationManager.cancel(key, NOTIFICATION_ID)
            }
            upcoming.forEach { ReservationAlarm.set(context, it) }
            preferences.edit().putStringSet(PREFERENCE_KEYS, upcomingKeys + (registeredKeys intersect passedKeys)).apply()
        }

    companion object {
        /** 通知はタグ（[ReservationNotification.key]）で区別するため、ID は共通にする */
        const val NOTIFICATION_ID = 0
        private const val PREFERENCE_KEYS = "keys"
    }
}
