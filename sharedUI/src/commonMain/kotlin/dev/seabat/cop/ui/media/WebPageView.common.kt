package dev.seabat.cop.ui.media

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Web ページを表示し、[controller] が決めた時点で、見えている範囲を画像にする
 *
 * @param url `https://` で始まる URL
 * @param isOperable ページを操作できるようにするか。操作できるときは、エラーのページ（ログインを求めるページなど）も
 * 読み込みの失敗にせず、そのまま見せる
 */
@Composable
expect fun WebPageView(
    url: String,
    controller: WebPageController,
    isOperable: Boolean,
    modifier: Modifier = Modifier
)
