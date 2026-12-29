package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.CategoryRepositoryContract
import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class ObserveCategoriesUseCase(
    private val categoryRepository: CategoryRepositoryContract
) : ObserveCategoriesUseCaseContract {
    override operator fun invoke(): Flow<RunStatus<List<Category>>> =
        categoryRepository
            .observeCategories()
            .map<List<Category>, RunStatus<List<Category>>> { RunStatus.Success(it) }
            .catch { e ->
                logd(message = "種類の一覧を読み込めませんでした: ${e.message}")
                emit(RunStatus.Error("種類を読み込めませんでした"))
            }
}
