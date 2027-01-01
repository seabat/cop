package dev.seabat.cop.ui.media

import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class WebPageCapturerTest {
    private val screenState = MutableStateFlow(Lifecycle.State.RESUMED)
    private val captured = mutableListOf<ByteArray>()
    private val failed = mutableListOf<WebPageCaptureError>()
    private var captureCount = 0
    private val capturer = WebPageCapturer(screenState, { captured += it }, { failed += it })

    /** 撮るたびに、何回目かを中身にした画像を返す */
    private fun TestScope.start(capture: suspend () -> ByteArray? = { byteArrayOf(captureCount.toByte()) }): Job {
        val job =
            launch {
                capturer.run(
                    object : WebPage {
                        override suspend fun capture(range: CaptureRange, onShot: () -> Unit): CapturedWebPage? {
                            captureCount++
                            return capture.invoke()?.let { CapturedWebPage(it, url = null) }
                        }

                        override fun goBack() = Unit

                        override fun reload() = Unit
                    }
                )
            }
        runCurrent()
        return job
    }

    private fun TestScope.advance(millis: Long) {
        advanceTimeBy(millis)
        runCurrent()
    }

    private fun assertNothingReported() {
        assertEquals(0, captured.size)
        assertEquals(emptyList(), failed)
    }

    @Test
    fun 読み込みの完了から2秒後に撮る() = runTest {
        val job = start()
        capturer.onPageVisible()
        capturer.onPageLoaded()

        advance(1_999)
        assertEquals(0, captureCount)
        advance(1)
        assertContentEquals(byteArrayOf(1), captured.single())
        assertEquals(emptyList(), failed)
        assertTrue(job.isCompleted)
    }

    @Test
    fun 別のページへ移ったら次の完了を待つ() = runTest {
        start()
        capturer.onPageLoaded()
        advance(1_000)
        capturer.onLoadStarted()
        advance(3_000)
        assertNothingReported()

        capturer.onPageLoaded()
        advance(2_000)
        assertEquals(1, captured.size)
    }

    @Test
    fun 表示が始まらないまま15秒たつと時間切れにする() = runTest {
        start()
        advance(14_999)
        assertNothingReported()
        advance(1)
        assertEquals(listOf(WebPageCaptureError.TIMEOUT), failed)
        assertEquals(0, captureCount)
    }

    @Test
    fun 表示が始まっていれば読み込みが終わらなくても15秒で撮る() = runTest {
        start()
        capturer.onPageVisible()
        advance(14_999)
        assertNothingReported()
        advance(1)
        assertEquals(1, captured.size)
        assertEquals(emptyList(), failed)
    }

    @Test
    fun 読み込みに失敗したら待たずに知らせる() = runTest {
        start()
        capturer.onLoadFailed()
        runCurrent()
        assertEquals(listOf(WebPageCaptureError.LOAD_FAILED), failed)
        assertEquals(0, captureCount)
    }

    @Test
    fun 失敗の後に完了が届いても失敗にする() = runTest {
        start()
        capturer.onPageLoaded()
        advance(1_000)
        capturer.onLoadFailed()
        capturer.onPageLoaded()
        advanceUntilIdle()
        assertEquals(listOf(WebPageCaptureError.LOAD_FAILED), failed)
        assertEquals(0, captureCount)
    }

    @Test
    fun 表示する前に移動を止めたら失敗にする() = runTest {
        start()
        capturer.onNavigationBlocked()
        // 空のページの完了だけが届くことがある
        capturer.onPageLoaded()
        advanceUntilIdle()
        assertEquals(listOf(WebPageCaptureError.LOAD_FAILED), failed)
        assertEquals(0, captureCount)
    }

    @Test
    fun 表示した後に移動を止めても無視して撮る() = runTest {
        start()
        capturer.onPageVisible()
        capturer.onNavigationBlocked()
        capturer.onPageLoaded()
        advanceUntilIdle()
        assertEquals(1, captured.size)
        assertEquals(emptyList(), failed)
    }

    @Test
    fun 表示した後でも移動が止まってページが残らなければ失敗にする() = runTest {
        start()
        capturer.onPageVisible()
        capturer.onNavigationBlocked(isPageKept = false)
        capturer.onPageLoaded()
        advanceUntilIdle()
        assertEquals(listOf(WebPageCaptureError.LOAD_FAILED), failed)
        assertEquals(0, captureCount)
    }

    @Test
    fun 画像にできなければ撮影の失敗を知らせる() = runTest {
        start { null }
        capturer.onPageLoaded()
        advanceUntilIdle()
        assertEquals(listOf(WebPageCaptureError.CAPTURE_FAILED), failed)
        assertEquals(0, captured.size)
    }

    @Test
    fun 撮影が5秒で終わらなければ撮影の失敗を知らせる() = runTest {
        start {
            delay(60_000)
            byteArrayOf(1)
        }
        capturer.onPageLoaded()
        advance(2_000 + 4_999)
        assertNothingReported()
        advance(1)
        assertEquals(listOf(WebPageCaptureError.CAPTURE_FAILED), failed)
    }

    @Test
    fun 画面がRESUMEDでない間は撮影も知らせもせず戻ったら撮る() = runTest {
        screenState.value = Lifecycle.State.STARTED
        val job = start()
        capturer.onPageLoaded()
        advance(60_000)
        assertEquals(0, captureCount)
        assertNothingReported()

        screenState.value = Lifecycle.State.RESUMED
        runCurrent()
        assertEquals(1, captured.size)
        assertTrue(job.isCompleted)
    }

    @Test
    fun 画面が閉じたら何も知らせない() = runTest {
        screenState.value = Lifecycle.State.CREATED
        val job = start()
        capturer.onLoadFailed()
        screenState.value = Lifecycle.State.DESTROYED
        advance(60_000)
        assertEquals(0, captureCount)
        assertNothingReported()
        assertFalse(job.isCompleted)
        job.cancel()
    }

    @Test
    fun 撮影の途中で画面が外れたら捨てて戻ったら撮り直す() = runTest {
        start {
            val number = captureCount
            delay(1_000)
            byteArrayOf(number.toByte())
        }
        capturer.onPageLoaded()
        advance(2_500)
        assertEquals(1, captureCount)

        screenState.value = Lifecycle.State.STARTED
        advance(10_000)
        assertNothingReported()

        screenState.value = Lifecycle.State.RESUMED
        advance(1_000)
        assertContentEquals(byteArrayOf(2), captured.single())
        assertEquals(emptyList(), failed)
    }

    @Test
    fun 撮り終えた直後に画面が外れていたら知らせず戻ったら撮り直す() = runTest {
        // 撮影の取り消しが届く前に撮り終わる場合
        start {
            if (captureCount == 1) screenState.value = Lifecycle.State.STARTED
            byteArrayOf(captureCount.toByte())
        }
        capturer.onPageLoaded()
        advance(10_000)
        assertNothingReported()

        screenState.value = Lifecycle.State.RESUMED
        runCurrent()
        assertContentEquals(byteArrayOf(2), captured.single())
    }

    @Test
    fun 離れている間の読み込みの失敗は戻ったときに知らせる() = runTest {
        start()
        screenState.value = Lifecycle.State.CREATED
        capturer.onLoadFailed()
        advance(1_000)
        assertNothingReported()

        screenState.value = Lifecycle.State.RESUMED
        runCurrent()
        assertEquals(listOf(WebPageCaptureError.LOAD_FAILED), failed)
    }

    @Test
    fun 離れている間も時間は進み戻ったときに時間切れを知らせる() = runTest {
        start()
        screenState.value = Lifecycle.State.CREATED
        advance(20_000)
        assertNothingReported()

        screenState.value = Lifecycle.State.RESUMED
        runCurrent()
        assertEquals(listOf(WebPageCaptureError.TIMEOUT), failed)
    }

    @Test
    fun 知らせは1回だけ() = runTest {
        start()
        capturer.onPageLoaded()
        advanceUntilIdle()

        screenState.value = Lifecycle.State.STARTED
        runCurrent()
        screenState.value = Lifecycle.State.RESUMED
        capturer.onLoadStarted()
        capturer.onPageLoaded()
        capturer.onLoadFailed()
        advanceUntilIdle()

        assertEquals(1, captureCount)
        assertEquals(1, captured.size)
        assertEquals(emptyList(), failed)
    }
}
