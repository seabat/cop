package dev.seabat.cop.ui.media

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import android.net.http.SslError
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.PixelCopy
import android.view.View
import android.view.Window
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.toAndroidRect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.roundToIntRect
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.createBitmap
import androidx.core.net.toUri
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.IDN
import kotlin.coroutines.resume

private const val PNG_QUALITY = 100

@Composable
actual fun WebPageView(
    url: String,
    controller: WebPageController,
    isOperable: Boolean,
    modifier: Modifier
) {
    val context = LocalContext.current
    val window = LocalActivity.current?.window
    val webView = remember { createWebViewOrNull(context, isOperable) }
    // スクロールなどで隠れた部分を除いた、ウィンドウの中の位置
    var visibleBounds by remember { mutableStateOf(IntRect.Zero) }

    LaunchedEffect(url, controller) {
        val client = PageClient(url, controller, isOperable)
        if (webView == null) {
            controller.onLoadFailed()
        } else {
            webView.webViewClient = client
            webView.loadUrl(url)
        }
        controller.run(
            object : WebPage {
                override suspend fun capture(range: CaptureRange, onShot: () -> Unit): CapturedWebPage? =
                    window?.let {
                        webView?.capture(it, { visibleBounds.cropTo(range).toAndroidRect() }, client::drawnUrl, onShot)
                    }

                override fun goBack() {
                    if (webView?.canGoBack() == true) webView.goBack()
                }

                // 失敗したページも履歴に入っているため、今のページの読み直しで足りる
                override fun reload() {
                    webView?.reload()
                }
            }
        )
    }

    if (webView == null) return
    AndroidView(
        factory = { webView },
        // 切り取らないと、ページが描かれるまでの白い背景が枠の外まで塗られ、上のタイトルと「戻る」が隠れる
        modifier =
            modifier
                .onGloballyPositioned { visibleBounds = it.boundsInWindow().roundToIntRect() }
                .clipToBounds(),
        onRelease = {
            it.stopLoading()
            it.destroy()
        }
    )
}

private fun IntRect.cropTo(range: CaptureRange): IntRect =
    copy(top = top + range.topPx(height), bottom = top + range.bottomPx(height))

/** WebView が無効・更新中の端末では作れないため、null を返す */
private fun createWebViewOrNull(context: Context, isOperable: Boolean): WebView? =
    try {
        createWebView(context, isOperable)
    } catch (e: RuntimeException) {
        logd(message = "WebView を使えませんでした: ${e.message}")
        null
    }

// JavaScript を止めると、JavaScript で描くページが空白になる
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
private fun createWebView(context: Context, isOperable: Boolean): WebView =
    WebView(context).apply {
        settings.javaScriptEnabled = true
        // 既定では localStorage を使えず、使うページの JavaScript が途中で止まる
        settings.domStorageEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        // 既定ではページが指定する幅を使わず、パソコン向けのページの右側が切れる。ブラウザーと同じく、画面の幅に収める
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        if (!isOperable) {
            setOnTouchListener { _, _ -> true }
            isFocusable = false
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }
    }

/**
 * 見えている範囲を PNG にし、ページの URL と組にする
 *
 * WebView を直接 Bitmap に描くと、固定表示のロゴなどが歪むページがあるため、画面に出ている内容を写す
 *
 * @param captureBounds [window] の中で、写す範囲を返す
 * @param drawnUrl 最後に描けるようになったページの URL を返す
 * @param onShot 写し直す必要がないと分かり、PNG にする前に呼ぶ
 */
private suspend fun WebView.capture(
    window: Window,
    captureBounds: () -> Rect,
    drawnUrl: () -> String?,
    onShot: () -> Unit
): CapturedWebPage? {
    while (true) {
        awaitPageDrawn()
        // この URL のページは、次のフレームが送られた時点で画面に出ている
        val pageUrl = drawnUrl()
        awaitFrameCommitted()
        val bitmap = window.copyPixels(captureBounds()) ?: return null
        try {
            // 写す間にページが替わると、どちらのページが写ったか分からないため、写し直す。
            // 描けるようになった知らせは画面より少し遅れることがあるため、1フレーム待ってから比べる
            awaitFrameCommitted()
            if (drawnUrl() == pageUrl) {
                onShot()
                return CapturedWebPage(bitmap.toPng(), pageUrl)
            }
        } finally {
            bitmap.recycle()
        }
    }
}

private suspend fun Bitmap.toPng(): ByteArray =
    withContext(Dispatchers.Default) {
        ByteArrayOutputStream().use { stream ->
            compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, stream)
            stream.toByteArray()
        }
    }

/** 今のページの内容を、次のフレームで描けるようになるまで待つ */
private suspend fun WebView.awaitPageDrawn() =
    suspendCancellableCoroutine { continuation ->
        postVisualStateCallback(
            0,
            object : WebView.VisualStateCallback() {
                override fun onComplete(requestId: Long) {
                    if (continuation.isActive) continuation.resume(Unit)
                }
            }
        )
    }

/** 次のフレームが画面に送られるまで待つ。待たないと、[PixelCopy] が1つ前のフレームを写すことがある */
private suspend fun View.awaitFrameCommitted() =
    suspendCancellableCoroutine { continuation ->
        viewTreeObserver.registerFrameCommitCallback {
            if (continuation.isActive) continuation.resume(Unit)
        }
        invalidate()
    }

/** 画面に出ている [bounds] の範囲を写す。写せなければ null を返す */
private suspend fun Window.copyPixels(bounds: Rect): Bitmap? {
    if (bounds.isEmpty) {
        logd(message = "ページが見えていないため、撮影できませんでした")
        return null
    }
    val bitmap = createBitmap(bounds.width(), bounds.height())
    return suspendCancellableCoroutine { continuation ->
        // 書き込みの途中で捨てないように、キャンセルされても終わるのを待ってから捨てる
        fun finish(result: Bitmap?) {
            if (result == null) bitmap.recycle()
            continuation.resume(result) { _, value, _ -> value?.recycle() }
        }
        try {
            PixelCopy.request(
                this,
                bounds,
                bitmap,
                { result ->
                    if (result != PixelCopy.SUCCESS) logd(message = "ページを撮影できませんでした: $result")
                    finish(bitmap.takeIf { result == PixelCopy.SUCCESS })
                },
                Handler(Looper.getMainLooper())
            )
        } catch (e: IllegalArgumentException) {
            // 画面が閉じられたなどで、ウィンドウに写せる内容がない
            logd(message = "ページを撮影できませんでした: ${e.message}")
            finish(null)
        }
    }
}

private class PageClient(
    url: String,
    private val controller: WebPageController,
    private val isOperable: Boolean
) : WebViewClient() {
    private var pageHost: String? = hostOf(url)

    /**
     * 最後に描けるようになったページの URL
     *
     * [WebView.getUrl] は、画面に前のページが残っているうちに移動先へ替わる（Pixel 7a で約0.1秒）ため、画像と組にできない
     */
    var drawnUrl: String? = null
        private set

    override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) = controller.onLoadStarted()

    // onPageCommitVisible は、ページの中の移動（pushState など）では呼ばれないため、URL が替わるたびに描けるのを待つ
    override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
        view.postVisualStateCallback(
            0,
            object : WebView.VisualStateCallback() {
                override fun onComplete(requestId: Long) {
                    drawnUrl = url
                }
            }
        )
    }

    override fun onPageCommitVisible(view: WebView, url: String?) = controller.onPageVisible()

    override fun onPageFinished(view: WebView, url: String?) = controller.onPageLoaded()

    // フォームを送った結果のページを読み直すときに呼ばれる。予約などを二重に送らないように、送り直さない
    override fun onFormResubmission(view: WebView, dontResend: Message, resend: Message) {
        dontResend.sendToTarget()
        controller.onReloadBlocked()
    }

    // 失敗すると、表示が WebView のエラーのページに替わる（前のページは履歴に残る）。
    // 画像や iframe の失敗でも呼ばれるため、ページそのものの失敗だけを扱う
    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
        if (!request.isForMainFrame) return
        logd(message = "ページを読み込めませんでした: ${error.errorCode} ${error.description}")
        // フォームの送信のまま転送される（307・308）と、shouldOverrideUrlLoading は呼ばれず、http への通信の禁止で失敗する。
        // 送信は済んでいることがあるため、通信の失敗と区別する
        if (isHttps(request.url)) controller.onLoadFailed() else controller.onNavigationBlocked(isPageKept = false)
    }

    override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, errorResponse: WebResourceResponse) {
        if (isOperable || !request.isForMainFrame) return
        logd(message = "ページがエラーを返しました: ${errorResponse.statusCode}")
        controller.onLoadFailed()
    }

    // ページそのものの証明書エラーでも onReceivedError は呼ばれず、空のページの完了だけが届く。
    // ページそのもののエラーかは渡されないため、ホストで見分ける
    override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
        handler.cancel()
        if (hostOf(error.url) != pageHost) return
        logd(message = "ページの証明書を確認できませんでした: $error")
        controller.onLoadFailed()
    }

    // アプリを開くリンク（intent: など）へは移動しない
    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
        if (!isHttps(request.url)) {
            if (request.isForMainFrame) controller.onNavigationBlocked()
            return true
        }
        if (request.isForMainFrame) pageHost = hostOf(request.url.toString())
        return false
    }

    // true を返さないと、アプリごと終了させられる
    override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
        logd(message = "ページの表示が異常終了しました")
        controller.onPageCrashed()
        return true
    }

    private fun isHttps(url: Uri): Boolean = url.scheme?.lowercase() == "https"

    // WebView が渡す URL は、大文字や日本語のドメインが書き換えられているため、表記をそろえて比べる
    private fun hostOf(url: String): String? {
        val host = url.toUri().host ?: return null
        val asciiHost =
            try {
                IDN.toASCII(host)
            } catch (_: IllegalArgumentException) {
                host
            }
        return asciiHost.lowercase()
    }
}
