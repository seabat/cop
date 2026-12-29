package dev.seabat.cop.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberAppVersion(): String {
    val context = LocalContext.current
    return remember(context) {
        // プレビューの描画ではパッケージの情報を取得できず、例外になることがある
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
    }
}
