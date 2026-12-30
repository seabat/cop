package dev.seabat.cop.ui.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import dev.seabat.cop.data.util.toByteArray
import dev.seabat.cop.domain.util.logd
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.cinterop.readValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.CoreGraphics.CGRectZero
import platform.Foundation.NSError
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSURL
import platform.Foundation.NSURLErrorCancelled
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLRequest
import platform.UIKit.UIImage
import platform.UIKit.UIImagePNGRepresentation
import platform.WebKit.WKContentMode
import platform.WebKit.WKNavigation
import platform.WebKit.WKNavigationAction
import platform.WebKit.WKNavigationActionPolicy
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKNavigationResponse
import platform.WebKit.WKNavigationResponsePolicy
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.darwin.NSObject
import kotlin.coroutines.resume

private const val HTTP_ERROR_MIN = 400L

// WebKit が、読み込みの方針による中止を知らせるエラー（WebKitErrorFrameLoadInterruptedByPolicyChange）
private const val WEBKIT_ERROR_DOMAIN = "WebKitErrorDomain"
private const val WEBKIT_ERROR_INTERRUPTED = 102L

@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
actual fun WebPageView(url: String, capturer: WebPageCapturer, modifier: Modifier) {
    val webView = remember { createWebView() }
    // WKWebView はデリゲートを弱参照で持つため、remember で保持する
    val navigationDelegate = remember(capturer) { PageNavigationDelegate(capturer) }

    LaunchedEffect(url, capturer) {
        webView.navigationDelegate = navigationDelegate
        val pageUrl = NSURL.URLWithString(url)
        if (pageUrl == null) capturer.onLoadFailed() else webView.loadRequest(NSURLRequest(pageUrl))
        capturer.run { webView.capture() }
    }

    UIKitView(
        factory = { webView },
        modifier = modifier,
        onRelease = {
            it.navigationDelegate = null
            it.stopLoading()
        },
        properties = UIKitInteropProperties(interactionMode = null, isNativeAccessibilityEnabled = false)
    )
}

@OptIn(ExperimentalForeignApi::class)
private fun createWebView(): WKWebView {
    val configuration =
        WKWebViewConfiguration().apply {
            // 既定では、iPhone で動画が全画面で再生され、待つ画面が隠れる
            allowsInlineMediaPlayback = true
            // 既定では、iPad でパソコン向けのページが読み込まれる
            defaultWebpagePreferences.preferredContentMode = WKContentMode.WKContentModeMobile
        }
    return WKWebView(frame = CGRectZero.readValue(), configuration = configuration)
}

/** 見えている範囲を PNG にする */
private suspend fun WKWebView.capture(): ByteArray? {
    val image =
        suspendCancellableCoroutine<UIImage?> { continuation ->
            takeSnapshotWithConfiguration(null) { image, error ->
                if (error != null) logd(message = "ページを撮影できませんでした: ${error.localizedDescription}")
                continuation.resume(image)
            }
        } ?: return null
    return withContext(Dispatchers.Default) { UIImagePNGRepresentation(image)?.toByteArray() }
}

@OptIn(BetaInteropApi::class)
private class PageNavigationDelegate(
    private val capturer: WebPageCapturer
) : NSObject(),
    WKNavigationDelegateProtocol {
    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didStartProvisionalNavigation: WKNavigation?) = capturer.onLoadStarted()

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didCommitNavigation: WKNavigation?) = capturer.onPageVisible()

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didFinishNavigation: WKNavigation?) = capturer.onPageLoaded()

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didFailProvisionalNavigation: WKNavigation?, withError: NSError) = onError(withError)

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didFailNavigation: WKNavigation?, withError: NSError) = onError(withError)

    override fun webViewWebContentProcessDidTerminate(webView: WKWebView) = capturer.onLoadFailed()

    // アプリを開くリンク（独自の形式の URL）などへは移動しない
    override fun webView(
        webView: WKWebView,
        decidePolicyForNavigationAction: WKNavigationAction,
        decisionHandler: (WKNavigationActionPolicy) -> Unit
    ) {
        val isMainFrame = decidePolicyForNavigationAction.targetFrame?.mainFrame ?: true
        val isHttps =
            decidePolicyForNavigationAction.request.URL
                ?.scheme
                ?.lowercase() == "https"
        if (isMainFrame && !isHttps) {
            capturer.onNavigationBlocked()
            decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyCancel)
        } else {
            decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyAllow)
        }
    }

    override fun webView(
        webView: WKWebView,
        decidePolicyForNavigationResponse: WKNavigationResponse,
        decisionHandler: (WKNavigationResponsePolicy) -> Unit
    ) {
        val statusCode = (decidePolicyForNavigationResponse.response as? NSHTTPURLResponse)?.statusCode ?: 0
        if (decidePolicyForNavigationResponse.forMainFrame && statusCode >= HTTP_ERROR_MIN) {
            logd(message = "ページがエラーを返しました: $statusCode")
            capturer.onLoadFailed()
            decisionHandler(WKNavigationResponsePolicy.WKNavigationResponsePolicyCancel)
        } else {
            decisionHandler(WKNavigationResponsePolicy.WKNavigationResponsePolicyAllow)
        }
    }

    private fun onError(error: NSError) {
        // 新しい移動による取り消しは、失敗ではない
        if (error.domain == NSURLErrorDomain && error.code == NSURLErrorCancelled) return
        // 上の方針による中止のほか、表示できない形式のファイルでも届く
        if (error.domain == WEBKIT_ERROR_DOMAIN && error.code == WEBKIT_ERROR_INTERRUPTED) {
            capturer.onNavigationBlocked()
            return
        }
        logd(message = "ページを読み込めませんでした: ${error.localizedDescription}")
        capturer.onLoadFailed()
    }
}
