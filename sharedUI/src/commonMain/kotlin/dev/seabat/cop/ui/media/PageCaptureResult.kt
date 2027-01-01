package dev.seabat.cop.ui.media

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ページの撮影画面で撮ったページ（画像と URL）を、撮影画面を開いた画面に渡す
 *
 * 画像は数MB になることがあり、OS が画面の状態を保存するときの上限を超えうるため、SavedStateHandle は使わない
 */
object PageCaptureResult {
    private val _page = MutableStateFlow<CapturedWebPage?>(null)

    /** 撮ったページ。なければ null */
    val page: StateFlow<CapturedWebPage?> = _page.asStateFlow()

    fun set(page: CapturedWebPage) {
        _page.value = page
    }

    /** 受け取ったときと、撮影画面を開くときに呼ぶ。開くときに消すのは、前に撮ったページを別の記録に入れないため */
    fun clear() {
        _page.value = null
    }
}
