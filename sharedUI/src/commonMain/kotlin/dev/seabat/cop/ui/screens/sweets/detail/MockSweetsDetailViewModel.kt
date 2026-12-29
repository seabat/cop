package dev.seabat.cop.ui.screens.sweets.detail

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MockSweetsDetailViewModel : SweetsDetailViewModelContract {
    override val sweets: StateFlow<RunStatus<Sweets>> =
        MutableStateFlow(
            RunStatus.Success(
                Sweets(
                    id = 1,
                    name = "いちごのタルト",
                    shopId = 1,
                    shopName = "パティスリー さくら",
                    url = "https://example.com",
                    memo = "午前中に売り切れる",
                    price = 680,
                    size = "直径 8cm",
                    categoryName = "タルト・パイ",
                    isFavorite = true,
                    rating = 4.5
                )
            )
        )
    override val deleteStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Idle())
    override val favoriteStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Idle())

    override fun setFavorite(isFavorite: Boolean) = Unit

    override fun delete() = Unit

    override fun clearErrors() = Unit
}
