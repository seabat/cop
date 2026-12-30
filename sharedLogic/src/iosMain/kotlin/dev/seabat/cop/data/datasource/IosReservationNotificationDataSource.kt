package dev.seabat.cop.data.datasource

import dev.seabat.cop.domain.model.ReservationNotification
import dev.seabat.cop.domain.util.logd
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

/** 通知が許可されていなければ登録に失敗する。許可された後の [sync] で登録される */
class IosReservationNotificationDataSource : ReservationNotificationDataSourceContract {
    override suspend fun sync(upcoming: List<ReservationNotification>, passedKeys: Set<String>) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.removeAllPendingNotificationRequests()
        upcoming.forEach { notification ->
            center.addNotificationRequest(createRequest(notification)) { error ->
                if (error != null) logd(message = "通知を登録できませんでした: ${error.localizedDescription}")
            }
        }

        // すでに出ている通知も、予約がなくなったら消す
        val validKeys = upcoming.map { it.key } + passedKeys
        center.getDeliveredNotificationsWithCompletionHandler { delivered ->
            val keys = delivered.orEmpty().mapNotNull { (it as? UNNotification)?.request?.identifier }
            center.removeDeliveredNotificationsWithIdentifiers(keys - validKeys.toSet())
        }
    }

    private fun createRequest(notification: ReservationNotification): UNNotificationRequest {
        val content =
            UNMutableNotificationContent().apply {
                setTitle(notification.title)
                setBody(notification.body)
                setSound(UNNotificationSound.defaultSound)
                setUserInfo(mapOf<Any?, Any?>(KEY_RESERVATION_ID to notification.reservationId.toString()))
            }
        val trigger =
            UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(
                dateComponents = notification.dateTime.toDateComponents(),
                repeats = false
            )
        return UNNotificationRequest.requestWithIdentifier(notification.key, content, trigger)
    }

    private fun LocalDateTime.toDateComponents(): NSDateComponents {
        val source = this
        return NSDateComponents().apply {
            // 端末の暦が和暦などでも、西暦の年として扱う
            calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian!!)
            year = source.year.toLong()
            month = source.month.number.toLong()
            day = source.day.toLong()
            hour = source.hour.toLong()
            minute = source.minute.toLong()
        }
    }

    companion object {
        /** 通知の userInfo に入れる、予約の ID のキー */
        const val KEY_RESERVATION_ID = "reservationId"
    }
}
