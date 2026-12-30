package dev.seabat.cop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.page_capture_error_capture
import cop.sharedui.generated.resources.page_capture_error_load
import cop.sharedui.generated.resources.page_capture_error_timeout
import cop.sharedui.generated.resources.page_capture_message
import cop.sharedui.generated.resources.page_capture_skip
import dev.seabat.cop.ui.media.WebPageCaptureError
import dev.seabat.cop.ui.media.WebPageCapturer
import dev.seabat.cop.ui.media.WebPageView
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.stringResource

// 広い画面でも、スマートフォン向けの見た目で写すための上限
private val MAX_PAGE_WIDTH = 412.dp

// お店の詳細で画像を表示する比率に合わせる
private const val PAGE_ASPECT_RATIO = 4f / 3f

/**
 * Web ページから画像を作っている間の表示。ページの一番上の見えている範囲を画像にする
 *
 * @param url `https://` で始まる URL
 * @param onFailed 画像を作れなかった理由を渡す
 * @param onSkipClick 画像を作るのをやめる
 */
@Composable
fun WebPageCapturePanel(
    url: String,
    onCaptured: (ByteArray) -> Unit,
    onFailed: (String) -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val loadError = stringResource(Res.string.page_capture_error_load)
    val timeoutError = stringResource(Res.string.page_capture_error_timeout)
    val captureError = stringResource(Res.string.page_capture_error_capture)
    val currentOnCaptured by rememberUpdatedState(onCaptured)
    val currentOnError by rememberUpdatedState<(WebPageCaptureError) -> Unit> { error ->
        onFailed(
            when (error) {
                WebPageCaptureError.LOAD_FAILED -> loadError
                WebPageCaptureError.TIMEOUT -> timeoutError
                WebPageCaptureError.CAPTURE_FAILED -> captureError
            }
        )
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val capturer =
        remember(url, lifecycle) {
            WebPageCapturer(lifecycle.currentStateFlow, { currentOnCaptured(it) }, { currentOnError(it) })
        }

    CaptureProgress(onSkipClick = onSkipClick, modifier = modifier) { pageModifier ->
        WebPageView(url = url, controller = capturer, isOperable = false, modifier = pageModifier)
    }
}

/** @param page ページの表示。プレビューでは WebView を使えないため、差し替えられるようにしている */
@Composable
private fun CaptureProgress(
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier,
    page: @Composable (Modifier) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize().navigationBarsPadding()
    ) {
        // 見えている範囲だけが写るため、スクロールさせず、高さが足りなければ半分に収まるまで比率のまま縮める
        page(
            Modifier
                .weight(1f, fill = false)
                .widthIn(max = MAX_PAGE_WIDTH)
                .aspectRatio(PAGE_ASPECT_RATIO)
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
        ) {
            CircularProgressIndicator()
            Text(
                text = stringResource(Res.string.page_capture_message),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            OutlinedButton(
                onClick = onSkipClick,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).heightIn(min = 48.dp)
            ) {
                Text(stringResource(Res.string.page_capture_skip))
            }
        }
    }
}

@Preview
@Composable
private fun WebPageCapturePanelPreview() {
    CopTheme {
        CaptureProgress(onSkipClick = {}) { pageModifier ->
            Box(modifier = pageModifier.background(MaterialTheme.colorScheme.surfaceContainerHigh))
        }
    }
}
