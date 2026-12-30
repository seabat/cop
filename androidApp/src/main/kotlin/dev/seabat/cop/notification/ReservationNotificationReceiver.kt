package dev.seabat.cop.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.seabat.cop.MainActivity
import dev.seabat.cop.R
import dev.seabat.cop.data.datasource.AndroidReservationNotificationDataSource
import dev.seabat.cop.data.datasource.ReservationAlarm

/** 予約の通知を出す */
class ReservationNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReservationAlarm.ACTION) return
        val key = intent.getStringExtra(ReservationAlarm.EXTRA_KEY) ?: return
        // 同じ通知のもう1つのアラームで、2回出さないようにする
        ReservationAlarm.cancel(context, key)

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        val channelName = context.getString(R.string.reservation_notification_channel)
        notificationManager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, channelName, NotificationManager.IMPORTANCE_HIGH)
        )
        val body = intent.getStringExtra(ReservationAlarm.EXTRA_BODY)
        val notification =
            Notification
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(intent.getStringExtra(ReservationAlarm.EXTRA_TITLE))
                .setContentText(body)
                .setStyle(Notification.BigTextStyle().bigText(body))
                .setContentIntent(createContentIntent(context, key, intent))
                .setAutoCancel(true)
                // 2つのアラームが同時に届くと取り消しが間に合わず、2回出すことがあるため、音は1回だけにする
                .setOnlyAlertOnce(true)
                .build()
        // 通知が許可されていなければ、何も表示されない
        notificationManager.notify(key, AndroidReservationNotificationDataSource.NOTIFICATION_ID, notification)
    }

    private fun createContentIntent(context: Context, key: String, intent: Intent): PendingIntent {
        val reservationId = intent.getLongExtra(ReservationAlarm.EXTRA_RESERVATION_ID, 0)
        val activityIntent =
            Intent(context, MainActivity::class.java)
                .setIdentifier(key)
                .putExtra(MainActivity.EXTRA_RESERVATION_ID, reservationId)
                // 開いているアプリの画面を作り直さず、onNewIntent で受け取る
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getActivity(context, 0, activityIntent, flags)
    }

    private companion object {
        const val CHANNEL_ID = "reservation"
    }
}
