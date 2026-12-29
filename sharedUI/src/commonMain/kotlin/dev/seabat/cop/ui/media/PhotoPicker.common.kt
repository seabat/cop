package dev.seabat.cop.ui.media

import androidx.compose.runtime.Composable

/**
 * OS 標準の画面で写真を1枚選ぶ。選ぶのをやめたときは何も呼ばない
 *
 * OS の選択画面を使うため、写真へのアクセス許可は要らない
 *
 * @return 選択画面を開く関数
 */
@Composable
expect fun rememberPhotoPicker(onResult: (ByteArray) -> Unit, onError: () -> Unit): () -> Unit
