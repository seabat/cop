package dev.seabat.cop.ui.screens.report.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.usecase.DeleteReportUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveReportUseCaseContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReportDetailViewModel(
    private val reportId: Long,
    observeReportUseCase: ObserveReportUseCaseContract,
    private val deleteReportUseCase: DeleteReportUseCaseContract
) : ViewModel(),
    ReportDetailViewModelContract {
    private val _report = MutableStateFlow<RunStatus<Report>>(RunStatus.Loading())
    override val report: StateFlow<RunStatus<Report>> = _report.asStateFlow()

    private val _deleteStatus = MutableStateFlow<RunStatus<Unit>>(RunStatus.Idle())
    override val deleteStatus: StateFlow<RunStatus<Unit>> = _deleteStatus.asStateFlow()

    init {
        viewModelScope.launch {
            observeReportUseCase(reportId).collect { status ->
                // 自分で削除した後は「見つかりません」を出さず、画面が閉じるまで今の内容を残す
                val isDeleting = _deleteStatus.value is RunStatus.Loading || _deleteStatus.value is RunStatus.Success
                if (!(status is RunStatus.Error && isDeleting)) _report.value = status
            }
        }
    }

    override fun delete() {
        if (_deleteStatus.value !is RunStatus.Idle) return
        _deleteStatus.value = RunStatus.Loading()
        viewModelScope.launch { _deleteStatus.value = deleteReportUseCase(reportId) }
    }

    override fun clearDeleteError() {
        if (_deleteStatus.value is RunStatus.Error) _deleteStatus.value = RunStatus.Idle()
    }
}
