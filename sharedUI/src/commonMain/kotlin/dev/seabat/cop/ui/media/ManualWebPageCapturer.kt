package dev.seabat.cop.ui.media

import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** ページを読み込めなかったときに、ページの表示がどうなったか */
enum class PageLoadFailure {
    /** 移動する前のページが表示されたまま残っていて、そのまま使える */
    PAGE_KEPT,

    /** 表示がエラーのページなどに替わった。履歴は残っていて、読み直しと、前のページに戻ることができる */
    PAGE_REPLACED,

    /** 使えるページの表示がない。最初のページから開き直す */
    PAGE_LOST
}

/** 止めた操作と、その理由 */
enum class BlockedAction {
    /** フォームをもう一度送ることになるため、読み直しをやめた */
    RELOAD,

    /** フォームをもう一度送ることになるため、前のページへ戻るなどの移動をやめた */
    RESEND,

    /** https でないページや別のアプリは開けないため、移動を止めた */
    NAVIGATION
}

/**
 * [ManualWebPageCapturer] が撮るページの状態
 *
 * @property isLoading 読み込み中か
 * @property isVisible ページが表示され始めたか。別のページへ移る間も、前のページが見えているため true のまま
 * @property loadFailure 最後の読み込みの失敗。次のページが表示されたら null に戻る
 * @property blockedAction 最後に止めた操作。次のページが表示されたら null に戻る
 * @property isCapturing 撮影中か。撮り終えて画面を閉じる間も true のままにする
 * @property isCaptureFailed 最後に終わった撮影が失敗だったか
 */
data class ManualCaptureState(
    val isLoading: Boolean = true,
    val isVisible: Boolean = false,
    val loadFailure: PageLoadFailure? = null,
    val blockedAction: BlockedAction? = null,
    val isCapturing: Boolean = false,
    val isCaptureFailed: Boolean = false
) {
    /** ページの代わりに、読み込めなかったことを見せるか */
    val isPageHidden: Boolean
        get() = loadFailure == PageLoadFailure.PAGE_REPLACED || loadFailure == PageLoadFailure.PAGE_LOST

    /** 読み込めなかったページを、読み直せるようにするか。開けない移動先は、読み直しても開けない */
    val canReload: Boolean get() = loadFailure != null && blockedAction != BlockedAction.NAVIGATION

    /** いつでも使える再読み込みの操作を、受け付けるか。最初のページが出るまでは、読み直すページがない */
    val canRefresh: Boolean get() = !isCapturing && if (loadFailure == null) isVisible else canReload

    /** 今のページを残したまま、移動や読み直しを止めたことを見せるか */
    val isMoveBlocked: Boolean get() = !isPageHidden && blockedAction != null

    val canCapture: Boolean get() = isVisible && !isPageHidden && !isCapturing
}

/**
 * Web ページを、[capture] が呼ばれたときに画像にする。ページの表示と撮影は [WebPageView] が行う
 *
 * 状態が [PageLoadFailure.PAGE_LOST] になったら、新しいインスタンスを作って最初からやり直す
 *
 * @param screenState ページを置いた画面の状態。撮り終えたときに画面が操作できる状態でなければ、結果を捨てる
 * @param playShutter 撮れたことを見せる演出。終わるまで待ってから [onCaptured] を呼ぶ。Android は画面に出ている内容を
 * そのまま写すため、演出が画像に写らないように、写し終えてから始める
 */
class ManualWebPageCapturer(
    private val screenState: StateFlow<Lifecycle.State>,
    private val playShutter: suspend () -> Unit = {},
    private val onCaptured: (CapturedWebPage) -> Unit
) : WebPageController {
    private sealed interface Request {
        data class Capture(
            val range: CaptureRange
        ) : Request

        data object GoBack : Request

        data object Reload : Request
    }

    private val requests = Channel<Request>(Channel.UNLIMITED)

    private val _state = MutableStateFlow(ManualCaptureState())
    val state: StateFlow<ManualCaptureState> = _state.asStateFlow()

    // 今の読み込みが失敗したか。失敗の後に届くエラーのページの表示や完了を、成功と見分ける
    private var isCurrentLoadFailed = false

    // 最後に読み込みが始まった後に、移動を止めたか。止めた後に届く今のページの表示や完了を、次のページのものと見分ける
    private var isNavigationBlockedInCurrentLoad = false

    /** 見えている部分のうち [range] を撮る。まだ表示されていないか、撮影中なら何もしない */
    fun capture(range: CaptureRange) {
        if (!_state.value.canCapture) return
        // 前の失敗の表示はここでは消さない。消すとページの大きさが変わり、その途中を撮ってしまう
        _state.update { it.copy(isCapturing = true) }
        requests.trySend(Request.Capture(range))
    }

    /** 1つ前のページに戻る。撮影中は、撮るページが変わらないように何もしない */
    fun goBack() {
        if (!_state.value.isCapturing) requests.trySend(Request.GoBack)
    }

    /** 今のページか、読み込めなかったページをもう一度読み込む。撮影中は、撮るページが変わらないように何もしない */
    fun reload() {
        if (_state.value.isCapturing) return
        // 読み込みの始まりは、相手のサーバーが応えるまで知らされないことがあるため、先に読み込み中にする
        _state.update { it.copy(isLoading = true) }
        requests.trySend(Request.Reload)
    }

    // 失敗の表示は、次のページが表示されるまで消さない。先に消すと、エラーのページが見える
    override fun onLoadStarted() {
        isCurrentLoadFailed = false
        isNavigationBlockedInCurrentLoad = false
        _state.update { it.copy(isLoading = true) }
    }

    override fun onPageVisible() {
        if (!isCurrentLoadFailed) _state.update { it.withPageVisible() }
    }

    override fun onPageLoaded() = _state.update { (if (isCurrentLoadFailed) it else it.withPageVisible()).copy(isLoading = false) }

    override fun onLoadFailed(isPageKept: Boolean) =
        onFailed(if (isPageKept) PageLoadFailure.PAGE_KEPT else PageLoadFailure.PAGE_REPLACED)

    override fun onPageCrashed() = onFailed(PageLoadFailure.PAGE_LOST)

    override fun onReloadBlocked() =
        _state.update { it.copy(isLoading = false, blockedAction = BlockedAction.RELOAD) }

    // 移動をやめた後は、失敗も完了も届かないため、ここで読み込み中を終える
    override fun onResendBlocked() =
        _state.update { it.copy(isLoading = false, blockedAction = BlockedAction.RESEND) }

    // http のページや、電話やアプリを開くリンクなど。ページを表示していれば、そのまま使えるようにする。
    // フォームを送った後の自動の転送でも届き、黙って止めると送り直されうるため、ユーザーの操作によるかを問わずに見せる
    override fun onNavigationBlocked(isPageKept: Boolean) {
        if (!_state.value.isVisible || !isPageKept) {
            // 一度も表示していなければ、PAGE_LOST になる
            onFailed(PageLoadFailure.PAGE_REPLACED, BlockedAction.NAVIGATION)
            return
        }
        isNavigationBlockedInCurrentLoad = true
        _state.update {
            it.copy(
                isLoading = false,
                // 残っているページは使えるので、前の失敗の「読み直す」は消す
                loadFailure = it.loadFailure.takeIf { failure -> failure != PageLoadFailure.PAGE_KEPT },
                blockedAction = BlockedAction.NAVIGATION
            )
        }
    }

    override suspend fun run(page: WebPage) {
        for (request in requests) {
            when (request) {
                is Request.Capture -> capture(page, request.range)
                Request.GoBack -> page.goBack()
                Request.Reload -> page.reload()
            }
        }
    }

    /** @param blockedAction 移動が止まったことによる失敗なら、その理由。最初から開き直すときは持たない */
    private fun onFailed(failure: PageLoadFailure, blockedAction: BlockedAction? = null) {
        isCurrentLoadFailed = true
        _state.update {
            // 一度も表示していなければ、戻るページも残すページもないため、最初から開き直す
            val isLost = !it.isVisible || it.loadFailure == PageLoadFailure.PAGE_LOST
            // 途中で切れたページを隠した後の失敗では、残っているのもそのページなので、隠したままにする
            val isStillReplaced =
                it.loadFailure == PageLoadFailure.PAGE_REPLACED && failure == PageLoadFailure.PAGE_KEPT
            it.copy(
                isLoading = false,
                loadFailure =
                    when {
                        isLost -> PageLoadFailure.PAGE_LOST
                        isStillReplaced -> PageLoadFailure.PAGE_REPLACED
                        else -> failure
                    },
                blockedAction = blockedAction.takeIf { !isLost }
            )
        }
    }

    private fun ManualCaptureState.withPageVisible() =
        if (loadFailure == PageLoadFailure.PAGE_LOST) {
            this
        } else {
            copy(
                isVisible = true,
                loadFailure = null,
                blockedAction = blockedAction.takeIf { isNavigationBlockedInCurrentLoad }
            )
        }

    private suspend fun capture(page: WebPage, range: CaptureRange) {
        // 画像の形式への変換には時間がかかるため、演出はその間に見せる。coroutineScope は、演出が終わるまで待つ
        val capturedPage =
            coroutineScope {
                withTimeoutOrNull(CAPTURE_TIMEOUT) { page.capture(range, onShot = { launch { playShutter() } }) }
            }
        // 撮影中や演出の間に戻る操作をしたときに、やめたはずの画像を渡さない。読み込みの失敗は、撮影の失敗より優先して見せる
        val isDiscarded = !screenState.value.isAtLeast(Lifecycle.State.RESUMED) || _state.value.isPageHidden
        when {
            isDiscarded -> _state.update { it.copy(isCapturing = false) }
            capturedPage == null -> _state.update { it.copy(isCapturing = false, isCaptureFailed = true) }
            else -> onCaptured(capturedPage)
        }
    }

    companion object {
        /** 撮影が終わらないときに、待ち続けないための上限 */
        val CAPTURE_TIMEOUT: Duration = 5.seconds
    }
}
