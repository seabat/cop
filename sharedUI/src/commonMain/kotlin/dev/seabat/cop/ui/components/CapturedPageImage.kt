package dev.seabat.cop.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage

/**
 * Web ページを撮った画像。文字が切れないよう、横幅に合わせて全体を表示する
 *
 * 高さを画像の比率で決めるため、縦にスクロールする中に置く
 *
 * @param image 端末内のファイルのパス、または画像のデータ
 */
@Composable
fun CapturedPageImage(image: Any, contentDescription: String, modifier: Modifier = Modifier) {
    AsyncImage(
        model = image,
        contentDescription = contentDescription,
        contentScale = ContentScale.FillWidth,
        modifier = modifier.fillMaxWidth()
    )
}
