package dev.seabat.cop.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.suggestion_with_detail
import org.jetbrains.compose.resources.stringResource

/** [SuggestTextField] の文字を、候補を選んだときなどに外から差し替えるための状態 */
@Stable
class SuggestTextState(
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
fun rememberSuggestTextState(initialText: String): SuggestTextState = remember { SuggestTextState(initialText) }

/**
 * 候補
 *
 * @property detail 同じ名前の候補を見分けるための補足。なければ空文字
 */
data class Suggestion(
    val id: Long,
    val name: String,
    val detail: String
)

/**
 * 登録済みの名前を候補として下に並べる入力欄
 *
 * @param hint 候補の下に出す案内。null なら出さない
 * @param onSelect 選んだ候補の ID を渡す。入力欄の文字は選んだ名前に変わる
 */
@Composable
fun SuggestTextField(
    state: SuggestTextState,
    label: String,
    suggestions: List<Suggestion>,
    hint: String?,
    onValueChange: (String) -> Unit,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    // 入力欄だけでなく候補と案内も、キーボードに隠れない位置まで動かす
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    var isFocused by remember { mutableStateOf(false) }
    val imeHeight = WindowInsets.ime.getBottom(LocalDensity.current)
    LaunchedEffect(isFocused, imeHeight, suggestions.isEmpty(), hint == null) {
        if (isFocused) bringIntoViewRequester.bringIntoView()
    }

    Column(
        modifier =
            modifier
                .bringIntoViewRequester(bringIntoViewRequester)
                .onFocusChanged { isFocused = it.hasFocus }
    ) {
        key(state.version) {
            FormTextField(initialValue = state.initialText, onValueChange = onValueChange, label = label)
        }
        if (suggestions.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = suggestions, key = { it.id }) { suggestion ->
                    SuggestionChip(
                        onClick = {
                            state.replace(suggestion.name)
                            onSelect(suggestion.id)
                        },
                        label = {
                            Text(
                                if (suggestion.detail.isEmpty()) {
                                    suggestion.name
                                } else {
                                    stringResource(Res.string.suggestion_with_detail, suggestion.name, suggestion.detail)
                                }
                            )
                        }
                    )
                }
            }
        }
        if (hint != null) {
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
