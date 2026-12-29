package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.CategoryRepositoryContract
import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.CancellationException

class DeleteCategoryUseCase(
    private val categoryRepository: CategoryRepositoryContract
) : DeleteCategoryUseCaseContract {
    override suspend operator fun invoke(categoryId: Long): RunStatus<Unit> {
        if (categoryId == Category.OTHER_ID) return RunStatus.Error("「その他」は削除できません")
        return try {
            categoryRepository.delete(categoryId)
            RunStatus.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logd(message = "種類を削除できませんでした: ${e.message}")
            RunStatus.Error("種類を削除できませんでした")
        }
    }
}
