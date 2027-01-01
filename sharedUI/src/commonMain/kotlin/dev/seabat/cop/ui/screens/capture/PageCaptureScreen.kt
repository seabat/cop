package dev.seabat.cop.ui.screens.capture

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.chevron_left_24px
import cop.sharedui.generated.resources.link_24px
import cop.sharedui.generated.resources.page_shot_error_capture
import cop.sharedui.generated.resources.page_shot_error_load
import cop.sharedui.generated.resources.page_shot_error_navigation
import cop.sharedui.generated.resources.page_shot_error_resend
import cop.sharedui.generated.resources.page_shot_error_resend_move
import cop.sharedui.generated.resources.page_shot_previous
import cop.sharedui.generated.resources.page_shot_range_down
import cop.sharedui.generated.resources.page_shot_range_full
import cop.sharedui.generated.resources.page_shot_range_half
import cop.sharedui.generated.resources.page_shot_range_up
import cop.sharedui.generated.resources.page_shot_reload
import cop.sharedui.generated.resources.page_shot_take
import cop.sharedui.generated.resources.page_shot_title
import cop.sharedui.generated.resources.page_shot_trim
import cop.sharedui.generated.resources.refresh_24px
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.CaptureRangeOverlay
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.ShutterOverlay
import dev.seabat.cop.ui.components.ShutterState
import dev.seabat.cop.ui.media.BlockedAction
import dev.seabat.cop.ui.media.CaptureRange
import dev.seabat.cop.ui.media.CapturedWebPage
import dev.seabat.cop.ui.media.ManualCaptureState
import dev.seabat.cop.ui.media.ManualWebPageCapturer
import dev.seabat.cop.ui.media.PageLoadFailure
import dev.seabat.cop.ui.media.WebPageView
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** 読み上げの操作で、1回に撮影範囲を動かす量 */
private const val RANGE_STEP = 0.1f

/**
 * Web ページを操作し、見えている範囲を画像にする画面
 *
 * どの記録の画像かは知らず、撮った画像とそのページの URL を [onCaptured] で返すだけにする
 *
 * @param url 最初に開くページ。`https://` で始まる URL
 */
@NavDestination(route = Screen.PageCapture::class)
@Composable
fun PageCaptureScreen(
    url: String,
    onBackClick: () -> Unit,
    onCaptured: (CapturedWebPage) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnCaptured by rememberUpdatedState(onCaptured)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var loadCount by remember { mutableIntStateOf(0) }
    val shutter = remember { ShutterState() }
    val capturer =
        remember(url, lifecycle, loadCount) {
            ManualWebPageCapturer(lifecycle.currentStateFlow, shutter::play) { currentOnCaptured(it) }
        }
    val state by capturer.state.collectAsStateWithLifecycle()
    var range by remember { mutableStateOf(CaptureRange.Full) }

    PageCaptureContent(
        state = state,
        range = range,
        shutter = shutter,
        onBackClick = onBackClick,
        onReloadClick = {
            // ページの表示が使えないときだけ、WebView を作り直して最初のページから開く
            if (state.loadFailure == PageLoadFailure.PAGE_LOST) loadCount++ else capturer.reload()
        },
        onPreviousClick = capturer::goBack,
        onRangeChange = { change -> range = change(range) },
        onCaptureClick = { capturer.capture(range) },
        modifier = modifier
    ) { pageModifier ->
        WebPageView(url = url, controller = capturer, isOperable = true, modifier = pageModifier)
    }
}

/**
 * @param onRangeChange 今の撮影範囲を受け取って、新しい範囲を返す処理を渡す
 * @param page ページの表示。プレビューでは WebView を使えないため、差し替えられるようにしている
 */
@Composable
private fun PageCaptureContent(
    state: ManualCaptureState,
    onBackClick: () -> Unit,
    onReloadClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onCaptureClick: () -> Unit,
    modifier: Modifier = Modifier,
    range: CaptureRange = CaptureRange.Full,
    shutter: ShutterState = remember { ShutterState() },
    onRangeChange: ((CaptureRange) -> CaptureRange) -> Unit = {},
    page: @Composable (Modifier) -> Unit
) {
    Column(modifier = modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
        AppBar(title = stringResource(Res.string.page_shot_title), onBackClick = onBackClick)
        PageControlBar(state = state, onPreviousClick = onPreviousClick, onReloadClick = onReloadClick)
        val loadErrorMessage =
            stringResource(
                when (state.blockedAction) {
                    BlockedAction.RELOAD -> Res.string.page_shot_error_resend
                    BlockedAction.RESEND -> Res.string.page_shot_error_resend_move
                    BlockedAction.NAVIGATION -> Res.string.page_shot_error_navigation
                    null -> Res.string.page_shot_error_load
                }
            )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // ページの表示を外すことで、最初から開き直すときに WebView を作り直す
            if (state.loadFailure != PageLoadFailure.PAGE_LOST) page(Modifier.fillMaxSize())
            // Android は画面に出ている内容をそのまま写すため、ページの上に重ねるのは、撮影できないこの間と、
            // 撮影範囲の外、撮り終えた後のシャッターだけにする。
            // ページの表示を外さずに隠すのは、履歴を残して前のページに戻れるようにするため
            if (state.isPageHidden) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    EmptyState(
                        icon = Res.drawable.link_24px,
                        message = loadErrorMessage,
                        actionLabel = if (state.canReload) stringResource(Res.string.page_shot_reload) else null,
                        onActionClick = onReloadClick
                    )
                }
            } else if (range != CaptureRange.Full) {
                CaptureRangeOverlay(
                    range = range,
                    // 撮影中に動かすと、見えている範囲と撮れた画像が食い違う
                    onMove = { delta -> if (!state.isCapturing) onRangeChange { it.movedBy(delta) } }
                )
            }
            ShutterOverlay(state = shutter, range = range)
        }
        val isPageKept = state.loadFailure == PageLoadFailure.PAGE_KEPT
        if (isPageKept || state.isMoveBlocked) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp)
            ) {
                Text(
                    text = loadErrorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                // 移動や読み直しをやめただけなら、読み込めなかったページはない
                if (isPageKept) {
                    TextButton(
                        onClick = onReloadClick,
                        enabled = !state.isCapturing,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(Res.string.page_shot_reload))
                    }
                }
            }
        }
        if (state.isCaptureFailed) {
            Text(
                text = stringResource(Res.string.page_shot_error_capture),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp)
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            TrimButton(
                range = range,
                onRangeChange = onRangeChange,
                enabled = !state.isCapturing,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onCaptureClick,
                enabled = state.canCapture,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) {
                Text(stringResource(Res.string.page_shot_take))
            }
        }
    }
}

/**
 * 押すたびに、撮影範囲を「見えている範囲の全て」と「横幅は同じで縦幅が半分」で切り替えるボタン
 *
 * 読み上げを使う人はページの上のドラッグをしにくいため、範囲の移動もこのボタンの操作として選べるようにする
 */
@Composable
private fun TrimButton(
    range: CaptureRange,
    onRangeChange: ((CaptureRange) -> CaptureRange) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val isFull = range == CaptureRange.Full
    val rangeDescription =
        stringResource(if (isFull) Res.string.page_shot_range_full else Res.string.page_shot_range_half)
    val upLabel = stringResource(Res.string.page_shot_range_up)
    val downLabel = stringResource(Res.string.page_shot_range_down)

    fun moveAction(label: String, delta: Float) =
        CustomAccessibilityAction(label) {
            onRangeChange { it.movedBy(delta) }
            true
        }

    OutlinedButton(
        onClick = { onRangeChange { if (it == CaptureRange.Full) CaptureRange.Half else CaptureRange.Full } },
        enabled = enabled,
        modifier =
            modifier.heightIn(min = 48.dp).semantics {
                stateDescription = rangeDescription
                if (!isFull && enabled) {
                    customActions = listOf(moveAction(upLabel, -RANGE_STEP), moveAction(downLabel, RANGE_STEP))
                }
            }
    ) {
        Text(stringResource(Res.string.page_shot_trim))
    }
}

/** ページを操作するバー。ページやタイトルと見分けられるように、タブバーと同じ色の面にする */
@Composable
private fun PageControlBar(
    state: ManualCaptureState,
    onPreviousClick: () -> Unit,
    onReloadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column {
            Row(modifier = Modifier.padding(horizontal = 4.dp)) {
                // 戻れるページがあるかは、ページ内の JavaScript による移動で変わっても知らされないため、押せるままにする
                IconButton(
                    onClick = onPreviousClick,
                    enabled = state.loadFailure != PageLoadFailure.PAGE_LOST && !state.isCapturing,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.chevron_left_24px),
                        contentDescription = stringResource(Res.string.page_shot_previous)
                    )
                }
                IconButton(
                    onClick = onReloadClick,
                    enabled = state.canRefresh,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.refresh_24px),
                        contentDescription = stringResource(Res.string.page_shot_reload)
                    )
                }
            }
            // 読み込みが終わったときにページの大きさが変わらないよう、高さを空けておく
            Box(modifier = Modifier.fillMaxWidth().height(4.dp)) {
                if (state.isLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@NavPreview(route = Screen.PageCapture::class, primary = true)
@Preview
@Composable
fun PageCaptureScreenPreview() {
    CopTheme {
        PageCaptureContent(
            state = ManualCaptureState(isVisible = true),
            onBackClick = {},
            onReloadClick = {},
            onPreviousClick = {},
            onCaptureClick = {}
        ) { pageModifier ->
            Box(modifier = pageModifier.background(MaterialTheme.colorScheme.surfaceContainerHigh))
        }
    }
}

@Preview
@Composable
private fun PageCaptureScreenTrimmedPreview() {
    CopTheme {
        PageCaptureContent(
            state = ManualCaptureState(isLoading = false, isVisible = true),
            range = CaptureRange.Half.movedBy(0.2f),
            onBackClick = {},
            onReloadClick = {},
            onPreviousClick = {},
            onCaptureClick = {}
        ) { pageModifier ->
            Box(modifier = pageModifier.background(MaterialTheme.colorScheme.surfaceContainerHigh))
        }
    }
}

@Preview
@Composable
private fun PageCaptureScreenLoadFailedPreview() {
    CopTheme {
        PageCaptureContent(
            state = ManualCaptureState(isLoading = false, loadFailure = PageLoadFailure.PAGE_LOST),
            onBackClick = {},
            onReloadClick = {},
            onPreviousClick = {},
            onCaptureClick = {}
        ) {}
    }
}

@Preview
@Composable
private fun PageCaptureScreenNavigationFailedPreview() {
    CopTheme {
        PageCaptureContent(
            state =
                ManualCaptureState(
                    isLoading = false,
                    isVisible = true,
                    loadFailure = PageLoadFailure.PAGE_REPLACED,
                    blockedAction = BlockedAction.NAVIGATION
                ),
            onBackClick = {},
            onReloadClick = {},
            onPreviousClick = {},
            onCaptureClick = {}
        ) {}
    }
}

@Preview
@Composable
private fun PageCaptureScreenPageKeptPreview() {
    CopTheme {
        PageCaptureContent(
            state = ManualCaptureState(isLoading = false, isVisible = true, loadFailure = PageLoadFailure.PAGE_KEPT),
            onBackClick = {},
            onReloadClick = {},
            onPreviousClick = {},
            onCaptureClick = {}
        ) { pageModifier ->
            Box(modifier = pageModifier.background(MaterialTheme.colorScheme.surfaceContainerHigh))
        }
    }
}

@Preview
@Composable
private fun PageCaptureScreenResendBlockedPreview() {
    CopTheme {
        PageCaptureContent(
            state = ManualCaptureState(isLoading = false, isVisible = true, blockedAction = BlockedAction.RESEND),
            onBackClick = {},
            onReloadClick = {},
            onPreviousClick = {},
            onCaptureClick = {}
        ) { pageModifier ->
            Box(modifier = pageModifier.background(MaterialTheme.colorScheme.surfaceContainerHigh))
        }
    }
}

@Preview
@Composable
private fun PageCaptureScreenNavigationBlockedPreview() {
    CopTheme {
        PageCaptureContent(
            state = ManualCaptureState(isLoading = false, isVisible = true, blockedAction = BlockedAction.NAVIGATION),
            onBackClick = {},
            onReloadClick = {},
            onPreviousClick = {},
            onCaptureClick = {}
        ) { pageModifier ->
            Box(modifier = pageModifier.background(MaterialTheme.colorScheme.surfaceContainerHigh))
        }
    }
}
