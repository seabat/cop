package dev.seabat.cop.ui.screens.report.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.usecase.ObserveReportsUseCaseContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReportListViewModel(
    observeReportsUseCase: ObserveReportsUseCaseContract
) : ViewModel(),
    ReportListViewModelContract {
    private val _reports = MutableStateFlow<RunStatus<List<Report>>>(RunStatus.Loading())
    override val reports: StateFlow<RunStatus<List<Report>>> = _reports.asStateFlow()

    init {
        viewModelScope.launch { observeReportsUseCase().collect { _reports.value = it } }
    }
}
