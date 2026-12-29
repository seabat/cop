package dev.seabat.cop.ui.screens.sweets.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.domain.usecase.DeleteSweetsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveSweetsUseCaseContract
import dev.seabat.cop.domain.usecase.SetSweetsFavoriteUseCaseContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SweetsDetailViewModel(
    private val sweetsId: Long,
    observeSweetsUseCase: ObserveSweetsUseCaseContract,
    private val deleteSweetsUseCase: DeleteSweetsUseCaseContract,
    private val setSweetsFavoriteUseCase: SetSweetsFavoriteUseCaseContract
) : ViewModel(),
    SweetsDetailViewModelContract {
    private val _sweets = MutableStateFlow<RunStatus<Sweets>>(RunStatus.Loading())
    override val sweets: StateFlow<RunStatus<Sweets>> = _sweets.asStateFlow()

    private val _deleteStatus = MutableStateFlow<RunStatus<Unit>>(RunStatus.Idle())
    override val deleteStatus: StateFlow<RunStatus<Unit>> = _deleteStatus.asStateFlow()

    private val _favoriteStatus = MutableStateFlow<RunStatus<Unit>>(RunStatus.Idle())
    override val favoriteStatus: StateFlow<RunStatus<Unit>> = _favoriteStatus.asStateFlow()

    init {
        viewModelScope.launch {
            observeSweetsUseCase(sweetsId).collect { status ->
                // 自分で削除した後は「見つかりません」を出さず、画面が閉じるまで今の内容を残す
                val isDeleting = _deleteStatus.value is RunStatus.Loading || _deleteStatus.value is RunStatus.Success
                if (!(status is RunStatus.Error && isDeleting)) _sweets.value = status
            }
        }
    }

    override fun setFavorite(isFavorite: Boolean) {
        viewModelScope.launch { _favoriteStatus.value = setSweetsFavoriteUseCase(sweetsId, isFavorite) }
    }

    override fun delete() {
        if (_deleteStatus.value !is RunStatus.Idle) return
        _deleteStatus.value = RunStatus.Loading()
        viewModelScope.launch { _deleteStatus.value = deleteSweetsUseCase(sweetsId) }
    }

    override fun clearErrors() {
        if (_deleteStatus.value is RunStatus.Error) _deleteStatus.value = RunStatus.Idle()
        if (_favoriteStatus.value is RunStatus.Error) _favoriteStatus.value = RunStatus.Idle()
    }
}
