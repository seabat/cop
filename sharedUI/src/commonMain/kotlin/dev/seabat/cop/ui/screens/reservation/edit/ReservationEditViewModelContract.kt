package dev.seabat.cop.ui.screens.reservation.edit

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import kotlinx.coroutines.flow.StateFlow

interface ReservationEditViewModelContract {
    val form: StateFlow<ReservationForm>

    /** 登録済みのお店。店名の候補と、電話番号の自動入力に使う */
    val shops: StateFlow<List<Shop>>

    /** 登録済みのスイーツ。スイーツ名の候補と、URL の自動入力に使う */
    val sweets: StateFlow<List<Sweets>>

    /** 編集する予約の読み込み。新しく登録するときは最初から [RunStatus.Success] */
    val loadStatus: StateFlow<RunStatus<Unit>>

    val saveStatus: StateFlow<RunStatus<Long>>

    /** 入力内容を変える。[update] には最新の入力内容を渡す */
    fun updateForm(update: (ReservationForm) -> ReservationForm)

    fun save()
}
