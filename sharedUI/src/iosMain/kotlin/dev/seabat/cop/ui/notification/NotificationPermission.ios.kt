package dev.seabat.cop.ui.notification

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@Composable
actual fun rememberNotificationPermissionRequest(onFinished: () -> Unit): () -> Unit {
    val currentOnFinished by rememberUpdatedState(onFinished)
    return remember {
        {
            // 一度答えていれば、OS は画面を出さずに結果だけを返す
            UNUserNotificationCenter
                .currentNotificationCenter()
                .requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { _, _ ->
                    // メイン以外のスレッドで呼ばれる
                    dispatch_async(dispatch_get_main_queue()) { currentOnFinished() }
                }
        }
    }
}
