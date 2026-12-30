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
import dev.seabat.cop.ui.screens.reservation.edit.ReservationEditViewModel
import dev.seabat.cop.ui.screens.reservation.edit.ReservationForm
import dev.seabat.cop.ui.screens.reservation.list.ReservationListViewModel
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
import kotlin.test.assertEquals
import kotlin.test.assertIs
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
                    return RunStatus.Success(3)
                }
            },
            object : ObserveShopsUseCaseContract {
                override fun invoke() = MutableStateFlow<RunStatus<List<Shop>>>(RunStatus.Success(shops))
            },
            object : ObserveSweetsListUseCaseContract {
                override fun invoke() = MutableStateFlow<RunStatus<List<Sweets>>>(RunStatus.Success(emptyList()))
            },
            object : ConvertImageUseCaseContract {
                override suspend fun invoke(imageBytes: ByteArray) = RunStatus.Success(imageBytes)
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
