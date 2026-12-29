package dev.seabat.cop

import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.window.ComposeUIViewController
import dev.seabat.cop.ui.App

@Suppress("ktlint:standard:function-naming")
fun MainViewController() =
    ComposeUIViewController(
        // キーボードを避ける処理は画面側の imePadding で行う。両方が動くと、画面が二重にずれる
        configure = { onFocusBehavior = OnFocusBehavior.DoNothing }
    ) { App() }
