package dev.seabat.cop.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

private val REFRESH_INTERVAL = 30.seconds

/** 画面を表示したときと、表示している間は30秒ごとに [onRefresh] を呼ぶ。今の日時で変わる表示を更新するために使う */
@Composable
fun RefreshEffect(onRefresh: () -> Unit) {
    val currentOnRefresh by rememberUpdatedState(onRefresh)
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                currentOnRefresh()
                delay(REFRESH_INTERVAL)
            }
        }
    }
}
