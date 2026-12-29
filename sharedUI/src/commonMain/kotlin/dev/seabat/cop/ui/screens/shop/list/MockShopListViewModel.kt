package dev.seabat.cop.ui.screens.shop.list

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MockShopListViewModel(
    shops: List<Shop> =
        listOf(
            Shop(id = 1, name = "パティスリー さくら", area = "東京・自由が丘", rating = 5),
            Shop(id = 2, name = "甘味処 こまち", area = "京都・祇園")
        )
) : ShopListViewModelContract {
    override val shops: StateFlow<RunStatus<List<Shop>>> = MutableStateFlow(RunStatus.Success(shops))
}
