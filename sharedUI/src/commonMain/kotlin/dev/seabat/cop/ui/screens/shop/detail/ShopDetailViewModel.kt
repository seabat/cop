package dev.seabat.cop.ui.screens.shop.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.usecase.DeleteShopUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveShopUseCaseContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ShopDetailViewModel(
    private val shopId: Long,
    observeShopUseCase: ObserveShopUseCaseContract,
    private val deleteShopUseCase: DeleteShopUseCaseContract
) : ViewModel(),
    ShopDetailViewModelContract {
    private val _shop = MutableStateFlow<RunStatus<Shop>>(RunStatus.Loading())
    override val shop: StateFlow<RunStatus<Shop>> = _shop.asStateFlow()

    private val _deleteStatus = MutableStateFlow<RunStatus<Unit>>(RunStatus.Idle())
    override val deleteStatus: StateFlow<RunStatus<Unit>> = _deleteStatus.asStateFlow()

    init {
        viewModelScope.launch {
            observeShopUseCase(shopId).collect { status ->
                // 自分で削除した後は「見つかりません」を出さず、画面が閉じるまで今の内容を残す
                val isDeleting = _deleteStatus.value is RunStatus.Loading || _deleteStatus.value is RunStatus.Success
                if (!(status is RunStatus.Error && isDeleting)) _shop.value = status
            }
        }
    }

    override fun delete() {
        if (_deleteStatus.value !is RunStatus.Idle) return
        _deleteStatus.value = RunStatus.Loading()
        viewModelScope.launch { _deleteStatus.value = deleteShopUseCase(shopId) }
    }

    override fun clearDeleteError() {
        _deleteStatus.value = RunStatus.Idle()
    }
}
