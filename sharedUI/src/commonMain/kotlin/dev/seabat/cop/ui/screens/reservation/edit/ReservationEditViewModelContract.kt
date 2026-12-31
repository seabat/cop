package dev.seabat.cop.ui.screens.reservation.edit

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.ui.media.ImageInputState
import kotlinx.coroutines.flow.StateFlow

interface ReservationEditViewModelContract {
    val form: StateFlow<ReservationForm>

    /** 予約画面を撮った画像 */
    val image: StateFlow<ImageInputState>

    /** 撮った画像の変換の状態 */
    val importStatus: StateFlow<RunStatus<Unit>>

    /** 登録済みのお店。店名の候補と、電話番号の自動入力に使う */
    val shops: StateFlow<List<Shop>>

    /** 登録済みのスイーツ。スイーツ名の候補と、URL の自動入力、撮影するページに使う */
    val sweets: StateFlow<List<Sweets>>

    /** 編集する予約の読み込み。新しく登録するときは最初から [RunStatus.Success] */
    val loadStatus: StateFlow<RunStatus<Unit>>

    val saveStatus: StateFlow<RunStatus<Long>>

    /** 入力内容を変える。[update] には最新の入力内容を渡す */
    fun updateForm(update: (ReservationForm) -> ReservationForm)

    /** 撮った画像を、予約に付ける画像にする。前の画像は差し替える */
    fun importImage(imageBytes: ByteArray)

    fun removeImage()

    fun save()
}
