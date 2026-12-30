package dev.seabat.cop.ui.media

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Web ページを表示し、[capturer] が決めた時点で、見えている範囲を画像にする。ページは操作できない
 *
 * @param url `https://` で始まる URL
 */
@Composable
expect fun WebPageView(url: String, capturer: WebPageCapturer, modifier: Modifier = Modifier)
