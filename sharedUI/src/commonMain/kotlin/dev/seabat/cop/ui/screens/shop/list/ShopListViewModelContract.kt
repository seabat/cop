package dev.seabat.cop.ui.screens.shop.list

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import kotlinx.coroutines.flow.StateFlow

interface ShopListViewModelContract {
    val shops: StateFlow<RunStatus<List<Shop>>>
}
