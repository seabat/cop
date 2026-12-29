package dev.seabat.cop.ui.screens.shop.edit

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.ui.media.ImageInputState
import kotlinx.coroutines.flow.StateFlow

interface ShopEditViewModelContract {
    val form: StateFlow<ShopForm>
    val image: StateFlow<ImageInputState>

    /** 編集するお店の読み込み。新しく登録するときは最初から [RunStatus.Success] */
    val loadStatus: StateFlow<RunStatus<Unit>>

    /** 画像の取り込み */
    val importStatus: StateFlow<RunStatus<Unit>>

    val saveStatus: StateFlow<RunStatus<Long>>

    /** 入力内容を変える。[update] には最新の入力内容を渡す */
    fun updateForm(update: (ShopForm) -> ShopForm)

    /** 選んだ写真・撮影した写真を取り込む */
    fun importImage(imageBytes: ByteArray)

    fun importImageFromUrl(url: String)

    fun removeImage()

    fun save()
}
