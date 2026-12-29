package dev.seabat.cop.ui.media

import androidx.compose.runtime.Composable

/** 撮影できなかった理由 */
enum class CameraError {
    PERMISSION_DENIED,
    UNAVAILABLE,
    READ_FAILED
}

/**
 * OS 標準のカメラで1枚撮影する。撮影をやめたときは何も呼ばない
 *
 * @return カメラを開く関数
 */
@Composable
expect fun rememberCameraLauncher(onResult: (ByteArray) -> Unit, onError: (CameraError) -> Unit): () -> Unit
