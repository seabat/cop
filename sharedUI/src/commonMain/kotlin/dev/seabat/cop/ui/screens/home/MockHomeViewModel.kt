package dev.seabat.cop.ui.screens.home

import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDateTime

class MockHomeViewModel(
    state: HomeState = sampleState
) : HomeViewModelContract {
    override val state: StateFlow<RunStatus<HomeState>> = MutableStateFlow(RunStatus.Success(state))

    override fun refresh() = Unit

    override fun showPreviousYear() = Unit

    override fun showNextYear() = Unit

    companion object {
        private val sampleState =
            HomeState(
                reservations =
                    RunStatus.Success(
                        HomeReservations(
                            upcoming =
                                listOf(
                                    Reservation(
                                        id = 1,
                                        dateTime = LocalDateTime(2026, 12, 31, 14, 0),
                                        shopName = "パティスリー さくら",
                                        sweetsName = "いちごのタルト"
                                    )
                                ),
                            waitingCount = 2
                        )
                    ),
                reports =
                    RunStatus.Success(
                        HomeReports(
                            recent =
                                listOf(
                                    Report(
                                        id = 1,
                                        dateTime = LocalDateTime(2026, 12, 29, 14, 5),
                                        shopName = "甘味処 こまち",
                                        sweetsName = "豆大福",
                                        rating = 4
                                    )
                                ),
                            statistics =
                                ReportStatistics(
                                    year = 2026,
                                    monthlyCounts = listOf(2, 5, 3, 0, 1, 4, 8, 6, 2, 3, 12, 1),
                                    hasPrevious = true,
                                    hasNext = false
                                )
                        )
                    ),
                favorites =
                    RunStatus.Success(
                        listOf(
                            Sweets(
                                id = 2,
                                name = "いちごのタルト",
                                shopName = "パティスリー さくら",
                                isFavorite = true,
                                rating = 4.5
                            ),
                            Sweets(id = 1, name = "豆大福", shopName = "甘味処 こまち", isFavorite = true)
                        )
                    )
            )

        /** 記録が1件もない状態 */
        val emptyState =
            HomeState(
                reservations = RunStatus.Success(HomeReservations(upcoming = emptyList(), waitingCount = 0)),
                reports =
                    RunStatus.Success(
                        HomeReports(
                            recent = emptyList(),
                            statistics =
                                ReportStatistics(
                                    year = 2026,
                                    monthlyCounts = List(12) { 0 },
                                    hasPrevious = false,
                                    hasNext = false
                                )
                        )
                    ),
                favorites = RunStatus.Success(emptyList())
            )
    }
}
