package dev.seabat.cop.ui.media

import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** Web ページを画像にできなかった理由 */
enum class WebPageCaptureError {
    /** 通信できない、ページがエラーを返したなど */
    LOAD_FAILED,

    /** 時間内にページが表示され始めなかった */
    TIMEOUT,

    /** ページは表示されたが、画像にできなかった */
    CAPTURE_FAILED
}

/**
 * Web ページを、読み込みが終わった後に自動で画像にする。ページの表示と撮影は [WebPageView] が行う
 *
 * 1つのインスタンスで撮れるのは1回だけ
 *
 * @param screenState ページを置いた画面の状態。画面が切り替わる途中や裏にある間は撮らず、結果も知らせない
 */
class WebPageCapturer(
    private val screenState: StateFlow<Lifecycle.State>,
    private val onCaptured: (ByteArray) -> Unit,
    private val onFailed: (WebPageCaptureError) -> Unit
) : WebPageController {
    private data class PageState(
        val isVisible: Boolean = false,
        val isLoaded: Boolean = false,
        val isFailed: Boolean = false
    )

    private val state = MutableStateFlow(PageState())

    // 転送の途中のページを撮らないように、次の完了を待つ
    override fun onLoadStarted() = state.update { it.copy(isLoaded = false) }

    override fun onPageVisible() = state.update { it.copy(isVisible = true) }

    override fun onPageLoaded() = state.update { it.copy(isVisible = true, isLoaded = true) }

    override fun onLoadFailed(isPageKept: Boolean) = state.update { it.copy(isFailed = true) }

    override fun onPageCrashed() = state.update { it.copy(isFailed = true) }

    // 読み直すことはない
    override fun onReloadBlocked() = Unit

    // 今のページが残っているので、そのまま撮る
    override fun onResendBlocked() = Unit

    // 今のページが残っていないか、まだ何も表示していなければ、撮るものがないため、失敗として扱う
    override fun onNavigationBlocked(isPageKept: Boolean) =
        state.update { if (it.isVisible && isPageKept) it else it.copy(isFailed = true) }

    /**
     * 撮る時点まで待ってから [page] を撮り、結果を知らせる
     *
     * 画面が操作できる状態でなければ、撮影も失敗の知らせも、その状態に戻るまで待つ。撮影の途中で外れたら撮り直す。
     * 戻る操作で閉じた画面は元の状態に戻らないため、何も知らせずに終わる
     */
    override suspend fun run(page: WebPage) {
        withTimeoutOrNull(LOAD_TIMEOUT) { awaitSettled() }
        while (true) {
            val report = captureWhileResumed(page)
            // 撮影の取り消しは、画面の切り替えが始まってから少し遅れて届くため、知らせる直前にも確かめる
            if (screenState.value.isAtLeast(Lifecycle.State.RESUMED)) {
                report()
                return
            }
        }
    }

    /** 画面が操作できる状態の間に撮り、結果を知らせる処理を返す */
    @OptIn(ExperimentalCoroutinesApi::class)
    private suspend fun captureWhileResumed(page: WebPage): () -> Unit =
        screenState
            .mapLatest { if (it.isAtLeast(Lifecycle.State.RESUMED)) captureOnce(page) else null }
            .filterNotNull()
            .first()

    private suspend fun captureOnce(page: WebPage): () -> Unit {
        val current = state.value
        if (current.isFailed) return { onFailed(WebPageCaptureError.LOAD_FAILED) }
        if (!current.isVisible) return { onFailed(WebPageCaptureError.TIMEOUT) }
        val capturedPage =
            withTimeoutOrNull(CAPTURE_TIMEOUT) { page.capture(CaptureRange.Full, onShot = {}) }
                ?: return { onFailed(WebPageCaptureError.CAPTURE_FAILED) }
        return { onCaptured(capturedPage.imageBytes) }
    }

    /** 失敗するか、読み込みの完了から [SETTLE_TIME] たつまで待つ */
    @OptIn(ExperimentalCoroutinesApi::class)
    private suspend fun awaitSettled() {
        state
            .mapLatest {
                if (it.isLoaded && !it.isFailed) delay(SETTLE_TIME)
                it.isLoaded || it.isFailed
            }.first { it }
    }

    companion object {
        /** ページを待つ時間の上限 */
        val LOAD_TIMEOUT: Duration = 15.seconds

        /** 読み込みの完了後に、JavaScript が後から描く内容を待つ時間 */
        val SETTLE_TIME: Duration = 2.seconds

        /** 撮影が終わらないときに、待ち続けないための上限 */
        val CAPTURE_TIMEOUT: Duration = 5.seconds
    }
}
