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

    /** お店の保存。画像を作っている間は [RunStatus.Loading] のままで、[RunStatus.Success] になったら画面を閉じる */
    val saveStatus: StateFlow<RunStatus<Long>>

    /** お店の URL のページから画像を作る処理。作らないときは null */
    val pageCapture: StateFlow<ShopPageCapture?>

    /** 入力内容を変える。[update] には最新の入力内容を渡す */
    fun updateForm(update: (ShopForm) -> ShopForm)

    /** 選んだ写真・撮影した写真を取り込む */
    fun importImage(imageBytes: ByteArray)

    fun importImageFromUrl(url: String)

    fun removeImage()

    /** お店を保存する。画像がなくお店の URL があれば、続けて [pageCapture] で画像を作る */
    fun save()

    /** ページから作った画像を、保存済みのお店に付ける */
    fun onPageCaptured(imageBytes: ByteArray)

    fun onPageCaptureFailed(message: String)

    /** 画像を付けずに終える。作るのをやめたときと、作れなかった知らせを閉じたときに呼ぶ */
    fun finishWithoutImage()
}
