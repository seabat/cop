package dev.seabat.cop.ui.screens.report.edit

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.ui.media.ImageInputState
import kotlinx.coroutines.flow.StateFlow

interface ReportEditViewModelContract {
    val form: StateFlow<ReportForm>
    val image: StateFlow<ImageInputState>

    /** 登録済みのお店。店名の候補に使う */
    val shops: StateFlow<List<Shop>>

    /** 登録済みのスイーツ。スイーツ名の候補に使う */
    val sweets: StateFlow<List<Sweets>>

    /** 編集するレポートか、元になる予約の読み込み。新しく登録するときは最初から [RunStatus.Success] */
    val loadStatus: StateFlow<RunStatus<Unit>>

    /** 画像の取り込み */
    val importStatus: StateFlow<RunStatus<Unit>>

    val saveStatus: StateFlow<RunStatus<Long>>

    /** 入力内容を変える。[update] には最新の入力内容を渡す */
    fun updateForm(update: (ReportForm) -> ReportForm)

    /** 選んだ写真・撮影した写真を取り込む */
    fun importImage(imageBytes: ByteArray)

    fun importImageFromUrl(url: String)

    fun removeImage()

    fun save()
}
