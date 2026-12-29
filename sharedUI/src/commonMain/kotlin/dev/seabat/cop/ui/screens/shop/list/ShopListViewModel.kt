package dev.seabat.cop.ui.screens.shop.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.usecase.ObserveShopsUseCaseContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ShopListViewModel(
    observeShopsUseCase: ObserveShopsUseCaseContract
) : ViewModel(),
    ShopListViewModelContract {
    private val _shops = MutableStateFlow<RunStatus<List<Shop>>>(RunStatus.Loading())
    override val shops: StateFlow<RunStatus<List<Shop>>> = _shops.asStateFlow()

    init {
        viewModelScope.launch {
            observeShopsUseCase().collect { _shops.value = it }
        }
    }
}
