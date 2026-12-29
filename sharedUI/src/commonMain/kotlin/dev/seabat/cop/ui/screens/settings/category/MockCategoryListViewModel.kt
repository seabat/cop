package dev.seabat.cop.ui.screens.settings.category

import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MockCategoryListViewModel : CategoryListViewModelContract {
    override val categories: StateFlow<RunStatus<List<Category>>> =
        MutableStateFlow(
            RunStatus.Success(listOf(Category(2, "ケーキ"), Category(3, "タルト・パイ"), Category(Category.OTHER_ID, "その他")))
        )
    override val saveStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Idle())
    override val deleteStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Idle())

    override fun save(category: Category) = Unit

    override fun delete(categoryId: Long) = Unit

    override fun clearStatus() = Unit
}
