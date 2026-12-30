package dev.seabat.cop.data.datasource

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dev.seabat.cop.domain.model.ReservationNotification
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.toInstant
import kotlin.time.Duration.Companion.minutes

/**
 * 予約の通知を出す時刻に、[ACTION] のブロードキャストを受け取るためのアラーム
 *
 * 正確なアラームの許可を使わずに数分のずれに収めるため、1つの通知に2つのアラームを登録する。
 * 先に届いたほうを受け取ったら、[cancel] でもう片方を取り消す
 */
object ReservationAlarm {
    const val ACTION = "dev.seabat.cop.action.RESERVATION_NOTIFICATION"
    const val EXTRA_KEY = "key"
    const val EXTRA_RESERVATION_ID = "reservationId"
    const val EXTRA_TITLE = "title"
    const val EXTRA_BODY = "body"

    /** ずれは10分までだが、端末の休止中（Doze）は届かないアラーム */
    private const val TYPE_WINDOW = "window"

    /** 端末の休止中も届くが、ずれが大きくなることがあるアラーム */
    private const val TYPE_IDLE = "idle"

    /** OS が認める、いちばん短い幅 */
    private val WINDOW = 10.minutes

    fun set(context: Context, notification: ReservationNotification) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val timeZone = TimeZoneContext.System.currentTimeZone()
        // 夏時間の切り替わりで存在しない時刻や2回ある時刻は、切り替わる前の時差で計算する
        val instant = notification.dateTime.toInstant(timeZone, TransitionHandler.USE_OFFSET_BEFORE)
        val triggerAt = instant.toEpochMilliseconds()
        alarmManager.setWindow(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            WINDOW.inWholeMilliseconds,
            createPendingIntent(context, notification, TYPE_WINDOW)
        )
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            createPendingIntent(context, notification, TYPE_IDLE)
        )
    }

    fun cancel(context: Context, key: String) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        listOf(TYPE_WINDOW, TYPE_IDLE).forEach { type ->
            val flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            PendingIntent.getBroadcast(context, 0, createIntent(context, key, type), flags)?.let {
                alarmManager.cancel(it)
                it.cancel()
            }
        }
    }

    private fun createPendingIntent(context: Context, notification: ReservationNotification, type: String): PendingIntent {
        val intent =
            createIntent(context, notification.key, type)
                .putExtra(EXTRA_KEY, notification.key)
                .putExtra(EXTRA_RESERVATION_ID, notification.reservationId)
                .putExtra(EXTRA_TITLE, notification.title)
                .putExtra(EXTRA_BODY, notification.body)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, 0, intent, flags)
    }

    /** extra は PendingIntent の区別に使われないため、identifier で区別する */
    private fun createIntent(context: Context, key: String, type: String) =
        Intent(ACTION).setPackage(context.packageName).setIdentifier("${key}_$type")
}
