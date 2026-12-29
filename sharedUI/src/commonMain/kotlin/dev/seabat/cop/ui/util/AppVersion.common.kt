package dev.seabat.cop.ui.util

import androidx.compose.runtime.Composable

/** 利用者に見せるアプリのバージョン（例: 1.0.0）。取得できなければ空文字 */
@Composable
expect fun rememberAppVersion(): String
