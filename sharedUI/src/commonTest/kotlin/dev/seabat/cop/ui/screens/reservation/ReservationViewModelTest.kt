package dev.seabat.cop.ui.screens.reservation

import androidx.lifecycle.SavedStateHandle
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.domain.usecase.ConvertImageUseCaseContract
import dev.seabat.cop.domain.usecase.DeleteReservationUseCaseContract
import dev.seabat.cop.domain.usecase.DownloadImageUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveReservationUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveReservationsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveShopsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveSweetsListUseCaseContract
import dev.seabat.cop.domain.usecase.SaveReservationUseCaseContract
import dev.seabat.cop.ui.components.ShopAndSweets
import dev.seabat.cop.ui.screens.reservation.detail.ReservationDetailViewModel
import dev.seabat.cop.ui.screens.reservation.edit.ReservationCapturePage
import dev.seabat.cop.ui.screens.reservation.edit.ReservationEditViewModel
import dev.seabat.cop.ui.screens.reservation.edit.ReservationForm
import dev.seabat.cop.ui.screens.reservation.list.ReservationListViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ReservationViewModelTest {
    private val now = LocalDateTime(2026, 12, 31, 14, 5)
    private val reservation =
        Reservation(
            id = 3,
            dateTime = LocalDateTime(2027, 1, 2, 9, 30),
            shopId = 7,
            shopName = "店",
            sweetsName = "タルト",
            phoneNumber = "03-1111-1111",
            url = "https://example.com"
        )
    private val shop = Shop(id = 7, name = "店", phoneNumber = "03-1111-1111")
    private val otherShop = Shop(id = 8, name = "別の店", phoneNumber = "03-2222-2222")
    private val noPhoneShop = Shop(id = 9, name = "番号なしの店")
    private val shops = listOf(shop, otherShop, noPhoneShop)
    private val source = MutableStateFlow<RunStatus<Reservation>>(RunStatus.Success(reservation))
    private val saved = mutableListOf<Reservation>()
    private val savedImageChanges = mutableListOf<ImageChange>()
    private var saveResult: RunStatus<Long> = RunStatus.Success(3)
    private var convert: suspend (ByteArray) -> RunStatus<ByteArray> = { RunStatus.Success(it) }
    private val tart = Sweets(id = 11, name = "タルト", shopId = 7, shopName = "店", url = "https://example.com/tart")
    private val pudding = Sweets(id = 12, name = "プリン", shopId = 7, shopName = "店", url = "https://example.com/pudding")
    private val noUrl = Sweets(id = 13, name = "大福", shopId = 7, shopName = "店")
    private val sweets = listOf(tart, pudding, noUrl)

    private val observeReservation =
        object : ObserveReservationUseCaseContract {
            override fun invoke(reservationId: Long) = source
        }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun editViewModel(reservationId: Long, handle: SavedStateHandle = SavedStateHandle()) =
        ReservationEditViewModel(
            reservationId,
            handle,
            observeReservation,
            object : SaveReservationUseCaseContract {
                override suspend fun invoke(reservation: Reservation, imageChange: ImageChange): RunStatus<Long> {
                    saved += reservation
                    savedImageChanges += imageChange
                    return saveResult
                }
            },
            object : ObserveShopsUseCaseContract {
                override fun invoke() = MutableStateFlow<RunStatus<List<Shop>>>(RunStatus.Success(shops))
            },
            object : ObserveSweetsListUseCaseContract {
                override fun invoke() = MutableStateFlow<RunStatus<List<Sweets>>>(RunStatus.Success(emptyList()))
            },
            object : ConvertImageUseCaseContract {
                override suspend fun invoke(imageBytes: ByteArray) = convert(imageBytes)
            },
            object : DownloadImageUseCaseContract {
                override suspend fun invoke(url: String) = RunStatus.Error<ByteArray>("使わない")
            },
            now
        )

    @Test
    fun 日時を過ぎた予約はレポート待ちに移る() = runTest {
        var current = now
        val list =
            listOf(
                reservation.copy(id = 1, dateTime = LocalDateTime(2026, 12, 1, 9, 0)),
                reservation.copy(id = 2, dateTime = LocalDateTime(2026, 12, 31, 14, 5)),
                reservation.copy(id = 3, dateTime = LocalDateTime(2026, 12, 31, 14, 6)),
                reservation.copy(id = 4, dateTime = LocalDateTime(2027, 1, 1, 0, 0))
            )
        val viewModel =
            ReservationListViewModel(
                object : ObserveReservationsUseCaseContract {
                    override fun invoke() = MutableStateFlow<RunStatus<List<Reservation>>>(RunStatus.Success(list))
                },
                getNow = { current }
            )
        advanceUntilIdle()
        val before = viewModel.reservations.value.data!!
        assertEquals(listOf(3L, 4L), before.upcoming.map { it.id })
        assertEquals(listOf(2L, 1L), before.waiting.map { it.id })

        current = LocalDateTime(2026, 12, 31, 14, 6)
        viewModel.refresh()
        advanceUntilIdle()
        val after = viewModel.reservations.value.data!!
        assertEquals(listOf(4L), after.upcoming.map { it.id })
        assertEquals(listOf(3L, 2L, 1L), after.waiting.map { it.id })
    }

    @Test
    fun 新規登録は翌日の正午から始まり名前を入れるまで保存しない() = runTest {
        val viewModel = editViewModel(0)
        viewModel.save()
        advanceUntilIdle()
        assertTrue(saved.isEmpty())

        viewModel.updateForm { it.copy(names = ShopAndSweets(shopName = " 店 ", sweetsName = " プリン ")) }
        viewModel.save()
        viewModel.save()
        advanceUntilIdle()
        assertEquals(
            Reservation(dateTime = LocalDateTime(2027, 1, 1, 12, 0), shopName = "店", sweetsName = "プリン"),
            saved.single()
        )
    }

    @Test
    fun 編集では今の内容を読み込みそのまま保存できる() = runTest {
        val viewModel = editViewModel(3)
        advanceUntilIdle()
        viewModel.save()
        advanceUntilIdle()
        assertEquals(reservation, saved.single())
    }

    @Test
    fun アプリが終了させられても入力内容を復元する() = runTest {
        val handle = SavedStateHandle()
        editViewModel(3, handle).also { advanceUntilIdle() }.updateForm { it.copy(url = "途中") }
        val restored = editViewModel(3, handle)
        advanceUntilIdle()
        assertEquals("途中", restored.form.value.url)
    }

    @Test
    fun お店を選ぶと電話番号が入り選び直すと入れ替わる() {
        val names = ShopAndSweets()
        val selected = ReservationForm(dateTime = now).withNames(names.withShop(shop), shops, emptyList())
        assertEquals("03-1111-1111", selected.phoneNumber)
        assertEquals("03-2222-2222", selected.withNames(names.withShop(otherShop), shops, emptyList()).phoneNumber)
        assertEquals("", selected.withNames(names.withShop(noPhoneShop), shops, emptyList()).phoneNumber)
        assertEquals("", selected.withNames(names.withShopName("知らない店"), shops, emptyList()).phoneNumber)
        assertEquals("03-1111-1111", selected.withNames(selected.names.withSweetsName("タルト"), shops, emptyList()).phoneNumber)
    }

    @Test
    fun 手で入れた電話番号はお店を選んでも変えない() {
        val typed = ReservationForm(dateTime = now, phoneNumber = "090")
        val selected = typed.withNames(ShopAndSweets().withShop(shop), shops, emptyList())
        assertEquals("090", selected.phoneNumber)
        assertEquals("090", selected.withNames(selected.names.withShop(otherShop), shops, emptyList()).phoneNumber)
    }

    @Test
    fun 撮った画像を付けて保存し外すと外す指定で保存する() = runTest {
        val viewModel = editViewModel(3)
        advanceUntilIdle()
        viewModel.importImage(byteArrayOf(1))
        advanceUntilIdle()
        assertContentEquals(byteArrayOf(1), viewModel.image.value.preview as ByteArray)

        viewModel.importImage(byteArrayOf(2))
        advanceUntilIdle()
        assertContentEquals(byteArrayOf(2), viewModel.image.value.preview as ByteArray)

        viewModel.removeImage()
        assertNull(viewModel.image.value.preview)
        viewModel.save()
        advanceUntilIdle()
        assertEquals(listOf<ImageChange>(ImageChange.Remove), savedImageChanges)
    }

    @Test
    fun 編集では保存済みの画像を表示しそのまま保存すると変えない() = runTest {
        source.value = RunStatus.Success(reservation.copy(imagePath = "/images/old.jpg"))
        val viewModel = editViewModel(3)
        advanceUntilIdle()
        assertEquals("/images/old.jpg", viewModel.image.value.preview)

        viewModel.save()
        advanceUntilIdle()
        assertEquals(listOf<ImageChange>(ImageChange.Keep), savedImageChanges)
    }

    @Test
    fun 画像の変換中は保存しない() = runTest {
        val converted = CompletableDeferred<RunStatus<ByteArray>>()
        convert = { converted.await() }
        val viewModel = editViewModel(3)
        advanceUntilIdle()
        viewModel.importImage(byteArrayOf(1))
        advanceUntilIdle()
        assertIs<RunStatus.Loading<Unit>>(viewModel.importStatus.value)
        viewModel.save()
        advanceUntilIdle()
        assertTrue(saved.isEmpty())

        converted.complete(RunStatus.Success(byteArrayOf(9)))
        advanceUntilIdle()
        viewModel.save()
        advanceUntilIdle()
        val change = assertIs<ImageChange.Replace>(savedImageChanges.single())
        assertContentEquals(byteArrayOf(9), change.imageBytes)
    }

    @Test
    fun 画像の変換に失敗したら理由を持ち元の画像を残す() = runTest {
        source.value = RunStatus.Success(reservation.copy(imagePath = "/images/old.jpg"))
        convert = { RunStatus.Error("変換できません") }
        val viewModel = editViewModel(3)
        advanceUntilIdle()
        viewModel.importImage(byteArrayOf(1))
        advanceUntilIdle()
        assertEquals("変換できません", viewModel.importStatus.value.message)
        assertEquals("/images/old.jpg", viewModel.image.value.preview)
    }

    @Test
    fun 保存に失敗したら理由と撮った画像を残してもう一度保存できる() = runTest {
        saveResult = RunStatus.Error("予約を保存できませんでした")
        val viewModel = editViewModel(3)
        advanceUntilIdle()
        viewModel.importImage(byteArrayOf(1))
        advanceUntilIdle()
        viewModel.save()
        advanceUntilIdle()
        assertEquals("予約を保存できませんでした", viewModel.saveStatus.value.message)
        assertContentEquals(byteArrayOf(1), viewModel.image.value.preview as ByteArray)

        saveResult = RunStatus.Success(3)
        viewModel.save()
        advanceUntilIdle()
        assertEquals(2, saved.size)
        assertIs<RunStatus.Success<Long>>(viewModel.saveStatus.value)
    }

    @Test
    fun 登録済みのスイーツを選ぶとURLが入り選び直すと入れ替わる() {
        val names = ShopAndSweets()
        val selected = ReservationForm(dateTime = now).withNames(names.withSweets(tart), shops, sweets)
        assertEquals("https://example.com/tart", selected.url)
        assertEquals(
            "https://example.com/pudding",
            selected.withNames(selected.names.withSweets(pudding), shops, sweets).url
        )
        assertEquals("", selected.withNames(selected.names.withSweets(noUrl), shops, sweets).url)
        assertEquals("", selected.withNames(selected.names.withSweetsName("知らない"), shops, sweets).url)
    }

    @Test
    fun 手で入れたURLはスイーツを選んでも変えない() {
        val typed = ReservationForm(dateTime = now, url = "https://example.com/reserve")
        val selected = typed.withNames(ShopAndSweets().withSweets(tart), shops, sweets)
        assertEquals("https://example.com/reserve", selected.url)
        assertEquals(
            "https://example.com/reserve",
            selected.withNames(selected.names.withSweets(pudding), shops, sweets).url
        )
    }

    @Test
    fun URLの欄が空ならつながっているスイーツのページを開く() {
        val form = ReservationForm(dateTime = now, names = ShopAndSweets().withSweets(tart))
        assertEquals(ReservationCapturePage.Available("https://example.com/tart"), form.capturePage(sweets))
        assertEquals(
            ReservationCapturePage.Available("https://example.com/reserve"),
            form.copy(url = "https://example.com/reserve").capturePage(sweets)
        )
    }

    @Test
    fun 使えるURLがなければ開くページがない() {
        assertEquals(ReservationCapturePage.NoUrl, ReservationForm(dateTime = now).capturePage(sweets))
        assertEquals(
            ReservationCapturePage.NoUrl,
            ReservationForm(dateTime = now, names = ShopAndSweets().withSweets(noUrl), url = "  ").capturePage(sweets)
        )
    }

    @Test
    fun httpや開けない形のURLは開かない() {
        listOf("http://example.com", "HTTP://example.com", "ftp://example.com", "https://", "予約 ページ").forEach {
            assertEquals(ReservationCapturePage.NotHttps, ReservationForm(dateTime = now, url = it).capturePage(sweets), it)
        }
    }

    @Test
    fun httpsのないURLは補って開く() {
        assertEquals(
            ReservationCapturePage.Available("https://example.com/reserve"),
            ReservationForm(dateTime = now, url = " example.com/reserve ").capturePage(sweets)
        )
    }

    private val capturedUrl = "https://example.com/captured"

    private fun ReservationForm.change(change: ShopAndSweets.() -> ShopAndSweets) = withNames(names.change(), shops, sweets)

    /** 登録済みのスイーツを選んだ後に撮影した予約 */
    private fun capturedForm() = ReservationForm(dateTime = now).change { withSweets(tart) }.withCapturedUrl(capturedUrl)

    @Test
    fun 撮影で入ったURLを手で直すとスイーツを選んでも変えない() {
        val edited = capturedForm().copy(url = "$capturedUrl?edited")
        assertEquals("$capturedUrl?edited", edited.change { withSweets(pudding) }.url)
    }

    @Test
    fun 撮ったページのURLは手で入れたURLも置き換え次に撮るページになる() {
        val typed = ReservationForm(dateTime = now, url = "https://example.com/typed")
        val captured = typed.withCapturedUrl(capturedUrl)
        assertEquals(capturedUrl, captured.url)
        assertEquals(ReservationCapturePage.Available(capturedUrl), captured.capturePage(sweets))
        assertEquals("$capturedUrl/next", captured.withCapturedUrl("$capturedUrl/next").url)
    }

    @Test
    fun 撮ったページのURLを取得できなければ変えない() {
        val form = capturedForm()
        listOf(null, "", "  ").forEach { assertEquals(form, form.withCapturedUrl(it), "url=$it") }
    }

    @Test
    fun 撮影の後に別のスイーツを選ぶとそのスイーツのURLに替わる() {
        assertEquals(pudding.url, capturedForm().change { withSweets(pudding) }.url)
    }

    @Test
    fun 撮影の後にURLのないスイーツを選ぶとURLが空になり開くページがない() {
        val selected = capturedForm().change { withSweets(noUrl) }
        assertEquals("", selected.url)
        assertEquals(ReservationCapturePage.NoUrl, selected.capturePage(sweets))
    }

    @Test
    fun 撮影の後に名前や店を変えても撮ったページのURLは残りスイーツを選ぶと替わる() {
        val changes: List<ShopAndSweets.() -> ShopAndSweets> =
            listOf({ withSweetsName("知らない") }, { withShopName("知らない店") }, { withShop(otherShop) })
        changes.forEach { change ->
            val changed = capturedForm().change(change)
            assertEquals(capturedUrl, changed.url)
            // 同じスイーツの選び直しを含む
            assertEquals(tart.url, changed.change { withSweets(tart) }.url)
            assertEquals(pudding.url, changed.change { withSweets(pudding) }.url)
        }
    }

    @Test
    fun スイーツを候補から選んでいない予約でも撮ったページのURLは選ぶまで残る() {
        val captured =
            ReservationForm(dateTime = now)
                .change { withSweetsName("手入力") }
                .withCapturedUrl(capturedUrl)
        val changed = captured.change { withSweetsName("別の名前") }.change { withShopName("知らない店") }
        assertEquals(capturedUrl, changed.url)
        assertEquals(tart.url, changed.change { withSweets(tart) }.url)
    }

    @Test
    fun スイーツを選び直した後に手で入れた同じURLは撮影で入ったものと扱わない() {
        val typed = capturedForm().change { withSweets(pudding) }.copy(url = capturedUrl)
        assertEquals(capturedUrl, typed.change { withSweets(tart) }.url)
    }

    @Test
    fun 撮ったページのURLは保存され開き直した後はスイーツを選んでも変えない() = runTest {
        val viewModel = editViewModel(3)
        advanceUntilIdle()
        viewModel.updateForm { it.withCapturedUrl(capturedUrl) }
        viewModel.save()
        advanceUntilIdle()
        assertEquals(capturedUrl, saved.single().url)

        source.value = RunStatus.Success(saved.single().copy(sweetsId = tart.id))
        val reopened = editViewModel(3)
        advanceUntilIdle()
        assertEquals(capturedUrl, reopened.form.value.url)
        assertEquals(capturedUrl, reopened.form.value.change { withSweets(pudding) }.url)
    }

    @Test
    fun 開き直した予約のURLがスイーツのURLと同じなら選び直すと替わる() {
        val form = ReservationForm.from(reservation.copy(sweetsId = tart.id, url = tart.url))
        assertEquals(pudding.url, form.change { withSweets(pudding) }.url)
    }

    @Test
    fun アプリが終了させられても撮影で入ったURLと分かる() = runTest {
        val handle = SavedStateHandle()
        editViewModel(0, handle).updateForm { it.withCapturedUrl(capturedUrl) }
        val restored = editViewModel(0, handle)
        advanceUntilIdle()
        assertEquals(tart.url, restored.form.value.change { withSweets(tart) }.url)
    }

    @Test
    fun 削除後は見つからない表示にしない() = runTest {
        val viewModel =
            ReservationDetailViewModel(
                3,
                observeReservation,
                object : DeleteReservationUseCaseContract {
                    override suspend fun invoke(reservationId: Long): RunStatus<Unit> {
                        source.value = RunStatus.Error("予約が見つかりません")
                        return RunStatus.Success(Unit)
                    }
                }
            )
        advanceUntilIdle()
        viewModel.delete()
        advanceUntilIdle()
        assertIs<RunStatus.Success<Unit>>(viewModel.deleteStatus.value)
        assertEquals("タルト", viewModel.reservation.value.data?.sweetsName)
    }
}
