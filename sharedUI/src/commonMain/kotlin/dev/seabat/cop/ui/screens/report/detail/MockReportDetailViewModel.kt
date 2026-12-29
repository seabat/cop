package dev.seabat.cop.ui.screens.report.detail

import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDateTime

class MockReportDetailViewModel : ReportDetailViewModelContract {
    override val report: StateFlow<RunStatus<Report>> =
        MutableStateFlow(
            RunStatus.Success(
                Report(
                    id = 1,
                    dateTime = LocalDateTime(2026, 12, 29, 14, 5),
                    shopId = 1,
                    shopName = "パティスリー さくら",
                    sweetsId = 1,
                    sweetsName = "いちごのタルト",
                    rating = 5,
                    comment = "いちごが大きくて甘い。生地はさくさく"
                )
            )
        )
    override val deleteStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Idle())

    override fun delete() = Unit

    override fun clearDeleteError() = Unit
}
