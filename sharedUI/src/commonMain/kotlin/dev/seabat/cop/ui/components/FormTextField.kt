package dev.seabat.cop.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType

/** [FormTextField] の文字を、候補を選んだときなどに外から差し替えるための状態 */
@Stable
class FormTextState(
    initialText: String
) {
    internal var initialText by mutableStateOf(initialText)
        private set
    internal var version by mutableIntStateOf(0)
        private set

    // 入力欄の文字は入力欄自身が持つため、入力欄を作り直して文字を入れる
    fun replace(text: String) {
        initialText = text
        version++
    }
}

@Composable
fun rememberFormTextState(initialText: String): FormTextState = remember { FormTextState(initialText) }

/** 登録画面の文字の入力欄。文字を [state] から差し替えられる */
@Composable
fun FormTextField(
    state: FormTextState,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    key(state.version) {
        FormTextField(
            initialValue = state.initialText,
            onValueChange = onValueChange,
            label = label,
            modifier = modifier,
            keyboardType = keyboardType
        )
    }
}

/**
 * 登録画面の文字の入力欄
 *
 * 入力中の文字は、この入力欄が持つ。ViewModel の StateFlow から戻る値は1拍遅れるため、それを表示すると、
 * iOS で日本語の変換を確定したときに文字が消える
 *
 * @param initialValue 最初に表示する文字。表示した後に変えても反映しない
 * @param filter 入力した文字を、使える文字だけに直す
 */
@Composable
fun FormTextField(
    initialValue: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    isSingleLine: Boolean = true,
    filter: (String) -> String = { it }
) {
    var value by remember { mutableStateOf(initialValue) }

    OutlinedTextField(
        value = value,
        onValueChange = {
            value = filter(it)
            onValueChange(value)
        },
        label = { Text(label) },
        singleLine = isSingleLine,
        minLines = if (isSingleLine) 1 else 3,
        keyboardOptions =
            KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = if (isSingleLine) ImeAction.Next else ImeAction.Default
            ),
        modifier = modifier.fillMaxWidth()
    )
}
