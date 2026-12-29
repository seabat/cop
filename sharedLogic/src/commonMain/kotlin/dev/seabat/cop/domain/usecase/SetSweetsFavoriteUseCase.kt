package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.SweetsRepositoryContract
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.CancellationException

class SetSweetsFavoriteUseCase(
    private val sweetsRepository: SweetsRepositoryContract
) : SetSweetsFavoriteUseCaseContract {
    override suspend operator fun invoke(sweetsId: Long, isFavorite: Boolean): RunStatus<Unit> =
        try {
            sweetsRepository.setFavorite(sweetsId, isFavorite)
            RunStatus.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logd(message = "お気に入りを変更できませんでした: ${e.message}")
            RunStatus.Error("お気に入りを変更できませんでした")
        }
}
