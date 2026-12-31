package dev.seabat.cop.ui.media

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ページの撮影画面で撮った画像を、撮影画面を開いた画面に渡す
 *
 * 数MB になることがあり、OS が画面の状態を保存するときの上限を超えうるため、SavedStateHandle は使わない
 */
object PageCaptureResult {
    private val _image = MutableStateFlow<ByteArray?>(null)

    /** 撮った画像。なければ null */
    val image: StateFlow<ByteArray?> = _image.asStateFlow()

    fun set(imageBytes: ByteArray) {
        _image.value = imageBytes
    }

    /** 受け取ったときと、撮影画面を開くときに呼ぶ。開くときに消すのは、前の画像を別の記録に入れないため */
    fun clear() {
        _image.value = null
    }
}
