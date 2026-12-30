package dev.seabat.cop

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.seabat.cop.ui.App
import dev.seabat.cop.ui.notification.ReservationOpenRequest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // 画面の回転などで作り直されたときは、同じ予約をもう一度開かない
        if (savedInstanceState == null) openReservation(intent)

        setContent {
            App()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openReservation(intent)
    }

    /** 予約の通知から開かれたら、その予約の詳細を開く */
    private fun openReservation(intent: Intent) {
        // 最近使ったアプリから開き直すと、前に使った通知の Intent がもう一度届く
        if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return
        if (!intent.hasExtra(EXTRA_RESERVATION_ID)) return
        ReservationOpenRequest.request(intent.getLongExtra(EXTRA_RESERVATION_ID, 0))
    }

    companion object {
        const val EXTRA_RESERVATION_ID = "reservationId"
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
