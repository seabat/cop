package dev.seabat.cop.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.usecase.ObserveReservationsUseCaseContract
import dev.seabat.cop.domain.usecase.SyncReservationNotificationsUseCaseContract
import kotlinx.coroutines.launch

/** 予約の登録・変更・削除、レポートの保存、お店やスイーツの改名のどれでも、予約の一覧が変わるため通知を合わせ直す */
class AppViewModel(
    observeReservationsUseCase: ObserveReservationsUseCaseContract,
    private val syncReservationNotificationsUseCase: SyncReservationNotificationsUseCaseContract
) : ViewModel(),
    AppViewModelContract {
    init {
        viewModelScope.launch { observeReservationsUseCase().collect { syncReservationNotificationsUseCase() } }
    }

    override fun syncNotifications() {
        viewModelScope.launch { syncReservationNotificationsUseCase() }
    }
}
