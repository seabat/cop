package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.CategoryRepositoryContract
import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.CancellationException

class SaveCategoryUseCase(
    private val categoryRepository: CategoryRepositoryContract
) : SaveCategoryUseCaseContract {
    override suspend operator fun invoke(category: Category): RunStatus<Unit> {
        val name = category.name.trim()
        if (name.isEmpty()) return RunStatus.Error("種類の名前を入力してください")
        if (category.isOther) return RunStatus.Error("「その他」は変更できません")
        return try {
            val sameName = categoryRepository.findByName(name)
            if (sameName != null && sameName.id != category.id) {
                RunStatus.Error("同じ名前の種類があります")
            } else {
                categoryRepository.save(category.copy(name = name))
                RunStatus.Success(Unit)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logd(message = "種類を保存できませんでした: ${e.message}")
            RunStatus.Error("種類を保存できませんでした")
        }
    }
}
