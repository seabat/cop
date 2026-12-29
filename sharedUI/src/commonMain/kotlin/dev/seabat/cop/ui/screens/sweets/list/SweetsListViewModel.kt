package dev.seabat.cop.ui.screens.sweets.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.domain.usecase.ObserveCategoriesUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveSweetsListUseCaseContract
import dev.seabat.cop.domain.usecase.SetSweetsFavoriteUseCaseContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class SweetsListViewModel(
    observeSweetsListUseCase: ObserveSweetsListUseCaseContract,
    observeCategoriesUseCase: ObserveCategoriesUseCaseContract,
    private val setSweetsFavoriteUseCase: SetSweetsFavoriteUseCaseContract
) : ViewModel(),
    SweetsListViewModelContract {
    private val _state = MutableStateFlow<RunStatus<SweetsListState>>(RunStatus.Loading())
    override val state: StateFlow<RunStatus<SweetsListState>> = _state.asStateFlow()

    private val _favoriteStatus = MutableStateFlow<RunStatus<Unit>>(RunStatus.Idle())
    override val favoriteStatus: StateFlow<RunStatus<Unit>> = _favoriteStatus.asStateFlow()

    private val selectedCategoryId = MutableStateFlow<Long?>(null)
    private val sort = MutableStateFlow(SweetsSort.NEWEST)

    init {
        viewModelScope.launch {
            combine(
                observeSweetsListUseCase(),
                observeCategoriesUseCase(),
                selectedCategoryId,
                sort
            ) { sweetsStatus, categoriesStatus, categoryId, sort ->
                val sweets = sweetsStatus.data
                if (sweets == null) {
                    RunStatus.Error(sweetsStatus.message.orEmpty())
                } else {
                    // 種類を読み込めなくても、一覧は絞り込みなしで表示する
                    RunStatus.Success(createState(sweets, categoriesStatus.data.orEmpty(), categoryId, sort))
                }
            }.collect { _state.value = it }
        }
    }

    private fun createState(
        sweets: List<Sweets>,
        categories: List<Category>,
        categoryId: Long?,
        sort: SweetsSort
    ): SweetsListState {
        val usedCategories = categories.filter { category -> sweets.any { it.categoryId == category.id } }
        // 絞り込み中の種類のスイーツがなくなったら、すべてを表示する
        val validCategoryId = categoryId?.takeIf { id -> usedCategories.any { it.id == id } }
        val filtered = if (validCategoryId == null) sweets else sweets.filter { it.categoryId == validCategoryId }
        return SweetsListState(
            sweets =
                when (sort) {
                    SweetsSort.NEWEST -> filtered
                    // 評価が同じなら新しい順のまま
                    SweetsSort.RATING -> filtered.sortedByDescending { it.rating ?: NO_RATING }
                },
            categories = usedCategories,
            selectedCategoryId = validCategoryId,
            sort = sort
        )
    }

    override fun selectCategory(categoryId: Long?) {
        selectedCategoryId.value = categoryId
    }

    override fun selectSort(sort: SweetsSort) {
        this.sort.value = sort
    }

    override fun setFavorite(sweetsId: Long, isFavorite: Boolean) {
        viewModelScope.launch { _favoriteStatus.value = setSweetsFavoriteUseCase(sweetsId, isFavorite) }
    }

    override fun clearFavoriteError() {
        _favoriteStatus.value = RunStatus.Idle()
    }

    private companion object {
        /** 評価なしを最後にするための、どの評価よりも低い値 */
        const val NO_RATING = -1.0
    }
}
