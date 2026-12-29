package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ImageRepositoryContract
import dev.seabat.cop.data.repository.SweetsRepositoryContract
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class DeleteSweetsUseCase(
    private val sweetsRepository: SweetsRepositoryContract,
    private val imageRepository: ImageRepositoryContract
) : DeleteSweetsUseCaseContract {
    override suspend operator fun invoke(sweetsId: Long): RunStatus<Unit> =
        withContext(NonCancellable) {
            try {
                val fileName = sweetsRepository.findImageFileName(sweetsId)
                sweetsRepository.delete(sweetsId)
                fileName?.let { imageRepository.deleteQuietly(it) }
                RunStatus.Success(Unit)
            } catch (e: Exception) {
                logd(message = "スイーツを削除できませんでした: ${e.message}")
                RunStatus.Error("スイーツを削除できませんでした")
            }
        }
}
