package dev.seabat.cop.ui.notification

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

@Composable
actual fun rememberNotificationPermissionRequest(onFinished: () -> Unit): () -> Unit {
    val activity = LocalActivity.current
    val currentOnFinished by rememberUpdatedState(onFinished)
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { currentOnFinished() }

    return remember(activity, launcher) {
        {
            // Android 12 以下には、通知の許可がない
            val canRequest =
                activity != null &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED &&
                    // 一度断られていると true になる
                    !activity.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
            if (canRequest) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                currentOnFinished()
            }
        }
    }
}
