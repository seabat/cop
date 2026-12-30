package dev.seabat.cop.ui.screens.home

import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.domain.usecase.ObserveReportsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveReservationsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveSweetsListUseCaseContract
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
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private var now = LocalDateTime(2026, 12, 31, 14, 5)
    private val reservations = MutableStateFlow<RunStatus<List<Reservation>>>(RunStatus.Success(emptyList()))
    private val reports = MutableStateFlow<RunStatus<List<Report>>>(RunStatus.Success(emptyList()))
    private val sweets = MutableStateFlow<RunStatus<List<Sweets>>>(RunStatus.Success(emptyList()))

    private val HomeViewModel.home get() = state.value.data!!
    private val HomeViewModel.statistics get() = home.reports.data!!.statistics

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel() =
        HomeViewModel(
            object : ObserveReservationsUseCaseContract {
                override fun invoke() = reservations
            },
            object : ObserveReportsUseCaseContract {
                override fun invoke() = reports
            },
            object : ObserveSweetsListUseCaseContract {
                override fun invoke() = sweets
            },
            getNow = { now }
        )

    private fun reservation(id: Long, dateTime: LocalDateTime) =
        Reservation(id = id, dateTime = dateTime, shopName = "店", sweetsName = "タルト")

    private fun report(id: Long, year: Int, month: Int) =
        Report(id = id, dateTime = LocalDateTime(year, month, 1, 12, 0), shopName = "店", sweetsName = "タルト", rating = 4)

    @Test
    fun これからの予約を3件まで出しレポート待ちは件数だけ数える() = runTest {
        reservations.value =
            RunStatus.Success(
                listOf(reservation(1, LocalDateTime(2026, 12, 1, 9, 0)), reservation(2, LocalDateTime(2026, 12, 31, 14, 6))) +
                    (1..3).map { reservation(it + 2L, LocalDateTime(2027, 1, it, 9, 0)) }
            )
        val viewModel = createViewModel()
        advanceUntilIdle()
        val before = viewModel.home.reservations.data!!
        assertEquals(listOf(2L, 3L, 4L), before.upcoming.map { it.id })
        assertEquals(1, before.waitingCount)

        now = LocalDateTime(2026, 12, 31, 14, 6)
        viewModel.refresh()
        advanceUntilIdle()
        val after = viewModel.home.reservations.data!!
        assertEquals(listOf(3L, 4L, 5L), after.upcoming.map { it.id })
        assertEquals(2, after.waitingCount)
    }

    @Test
    fun レポートは新しい3件でお気に入りは全件を出す() = runTest {
        reports.value = RunStatus.Success((5L downTo 1L).map { report(it, 2026, it.toInt()) })
        sweets.value =
            RunStatus.Success((1L..6L).map { Sweets(id = it, name = "タルト", shopName = "店", isFavorite = it != 2L) })
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(listOf(5L, 4L, 3L), viewModel.home.reports.data!!.recent.map { it.id })
        assertEquals(listOf(1L, 3L, 4L, 5L, 6L), viewModel.home.favorites.data!!.map { it.id })
    }

    @Test
    fun 統計は今年から始まり最も古いレポートの年まで戻れる() = runTest {
        reports.value =
            RunStatus.Success(listOf(report(4, 2026, 12), report(3, 2026, 12), report(2, 2026, 1), report(1, 2024, 3)))
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(2026, viewModel.statistics.year)
        assertEquals(listOf(1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2), viewModel.statistics.monthlyCounts)
        assertEquals(3, viewModel.statistics.total)
        assertFalse(viewModel.statistics.hasNext)

        viewModel.showNextYear()
        advanceUntilIdle()
        assertEquals(2026, viewModel.statistics.year)

        // レポートのない年も、間にあれば表示する
        viewModel.showPreviousYear()
        advanceUntilIdle()
        assertEquals(2025, viewModel.statistics.year)
        assertEquals(0, viewModel.statistics.total)
        assertTrue(viewModel.statistics.hasPrevious && viewModel.statistics.hasNext)

        repeat(2) {
            viewModel.showPreviousYear()
            advanceUntilIdle()
        }
        assertEquals(2024, viewModel.statistics.year)
        assertFalse(viewModel.statistics.hasPrevious)

        // 表示中の年のレポートがなくなったら、残っている範囲の年に移る
        reports.value = RunStatus.Success(listOf(report(4, 2026, 12)))
        advanceUntilIdle()
        assertEquals(2026, viewModel.statistics.year)
    }

    @Test
    fun 先の年のレポートがあればその年まで進める() {
        val statistics = ReportStatistics.from(listOf(report(1, 2027, 1)), selectedYear = 2026, currentYear = 2026)
        assertEquals(2026, statistics.year)
        assertTrue(statistics.hasNext)
        assertFalse(statistics.hasPrevious)
    }

    @Test
    fun 読み込めない欄があってもほかの欄は出す() = runTest {
        reports.value = RunStatus.Error("レポートを読み込めませんでした")
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertIs<RunStatus.Error<HomeReports>>(viewModel.home.reports)
        assertIs<RunStatus.Success<HomeReservations>>(viewModel.home.reservations)
        assertIs<RunStatus.Success<List<Sweets>>>(viewModel.home.favorites)
    }
}
