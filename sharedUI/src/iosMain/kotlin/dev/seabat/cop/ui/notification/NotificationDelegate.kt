package dev.seabat.cop.ui.notification

import dev.seabat.cop.data.datasource.IosReservationNotificationDataSource
import kotlinx.cinterop.ObjCSignatureOverride
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationPresentationOptionBanner
import platform.UserNotifications.UNNotificationPresentationOptionList
import platform.UserNotifications.UNNotificationPresentationOptionSound
import platform.UserNotifications.UNNotificationPresentationOptions
import platform.UserNotifications.UNNotificationResponse
import platform.UserNotifications.UNUserNotificationCenter
import platform.UserNotifications.UNUserNotificationCenterDelegateProtocol
import platform.darwin.NSObject

// UNUserNotificationCenter はデリゲートを弱参照で持つため、ここで保持する
private val notificationDelegate = NotificationDelegate()

/** 通知のタップを受け取れるようにする。通知から起動したときも受け取れるよう、アプリの起動が終わる前に Swift から呼ぶ */
fun setUpNotificationDelegate() {
    UNUserNotificationCenter.currentNotificationCenter().delegate = notificationDelegate
}

private class NotificationDelegate :
    NSObject(),
    UNUserNotificationCenterDelegateProtocol {
    /** アプリを開いている間も、通知を表示する */
    @ObjCSignatureOverride
    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        willPresentNotification: UNNotification,
        withCompletionHandler: (UNNotificationPresentationOptions) -> Unit
    ) {
        withCompletionHandler(
            UNNotificationPresentationOptionBanner or
                UNNotificationPresentationOptionList or
                UNNotificationPresentationOptionSound
        )
    }

    @ObjCSignatureOverride
    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        didReceiveNotificationResponse: UNNotificationResponse,
        withCompletionHandler: () -> Unit
    ) {
        val userInfo = didReceiveNotificationResponse.notification.request.content.userInfo
        (userInfo[IosReservationNotificationDataSource.KEY_RESERVATION_ID] as? String)
            ?.toLongOrNull()
            ?.let { ReservationOpenRequest.request(it) }
        withCompletionHandler()
    }
}
