package dev.seabat.cop.ui.screens.home

import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.StateFlow

interface HomeViewModelContract {
    val state: StateFlow<RunStatus<HomeState>>

    /** 今の日時で作り直す。日時を過ぎた予約が「レポート待ち」に移る */
    fun refresh()

    /** 統計を前の年に切り替える */
    fun showPreviousYear()

    /** 統計を次の年に切り替える */
    fun showNextYear()
}
