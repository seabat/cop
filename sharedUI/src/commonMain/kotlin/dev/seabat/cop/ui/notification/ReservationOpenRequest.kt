package dev.seabat.cop.ui.notification

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 通知のタップを、画面遷移に伝える。通知からアプリを起動したときは、画面ができるまで待たせておく */
object ReservationOpenRequest {
    private val _reservationId = MutableStateFlow<Long?>(null)

    /** 開いてほしい予約の ID。なければ null */
    val reservationId: StateFlow<Long?> = _reservationId.asStateFlow()

    fun request(reservationId: Long) {
        _reservationId.value = reservationId
    }

    /** 開き終わったら呼ぶ */
    fun clear() {
        _reservationId.value = null
    }
}
