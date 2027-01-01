package dev.seabat.cop.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.done
import cop.sharedui.generated.resources.save
import cop.sharedui.generated.resources.shop_name
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.stringResource

/**
 * 登録・編集画面の、スクロールする入力欄と、下に固定した「保存」ボタン
 *
 * 入力の途中で誤って押さないよう、キーボードが出ている間は「保存」を出さず、代わりにキーボードを閉じる「完了」を出す。
 * 改行のある欄や iOS の数字のキーボードには、閉じるキーがないため。入力欄の外をタップしても閉じられる
 *
 * @param saveError 保存に失敗した理由。null なら出さない
 */
@Composable
fun EditFormLayout(
    canSave: Boolean,
    saveError: String?,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val focusManager = LocalFocusManager.current
    val ime = WindowInsets.ime
    val density = LocalDensity.current
    val isKeyboardVisible by remember(ime, density) { derivedStateOf { ime.getBottom(density) > 0 } }

    Column(modifier = modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier =
                Modifier
                    .weight(1f)
                    .pointerInput(focusManager) { detectTapGestures { focusManager.clearFocus() } }
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            content = content
        )
        if (isKeyboardVisible) {
            TextButton(
                onClick = { focusManager.clearFocus() },
                modifier = Modifier.align(Alignment.End).padding(horizontal = 16.dp).heightIn(min = 48.dp)
            ) {
                Text(stringResource(Res.string.done))
            }
        } else {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                if (saveError != null) {
                    Text(
                        text = saveError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Button(
                    onClick = onSaveClick,
                    enabled = canSave,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(stringResource(Res.string.save))
                }
            }
        }
    }
}

@Preview
@Composable
private fun EditFormLayoutPreview() {
    CopTheme {
        EditFormLayout(canSave = true, saveError = null, onSaveClick = {}) {
            FormTextField(initialValue = "", onValueChange = {}, label = stringResource(Res.string.shop_name))
        }
    }
}
