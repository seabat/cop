package dev.seabat.cop.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.usecase.ObserveReportsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveReservationsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveSweetsListUseCaseContract
import dev.seabat.cop.domain.util.currentDateTime
import dev.seabat.cop.ui.screens.reservation.list.ReservationGroups
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime

class HomeViewModel(
    observeReservationsUseCase: ObserveReservationsUseCaseContract,
    observeReportsUseCase: ObserveReportsUseCaseContract,
    observeSweetsListUseCase: ObserveSweetsListUseCaseContract,
    private val getNow: () -> LocalDateTime = ::currentDateTime
) : ViewModel(),
    HomeViewModelContract {
    private val now = MutableStateFlow(getNow())

    /** 統計に表示する年。null なら今年 */
    private val selectedYear = MutableStateFlow<Int?>(null)

    private val _state = MutableStateFlow<RunStatus<HomeState>>(RunStatus.Loading())
    override val state: StateFlow<RunStatus<HomeState>> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                observeReservationsUseCase(),
                observeReportsUseCase(),
                observeSweetsListUseCase(),
                now,
                selectedYear
            ) { reservations, reports, sweets, now, year ->
                RunStatus.Success(
                    HomeState(
                        reservations = reservations.convert { createReservations(it, now) },
                        reports = reports.convert { createReports(it, year ?: now.year, now.year) },
                        favorites = sweets.convert { list -> list.filter { it.isFavorite } }
                    )
                )
            }.collect { _state.value = it }
        }
    }

    private fun createReservations(reservations: List<Reservation>, now: LocalDateTime): HomeReservations {
        val groups = ReservationGroups.from(reservations, now)
        return HomeReservations(upcoming = groups.upcoming.take(MAX_ITEMS), waitingCount = groups.waiting.size)
    }

    private fun createReports(reports: List<Report>, year: Int, currentYear: Int): HomeReports =
        HomeReports(
            recent = reports.take(MAX_ITEMS),
            statistics = ReportStatistics.from(reports, selectedYear = year, currentYear = currentYear)
        )

    override fun refresh() {
        now.value = getNow()
    }

    override fun showPreviousYear() = moveYear { statistics -> (statistics.year - 1).takeIf { statistics.hasPrevious } }

    override fun showNextYear() = moveYear { statistics -> (statistics.year + 1).takeIf { statistics.hasNext } }

    private fun moveYear(getYear: (ReportStatistics) -> Int?) {
        val statistics =
            _state.value.data
                ?.reports
                ?.data
                ?.statistics ?: return
        getYear(statistics)?.let { selectedYear.value = it }
    }

    private fun <T, R> RunStatus<T>.convert(transform: (T) -> R): RunStatus<R> {
        val value = data
        return if (value == null) RunStatus.Error(message.orEmpty()) else RunStatus.Success(transform(value))
    }

    private companion object {
        /** 予約とレポートを、それぞれ何件まで出すか */
        const val MAX_ITEMS = 3
    }
}
