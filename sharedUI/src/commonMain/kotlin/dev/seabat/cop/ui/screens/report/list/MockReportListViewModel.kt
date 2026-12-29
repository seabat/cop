package dev.seabat.cop.ui.screens.report.list

import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDateTime

class MockReportListViewModel : ReportListViewModelContract {
    override val reports: StateFlow<RunStatus<List<Report>>> =
        MutableStateFlow(
            RunStatus.Success(
                listOf(
                    Report(
                        id = 2,
                        dateTime = LocalDateTime(2026, 12, 29, 14, 5),
                        shopName = "パティスリー さくら",
                        sweetsName = "いちごのタルト",
                        rating = 5,
                        comment = "いちごが大きくて甘い。生地はさくさく"
                    ),
                    Report(
                        id = 1,
                        dateTime = LocalDateTime(2026, 11, 3, 10, 30),
                        shopName = "甘味処 こまち",
                        sweetsName = "豆大福",
                        rating = 4
                    )
                )
            )
        )
}
