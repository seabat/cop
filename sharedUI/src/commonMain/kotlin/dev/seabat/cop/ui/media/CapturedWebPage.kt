package dev.seabat.cop.ui.media

/**
 * 撮った Web ページ
 *
 * @property imageBytes 見えている範囲の画像
 * @property url [imageBytes] に写っているページの URL。取得できなければ null
 */
class CapturedWebPage(
    val imageBytes: ByteArray,
    val url: String?
)
