package dev.seabat.cop.ui.media

import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ManualWebPageCapturerTest {
    private val screenState = MutableStateFlow(Lifecycle.State.RESUMED)
    private val captured = mutableListOf<ByteArray>()
    private val capturedUrls = mutableListOf<String?>()
    private val capturedRanges = mutableListOf<CaptureRange>()
    private var pageUrl: String? = null
    private var captureCount = 0
    private var shutterCount = 0
    private var shutterMillis = 0L
    private var convertMillis = 0L
    private var goBackCount = 0
    private var reloadCount = 0
    private val capturer = ManualWebPageCapturer(screenState, playShutter = {
            shutterCount++
            delay(shutterMillis)
        }) {
            captured += it.imageBytes
            capturedUrls += it.url
        }
    private val state get() = capturer.state.value

    /** 撮るたびに、何回目かを中身にした画像を返す */
    private fun TestScope.start(capture: suspend () -> ByteArray? = { byteArrayOf(captureCount.toByte()) }) {
        backgroundScope.launch {
            capturer.run(
                object : WebPage {
                    override suspend fun capture(range: CaptureRange, onShot: () -> Unit): CapturedWebPage? {
                        captureCount++
                        capturedRanges += range
                        val imageBytes = capture.invoke() ?: return null
                        onShot()
                        delay(convertMillis)
                        return CapturedWebPage(imageBytes, pageUrl)
                    }

                    override fun goBack() {
                        goBackCount++
                    }

                    override fun reload() {
                        reloadCount++
                    }
                }
            )
        }
        runCurrent()
    }

    private fun TestScope.advance(millis: Long) {
        advanceTimeBy(millis)
        runCurrent()
    }

    private fun showPage() {
        capturer.onLoadStarted()
        capturer.onPageVisible()
        capturer.onPageLoaded()
    }

    @Test
    fun ページが表示されるまで撮れない() = runTest {
        start()
        assertTrue(state.isLoading)
        assertFalse(state.canCapture)
        capturer.onLoadStarted()
        capturer.capture(CaptureRange.Full)
        runCurrent()
        assertEquals(0, captureCount)

        capturer.onPageVisible()
        assertTrue(state.canCapture)
        assertTrue(state.isLoading)
        capturer.onPageLoaded()
        assertFalse(state.isLoading)
    }

    @Test
    fun 撮った画像を渡し撮り終えた後は撮らない() = runTest {
        start()
        showPage()
        capturer.capture(CaptureRange.Full)
        runCurrent()
        assertContentEquals(byteArrayOf(1), captured.single())
        assertTrue(state.isCapturing)
        assertFalse(state.canCapture)

        capturer.capture(CaptureRange.Full)
        runCurrent()
        assertEquals(1, captureCount)
    }

    @Test
    fun 撮影を始めたときの範囲で撮る() = runTest {
        start()
        showPage()
        val range = CaptureRange.Half.movedBy(0.25f)
        capturer.capture(range)
        runCurrent()
        assertEquals(listOf(range), capturedRanges)
    }

    @Test
    fun 撮った画像とページのURLを組にして渡す() = runTest {
        pageUrl = "https://example.com/page"
        start()
        showPage()
        capturer.capture(CaptureRange.Full)
        runCurrent()
        assertContentEquals(byteArrayOf(1), captured.single())
        assertEquals(listOf<String?>("https://example.com/page"), capturedUrls)
    }

    @Test
    fun ページのURLを取得できなくても画像は渡す() = runTest {
        start()
        showPage()
        capturer.capture(CaptureRange.Full)
        runCurrent()
        assertContentEquals(byteArrayOf(1), captured.single())
        assertEquals(listOf<String?>(null), capturedUrls)
    }

    @Test
    fun 続けて2回押しても撮影は1回だけ() = runTest {
        start {
            delay(1_000)
            byteArrayOf(1)
        }
        showPage()
        capturer.capture(CaptureRange.Full)
        capturer.capture(CaptureRange.Full)
        advance(500)
        capturer.capture(CaptureRange.Full)
        advance(5_000)
        assertEquals(1, captureCount)
        assertEquals(1, captured.size)
    }

    @Test
    fun 撮影中は前のページに戻ることも読み直すこともしない() = runTest {
        start {
            delay(1_000)
            byteArrayOf(1)
        }
        showPage()
        capturer.goBack()
        runCurrent()
        assertEquals(1, goBackCount)

        capturer.capture(CaptureRange.Full)
        capturer.goBack()
        capturer.reload()
        assertFalse(state.isLoading)
        advance(5_000)
        assertEquals(1, goBackCount)
        assertEquals(0, reloadCount)
    }

    @Test
    fun 撮影に失敗したら画面に残りもう一度撮れる() = runTest {
        start { if (captureCount == 1) null else byteArrayOf(captureCount.toByte()) }
        showPage()
        capturer.capture(CaptureRange.Full)
        runCurrent()
        assertTrue(state.isCaptureFailed)
        assertEquals(0, shutterCount)
        assertTrue(state.canCapture)
        assertTrue(captured.isEmpty())

        capturer.capture(CaptureRange.Full)
        runCurrent()
        assertContentEquals(byteArrayOf(2), captured.single())
    }

    @Test
    fun 撮影が5秒で終わらなければ失敗にする() = runTest {
        start {
            delay(60_000)
            byteArrayOf(1)
        }
        showPage()
        capturer.capture(CaptureRange.Full)
        advance(4_999)
        assertTrue(state.isCapturing)
        assertFalse(state.isCaptureFailed)
        advance(1)
        assertFalse(state.isCapturing)
        assertTrue(state.isCaptureFailed)
        assertTrue(captured.isEmpty())
    }

    @Test
    fun 撮り終えたときに画面がRESUMEDでなければ結果を捨てる() = runTest {
        start {
            delay(1_000)
            byteArrayOf(1)
        }
        showPage()
        capturer.capture(CaptureRange.Full)
        advance(500)
        screenState.value = Lifecycle.State.STARTED
        advance(1_000)
        assertTrue(captured.isEmpty())
        assertFalse(state.isCapturing)
        assertFalse(state.isCaptureFailed)
    }

    @Test
    fun シャッターの演出は写し終えてから始め終わるまで画像を渡さない() = runTest {
        shutterMillis = 300
        start {
            delay(1_000)
            byteArrayOf(1)
        }
        showPage()
        capturer.capture(CaptureRange.Full)
        advance(999)
        assertEquals(0, shutterCount)
        advance(1)
        assertEquals(1, shutterCount)
        advance(299)
        assertTrue(captured.isEmpty())
        assertTrue(state.isCapturing)
        advance(1)
        assertContentEquals(byteArrayOf(1), captured.single())
    }

    @Test
    fun シャッターの演出は画像の変換を待たずに始める() = runTest {
        shutterMillis = 300
        convertMillis = 500
        start()
        showPage()
        capturer.capture(CaptureRange.Full)
        runCurrent()
        assertEquals(1, shutterCount)
        advance(499)
        assertTrue(captured.isEmpty())
        advance(1)
        assertContentEquals(byteArrayOf(1), captured.single())
    }

    @Test
    fun シャッターの演出の間に画面がRESUMEDでなくなれば結果を捨てる() = runTest {
        shutterMillis = 300
        start()
        showPage()
        capturer.capture(CaptureRange.Full)
        advance(100)
        screenState.value = Lifecycle.State.STARTED
        advance(200)
        assertTrue(captured.isEmpty())
        assertFalse(state.isCapturing)
        assertFalse(state.isCaptureFailed)
    }

    @Test
    fun 撮影中に読み込みに失敗したら結果を捨てる() = runTest {
        start {
            delay(1_000)
            byteArrayOf(1)
        }
        showPage()
        capturer.capture(CaptureRange.Full)
        advance(500)
        capturer.onLoadFailed()
        advance(1_000)
        assertTrue(captured.isEmpty())
        assertFalse(state.isCapturing)
        assertFalse(state.isCaptureFailed)
    }

    @Test
    fun 一度も表示できずに失敗したら最初から開き直す() = runTest {
        capturer.onLoadStarted()
        capturer.onLoadFailed(isPageKept = true)
        assertEquals(PageLoadFailure.PAGE_LOST, state.loadFailure)
        assertTrue(state.isPageHidden)
        assertFalse(state.isLoading)
        assertFalse(state.canCapture)

        // 失敗の後に届くエラーのページの表示や完了は、成功にしない
        capturer.onPageVisible()
        capturer.onPageLoaded()
        assertEquals(PageLoadFailure.PAGE_LOST, state.loadFailure)
        assertFalse(state.canCapture)
    }

    @Test
    fun 表示の異常終了は表示済みでも最初から開き直す() = runTest {
        showPage()
        capturer.onPageCrashed()
        assertEquals(PageLoadFailure.PAGE_LOST, state.loadFailure)
        assertFalse(state.canCapture)

        showPage()
        assertEquals(PageLoadFailure.PAGE_LOST, state.loadFailure)
        assertFalse(state.canCapture)
    }

    @Test
    fun 前のページが残る失敗ではそのまま撮れて次のページの表示で消える() = runTest {
        start()
        showPage()
        capturer.onLoadStarted()
        capturer.onLoadFailed(isPageKept = true)
        capturer.onPageLoaded()
        assertEquals(PageLoadFailure.PAGE_KEPT, state.loadFailure)
        assertFalse(state.isPageHidden)
        assertFalse(state.isLoading)
        assertTrue(state.canCapture)
        capturer.capture(CaptureRange.Full)
        runCurrent()
        assertEquals(1, captured.size)
    }

    @Test
    fun 表示が替わる失敗ではページを隠し次のページが表示されるまで撮れない() = runTest {
        showPage()
        capturer.onLoadStarted()
        capturer.onLoadFailed(isPageKept = false)
        capturer.onPageVisible()
        capturer.onPageLoaded()
        assertEquals(PageLoadFailure.PAGE_REPLACED, state.loadFailure)
        assertTrue(state.isPageHidden)
        assertFalse(state.canCapture)

        // 読み込みが始まっただけでは消さない
        capturer.onLoadStarted()
        assertEquals(PageLoadFailure.PAGE_REPLACED, state.loadFailure)
        capturer.onPageVisible()
        assertNull(state.loadFailure)
        assertTrue(state.canCapture)
    }

    @Test
    fun 表示が替わった後の読み直しに失敗しても隠したままにする() = runTest {
        start()
        showPage()
        capturer.onLoadStarted()
        capturer.onLoadFailed(isPageKept = false)
        capturer.reload()
        runCurrent()
        assertEquals(1, reloadCount)
        assertTrue(state.isLoading)

        capturer.onLoadStarted()
        capturer.onLoadFailed(isPageKept = true)
        assertEquals(PageLoadFailure.PAGE_REPLACED, state.loadFailure)
        assertFalse(state.isLoading)
        assertFalse(state.canCapture)
    }

    @Test
    fun 読み直しを止めたら読み込み中を終えて理由を持つ() = runTest {
        showPage()
        capturer.onLoadStarted()
        capturer.onLoadFailed(isPageKept = false)
        capturer.reload()
        capturer.onReloadBlocked()
        assertEquals(BlockedAction.RELOAD, state.blockedAction)
        assertEquals(PageLoadFailure.PAGE_REPLACED, state.loadFailure)
        assertFalse(state.isLoading)
        assertFalse(state.isMoveBlocked)
    }

    @Test
    fun 表示中のページの読み直しを止めたらページを残して理由を見せる() = runTest {
        showPage()
        capturer.reload()
        capturer.onReloadBlocked()
        assertFalse(state.isLoading)
        assertEquals(BlockedAction.RELOAD, state.blockedAction)
        assertTrue(state.isMoveBlocked)
        assertTrue(state.canCapture)
        assertTrue(state.canRefresh)
    }

    @Test
    fun 再読み込みは読み直せるページがあるときだけ受け付ける() {
        assertFalse(ManualCaptureState().canRefresh)
        assertTrue(ManualCaptureState(isVisible = true).canRefresh)
        assertFalse(ManualCaptureState(isVisible = true, isCapturing = true).canRefresh)
        assertTrue(ManualCaptureState(loadFailure = PageLoadFailure.PAGE_LOST).canRefresh)
        assertFalse(
            ManualCaptureState(
                isVisible = true,
                loadFailure = PageLoadFailure.PAGE_REPLACED,
                blockedAction = BlockedAction.NAVIGATION
            ).canRefresh
        )
    }

    @Test
    fun 送り直しになる移動を止めたら今のページを残し次のページで消える() = runTest {
        showPage()
        capturer.onLoadStarted()
        capturer.onResendBlocked()
        assertFalse(state.isLoading)
        assertEquals(BlockedAction.RESEND, state.blockedAction)
        assertTrue(state.isMoveBlocked)
        assertTrue(state.canCapture)

        capturer.onLoadStarted()
        capturer.onPageVisible()
        assertNull(state.blockedAction)
        assertFalse(state.isMoveBlocked)
    }

    @Test
    fun 開けない移動先を止めたらページを残し今のページの完了では消さない() = runTest {
        showPage()
        capturer.onLoadStarted()
        capturer.onNavigationBlocked()
        assertEquals(BlockedAction.NAVIGATION, state.blockedAction)
        assertTrue(state.isMoveBlocked)
        assertTrue(state.canCapture)
        assertFalse(state.isLoading)

        capturer.onPageLoaded()
        capturer.onPageVisible()
        assertEquals(BlockedAction.NAVIGATION, state.blockedAction)

        capturer.onLoadStarted()
        assertEquals(BlockedAction.NAVIGATION, state.blockedAction)
        capturer.onPageVisible()
        assertNull(state.blockedAction)
    }

    @Test
    fun 開けない移動先でページが残らなければ隠して理由を持ち次のページで消える() = runTest {
        start()
        showPage()
        capturer.onLoadStarted()
        capturer.onNavigationBlocked(isPageKept = false)
        // 失敗の後に届くエラーのページの表示や完了では消さない
        capturer.onPageVisible()
        capturer.onPageLoaded()
        assertEquals(PageLoadFailure.PAGE_REPLACED, state.loadFailure)
        assertEquals(BlockedAction.NAVIGATION, state.blockedAction)
        assertTrue(state.isPageHidden)
        assertFalse(state.isMoveBlocked)
        assertFalse(state.canReload)
        assertFalse(state.canCapture)
        assertFalse(state.isLoading)

        capturer.goBack()
        runCurrent()
        assertEquals(1, goBackCount)
        capturer.onLoadStarted()
        assertTrue(state.isPageHidden)
        assertEquals(BlockedAction.NAVIGATION, state.blockedAction)
        capturer.onPageVisible()
        assertNull(state.loadFailure)
        assertNull(state.blockedAction)
        assertTrue(state.canCapture)
    }

    // Android で、最初のページを開く途中の転送が http への通信の禁止で失敗した場合
    @Test
    fun 表示する前に移動が止まってページが残らなければ最初から開き直す() = runTest {
        capturer.onLoadStarted()
        capturer.onNavigationBlocked(isPageKept = false)
        capturer.onPageVisible()
        capturer.onPageLoaded()
        assertEquals(PageLoadFailure.PAGE_LOST, state.loadFailure)
        assertNull(state.blockedAction)
        assertTrue(state.canReload)
        assertFalse(state.canCapture)
        assertFalse(state.isLoading)
    }

    @Test
    fun 開けない移動先の後の通信の失敗では読み直せる() = runTest {
        showPage()
        capturer.onLoadStarted()
        capturer.onNavigationBlocked(isPageKept = false)
        capturer.onLoadStarted()
        capturer.onLoadFailed()
        assertEquals(PageLoadFailure.PAGE_REPLACED, state.loadFailure)
        assertNull(state.blockedAction)
        assertTrue(state.canReload)
    }

    @Test
    fun 前のページが残る失敗の後に移動を止めたら失敗の表示を消す() = runTest {
        showPage()
        capturer.onLoadStarted()
        capturer.onLoadFailed(isPageKept = true)
        capturer.onNavigationBlocked()
        assertNull(state.loadFailure)
        assertEquals(BlockedAction.NAVIGATION, state.blockedAction)
    }

    @Test
    fun 表示する前に移動を止めたら失敗にする() = runTest {
        capturer.onNavigationBlocked()
        assertEquals(PageLoadFailure.PAGE_LOST, state.loadFailure)
        assertNull(state.blockedAction)
        assertTrue(state.canReload)
        assertFalse(state.isMoveBlocked)
        assertFalse(state.canCapture)
    }
}
