package dev.seabat.cop.ui.screens.sweets.list

import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MockSweetsListViewModel(
    state: SweetsListState =
        SweetsListState(
            sweets =
                listOf(
                    Sweets(
                        id = 2,
                        name = "いちごのタルト",
                        shopName = "パティスリー さくら",
                        price = 680,
                        categoryName = "タルト・パイ",
                        isFavorite = true,
                        rating = 4.5
                    ),
                    Sweets(id = 1, name = "豆大福", shopName = "甘味処 こまち", categoryName = "和菓子")
                ),
            categories = listOf(Category(3, "タルト・パイ"), Category(11, "和菓子"))
        )
) : SweetsListViewModelContract {
    override val state: StateFlow<RunStatus<SweetsListState>> = MutableStateFlow(RunStatus.Success(state))
    override val favoriteStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Idle())

    override fun selectCategory(categoryId: Long?) = Unit

    override fun selectSort(sort: SweetsSort) = Unit

    override fun setFavorite(sweetsId: Long, isFavorite: Boolean) = Unit

    override fun clearFavoriteError() = Unit
}
