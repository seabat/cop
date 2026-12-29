package dev.seabat.cop.ui.screens.sweets.edit

import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.ui.media.ImageInputState
import kotlinx.coroutines.flow.StateFlow

interface SweetsEditViewModelContract {
    val form: StateFlow<SweetsForm>
    val image: StateFlow<ImageInputState>

    /** 登録済みのお店。店名の候補に使う */
    val shops: StateFlow<List<Shop>>

    /** 選べる種類 */
    val categories: StateFlow<List<Category>>

    /** 編集するスイーツの読み込み。新しく登録するときは最初から [RunStatus.Success] */
    val loadStatus: StateFlow<RunStatus<Unit>>

    /** 画像の取り込み */
    val importStatus: StateFlow<RunStatus<Unit>>

    val saveStatus: StateFlow<RunStatus<Long>>

    /** 入力内容を変える。[update] には最新の入力内容を渡す */
    fun updateForm(update: (SweetsForm) -> SweetsForm)

    /** 選んだ写真・撮影した写真を取り込む */
    fun importImage(imageBytes: ByteArray)

    fun importImageFromUrl(url: String)

    fun removeImage()

    fun save()
}
