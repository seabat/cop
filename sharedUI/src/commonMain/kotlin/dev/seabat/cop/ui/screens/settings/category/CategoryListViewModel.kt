package dev.seabat.cop.ui.screens.settings.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.usecase.DeleteCategoryUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveCategoriesUseCaseContract
import dev.seabat.cop.domain.usecase.SaveCategoryUseCaseContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CategoryListViewModel(
    observeCategoriesUseCase: ObserveCategoriesUseCaseContract,
    private val saveCategoryUseCase: SaveCategoryUseCaseContract,
    private val deleteCategoryUseCase: DeleteCategoryUseCaseContract
) : ViewModel(),
    CategoryListViewModelContract {
    private val _categories = MutableStateFlow<RunStatus<List<Category>>>(RunStatus.Loading())
    override val categories: StateFlow<RunStatus<List<Category>>> = _categories.asStateFlow()

    private val _saveStatus = MutableStateFlow<RunStatus<Unit>>(RunStatus.Idle())
    override val saveStatus: StateFlow<RunStatus<Unit>> = _saveStatus.asStateFlow()

    private val _deleteStatus = MutableStateFlow<RunStatus<Unit>>(RunStatus.Idle())
    override val deleteStatus: StateFlow<RunStatus<Unit>> = _deleteStatus.asStateFlow()

    init {
        viewModelScope.launch { observeCategoriesUseCase().collect { _categories.value = it } }
    }

    override fun save(category: Category) {
        if (_saveStatus.value is RunStatus.Loading) return
        _saveStatus.value = RunStatus.Loading()
        viewModelScope.launch { _saveStatus.value = saveCategoryUseCase(category) }
    }

    override fun delete(categoryId: Long) {
        if (_deleteStatus.value is RunStatus.Loading) return
        _deleteStatus.value = RunStatus.Loading()
        viewModelScope.launch { _deleteStatus.value = deleteCategoryUseCase(categoryId) }
    }

    override fun clearStatus() {
        _saveStatus.value = RunStatus.Idle()
        _deleteStatus.value = RunStatus.Idle()
    }
}
