package dev.seabat.cop.ui.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import dev.seabat.cop.data.util.toByteArray
import dev.seabat.cop.domain.util.logd
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.cinterop.cValue
import kotlinx.cinterop.readValue
import kotlinx.cinterop.useContents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGRectZero
import platform.Foundation.HTTPMethod
import platform.Foundation.NSError
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSOperatingSystemVersion
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSURL
import platform.Foundation.NSURLErrorCancelled
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLRequest
import platform.UIKit.UIImage
import platform.UIKit.UIImagePNGRepresentation
import platform.WebKit.WKContentMode
import platform.WebKit.WKFrameInfo
import platform.WebKit.WKNavigation
import platform.WebKit.WKNavigationAction
import platform.WebKit.WKNavigationActionPolicy
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKNavigationResponse
import platform.WebKit.WKNavigationResponsePolicy
import platform.WebKit.WKNavigationTypeBackForward
import platform.WebKit.WKNavigationTypeFormResubmitted
import platform.WebKit.WKNavigationTypeLinkActivated
import platform.WebKit.WKOpenPanelParameters
import platform.WebKit.WKSnapshotConfiguration
import platform.WebKit.WKUIDelegateProtocol
import platform.WebKit.WKUserScript
import platform.WebKit.WKUserScriptInjectionTime
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.WebKit.WKWindowFeatures
import platform.darwin.NSObject
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds

private const val HTTP_ERROR_MIN = 400L

// 撮影全体の上限（ManualWebPageCapturer.CAPTURE_TIMEOUT）より短くし、画像を撮る時間を残す
private val PAGE_URL_TIMEOUT = 1.seconds

// WebKit が、読み込みの方針による中止を知らせるエラー（WebKitErrorFrameLoadInterruptedByPolicyChange）
private const val WEBKIT_ERROR_DOMAIN = "WebKitErrorDomain"
private const val WEBKIT_ERROR_INTERRUPTED = 102L

@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
actual fun WebPageView(
    url: String,
    controller: WebPageController,
    isOperable: Boolean,
    modifier: Modifier
) {
    val webView = remember { createWebView(isOperable) }
    // WKWebView はデリゲートを弱参照で持つため、remember で保持する
    val navigationDelegate = remember(controller, isOperable) { PageNavigationDelegate(controller, isOperable) }
    val uiDelegate = remember { PageUIDelegate() }

    LaunchedEffect(url, controller) {
        webView.navigationDelegate = navigationDelegate
        if (isOperable) webView.UIDelegate = uiDelegate
        val pageUrl = NSURL.URLWithString(url)
        if (pageUrl == null) controller.onLoadFailed() else webView.loadRequest(NSURLRequest(pageUrl))
        controller.run(
            object : WebPage {
                override suspend fun capture(range: CaptureRange, onShot: () -> Unit): CapturedWebPage? =
                    webView.capture(range, isOperable, onShot)

                override fun goBack() {
                    if (webView.canGoBack) webView.goBack()
                }

                override fun reload() = navigationDelegate.reload(webView)
            }
        )
    }

    UIKitView(
        factory = { webView },
        modifier = modifier,
        onRelease = {
            it.navigationDelegate = null
            it.UIDelegate = null
            it.stopLoading()
        },
        properties =
            UIKitInteropProperties(
                // ページの上に重ねる Compose の操作（撮影範囲の移動）は、ページと場所が分かれているため、
                // どちらの操作かを見分けるのを待たずに、ページへ渡す
                interactionMode = if (isOperable) UIKitInteropInteractionMode.NonCooperative else null,
                isNativeAccessibilityEnabled = isOperable
            )
    )
}

@OptIn(ExperimentalForeignApi::class)
private fun createWebView(isOperable: Boolean): WKWebView {
    val configuration =
        WKWebViewConfiguration().apply {
            // 既定では、iPhone で動画が全画面で再生され、待つ画面が隠れる
            allowsInlineMediaPlayback = true
            // 既定では、iPad でパソコン向けのページが読み込まれる
            defaultWebpagePreferences.preferredContentMode = WKContentMode.WKContentModeMobile
            if (isOperable && !canRejectFilePicker()) userContentController.addUserScript(createFilePickerBlocker())
        }
    return WKWebView(frame = CGRectZero.readValue(), configuration = configuration)
}

/** ファイルの選択を [PageUIDelegate] で断れるか。断る API は iOS 18.4 で加わった */
@OptIn(ExperimentalForeignApi::class)
private fun canRejectFilePicker(): Boolean =
    NSProcessInfo.processInfo.isOperatingSystemAtLeastVersion(
        cValue<NSOperatingSystemVersion> {
            majorVersion = 18
            minorVersion = 4
            patchVersion = 0
        }
    )

/**
 * ページの添付欄を押しても、ファイルや写真を選ぶメニューが出ないようにするスクリプト
 *
 * ページの処理は止めず、メニューを出す既定の動きだけを止める。ページに置かれていない添付欄の click() は
 * window に届かないため、呼び出しそのものを無視する
 */
private fun createFilePickerBlocker(): WKUserScript =
    WKUserScript(
        source =
            """
            (() => {
              const isFileInput = (target) => target instanceof HTMLInputElement && target.type === 'file';
              window.addEventListener('click', (event) => {
                if (isFileInput(event.composedPath()[0])) event.preventDefault();
              }, true);
              const click = HTMLInputElement.prototype.click;
              HTMLInputElement.prototype.click = function () {
                if (!isFileInput(this) || this.isConnected) click.call(this);
              };
              const showPicker = HTMLInputElement.prototype.showPicker;
              if (showPicker) {
                HTMLInputElement.prototype.showPicker = function () {
                  if (!isFileInput(this)) showPicker.call(this);
                };
              }
            })();
            """.trimIndent(),
        injectionTime = WKUserScriptInjectionTime.WKUserScriptInjectionTimeAtDocumentStart,
        forMainFrameOnly = false
    )

/**
 * 見えている範囲を PNG にし、ページの URL と組にする
 *
 * @param isOperable ユーザーが見ているページを撮るか。false なら、ページの最新の内容が描かれるのを待って撮る
 * @param onShot 写し終えて、PNG にする前に呼ぶ
 */
@OptIn(ExperimentalForeignApi::class)
private suspend fun WKWebView.capture(range: CaptureRange, isOperable: Boolean, onShot: () -> Unit): CapturedWebPage? {
    // 別のページへ移る途中に描かれるのを待つと、移動先が表示されるまで終わらず、見ていた画面ではなく移動先が写る
    val configuration =
        WKSnapshotConfiguration().apply {
            afterScreenUpdates = !isOperable
            rect =
                bounds.useContents {
                    CGRectMake(0.0, size.height * range.top, size.width, size.height * range.height)
                }
        }
    val pageUrl = visiblePageUrl()
    val image =
        suspendCancellableCoroutine<UIImage?> { continuation ->
            takeSnapshotWithConfiguration(configuration) { image, error ->
                if (error != null) logd(message = "ページを撮影できませんでした: ${error.localizedDescription}")
                continuation.resume(image)
            }
        } ?: return null
    onShot()
    val imageBytes =
        withContext(Dispatchers.Default) { UIImagePNGRepresentation(image)?.toByteArray() } ?: return null
    return CapturedWebPage(imageBytes, pageUrl)
}

/**
 * 表示中のページの URL を、ページ自身から取る。取得できなければ null を返す
 *
 * 次のページが表示される前でも、URL プロパティは移動先を、backForwardList の currentItem は「前のページ」での戻り先を
 * 返すことがあり、写っているページと食い違う
 */
private suspend fun WKWebView.visiblePageUrl(): String? {
    // ページのスクリプトが動き続けていると、結果が届かない。URL のために撮影まで失敗しないように、待つのをやめる
    val href =
        withTimeoutOrNull(PAGE_URL_TIMEOUT) {
            suspendCancellableCoroutine<String?> { continuation ->
                evaluateJavaScript("location.href") { result, error ->
                    if (error != null) logd(message = "ページの URL を取得できませんでした: ${error.localizedDescription}")
                    continuation.resume(result as? String)
                }
            }
        }
    // about:blank などは、予約の URL として開けない
    return href?.takeIf { it.startsWith("https://") }
}

@OptIn(BetaInteropApi::class)
private class PageNavigationDelegate(
    private val controller: WebPageController,
    private val isOperable: Boolean
) : NSObject(),
    WKNavigationDelegateProtocol {
    // 最後に許可した移動と、そのうち読み込みが始まったもの。同じページの中の移動は、許可しても読み込みは始まらない
    private var allowedRequest: NSURLRequest? = null
    private var startedRequest: NSURLRequest? = null

    // 表示中のページを読み込んだ移動
    private var visibleRequest: NSURLRequest? = null

    // 最後に許可した移動が、履歴の移動なら、その前の startedRequest
    private var requestBeforeHistoryMove: NSURLRequest? = null

    /**
     * 表示中のページを読み直す。最後の読み込みがまだ表示されていないか失敗したときは、その読み込みをやり直す
     *
     * 失敗しても前のページが表示されたままなので、WKWebView の reload() では、失敗したページではなく前のページが
     * 読み直される。そのページがフォームを送った結果なら、確認なしにもう一度送られる。
     * 表示中のページでは、ページの中の移動（pushState など）で URL が替わっていることがあるため、reload() を使う
     */
    fun reload(webView: WKWebView) {
        val request = startedRequest
        when {
            request?.HTTPMethod != "GET" -> controller.onReloadBlocked()
            request === visibleRequest -> webView.reload()
            else -> webView.loadRequest(request)
        }
    }

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didStartProvisionalNavigation: WKNavigation?) {
        startedRequest = allowedRequest
        controller.onLoadStarted()
    }

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didCommitNavigation: WKNavigation?) {
        visibleRequest = startedRequest
        controller.onPageVisible()
    }

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didFinishNavigation: WKNavigation?) = controller.onPageLoaded()

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didFailProvisionalNavigation: WKNavigation?, withError: NSError) =
        onError(withError, isPageKept = true)

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didFailNavigation: WKNavigation?, withError: NSError) =
        onError(withError, isPageKept = false)

    override fun webViewWebContentProcessDidTerminate(webView: WKWebView) = controller.onPageCrashed()

    // アプリを開くリンク（独自の形式の URL）などへは移動しない
    override fun webView(
        webView: WKWebView,
        decidePolicyForNavigationAction: WKNavigationAction,
        decisionHandler: (WKNavigationActionPolicy) -> Unit
    ) {
        val request = decidePolicyForNavigationAction.request
        val isMainFrame = decidePolicyForNavigationAction.targetFrame?.mainFrame ?: true
        val isHttps = request.URL?.scheme?.lowercase() == "https"
        when {
            // 履歴でフォームの結果に戻るとき、保存された内容がなければ、確認なしにもう一度送られる。
            // 予約などを二重に送らないように止める。iframe の中のフォームでも同じ
            decidePolicyForNavigationAction.navigationType == WKNavigationTypeFormResubmitted -> {
                // 直前に、保存された内容だけで戻る試みが始まっている。「読み直す」がその移動をやり直さないように戻す
                if (isMainFrame) requestBeforeHistoryMove?.let { startedRequest = it }
                controller.onResendBlocked()
                decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyCancel)
            }
            !isMainFrame -> decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyAllow)
            !isHttps -> {
                controller.onNavigationBlocked()
                decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyCancel)
            }
            isOperable && canOpenOtherApp(webView, decidePolicyForNavigationAction) -> {
                decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyCancel)
                webView.loadRequest(request)
            }
            else -> {
                val isHistoryMove = decidePolicyForNavigationAction.navigationType == WKNavigationTypeBackForward
                requestBeforeHistoryMove = if (isHistoryMove) startedRequest else null
                allowedRequest = request
                decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyAllow)
            }
        }
    }

    /**
     * 許可すると、対応するアプリ（ユニバーサルリンク）に切り替わりうるリンクか。アプリから読み込めば切り替わらない
     *
     * 同じホストへのリンクでは切り替わらないため、ページの中の移動（`#…`）などは WKWebView に任せる
     */
    private fun canOpenOtherApp(webView: WKWebView, action: WKNavigationAction): Boolean =
        action.navigationType == WKNavigationTypeLinkActivated &&
            action.request.HTTPMethod == "GET" &&
            action.request.URL?.host != webView.URL?.host

    override fun webView(
        webView: WKWebView,
        decidePolicyForNavigationResponse: WKNavigationResponse,
        decisionHandler: (WKNavigationResponsePolicy) -> Unit
    ) {
        val statusCode = (decidePolicyForNavigationResponse.response as? NSHTTPURLResponse)?.statusCode ?: 0
        if (!isOperable && decidePolicyForNavigationResponse.forMainFrame && statusCode >= HTTP_ERROR_MIN) {
            logd(message = "ページがエラーを返しました: $statusCode")
            controller.onLoadFailed()
            decisionHandler(WKNavigationResponsePolicy.WKNavigationResponsePolicyCancel)
        } else {
            decisionHandler(WKNavigationResponsePolicy.WKNavigationResponsePolicyAllow)
        }
    }

    private fun onError(error: NSError, isPageKept: Boolean) {
        // 新しい移動による取り消しは、失敗ではない
        if (error.domain == NSURLErrorDomain && error.code == NSURLErrorCancelled) return
        // 上の方針による中止のほか、表示できない形式のファイルでも届く
        if (error.domain == WEBKIT_ERROR_DOMAIN && error.code == WEBKIT_ERROR_INTERRUPTED) {
            // 開けない移動先ではなく、残っているページを読み直せるようにする
            visibleRequest?.let { startedRequest = it }
            controller.onNavigationBlocked()
            return
        }
        logd(message = "ページを読み込めませんでした: ${error.localizedDescription}")
        controller.onLoadFailed(isPageKept)
    }
}

/** WKWebView の既定の動きのうち、ページを操作して撮るのに合わないものを変える */
private class PageUIDelegate :
    NSObject(),
    WKUIDelegateProtocol {
    // 新しいウィンドウで開くリンクを、同じ WebView で開く。既定では、押しても何も起きない
    override fun webView(
        webView: WKWebView,
        createWebViewWithConfiguration: WKWebViewConfiguration,
        forNavigationAction: WKNavigationAction,
        windowFeatures: WKWindowFeatures
    ): WKWebView? {
        webView.loadRequest(forNavigationAction.request)
        return null
    }

    // 添付欄を押しても、何も選ばずに終える。既定では写真やビデオを選ぶメニューが出て、ビデオを選ぶとアプリが落ちうる
    // （マイクを使う理由を Info.plist に書いていないため）。iOS 18.4 より前では呼ばれず、スクリプトで止める
    override fun webView(
        webView: WKWebView,
        runOpenPanelWithParameters: WKOpenPanelParameters,
        initiatedByFrame: WKFrameInfo,
        completionHandler: (List<*>?) -> Unit
    ) = completionHandler(null)
}
