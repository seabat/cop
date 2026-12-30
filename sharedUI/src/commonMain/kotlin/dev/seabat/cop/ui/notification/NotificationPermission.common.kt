package dev.seabat.cop.ui.notification

import androidx.compose.runtime.Composable

/**
 * 通知の許可を求める。一度答えていれば、もう求めない
 *
 * @param onFinished 答え終わったら、許可されてもされなくても呼ぶ。求める必要がなければすぐに呼ぶ
 * @return 許可を求める関数
 */
@Composable
expect fun rememberNotificationPermissionRequest(onFinished: () -> Unit): () -> Unit
