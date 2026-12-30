package dev.seabat.cop.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.seabat.cop.domain.usecase.SyncReservationNotificationsUseCaseContract
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

/** 端末の再起動などでアラームが消えたり、時刻がずれたりしたときに、予約の通知を登録し直す */
class ReservationNotificationSyncReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in ACTIONS) return
        val syncNotifications = GlobalContext.get().get<SyncReservationNotificationsUseCaseContract>()
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                syncNotifications()
            } finally {
                pendingResult.finish()
            }
        }
    }

    private companion object {
        val ACTIONS =
            setOf(
                Intent.ACTION_BOOT_COMPLETED,
                Intent.ACTION_MY_PACKAGE_REPLACED,
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED
            )
    }
}
