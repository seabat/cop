package dev.seabat.cop.ui.screens.shop.detail

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MockShopDetailViewModel : ShopDetailViewModelContract {
    override val shop: StateFlow<RunStatus<Shop>> =
        MutableStateFlow(
            RunStatus.Success(
                Shop(
                    id = 1,
                    name = "パティスリー さくら",
                    area = "東京・自由が丘",
                    phoneNumber = "03-0000-0000",
                    url = "https://example.com",
                    mapUrl = "https://maps.google.com",
                    rating = 4,
                    memo = "いちごのタルトは午前中に売り切れる"
                )
            )
        )
    override val deleteStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Idle())

    override fun delete() = Unit

    override fun clearDeleteError() = Unit
}
