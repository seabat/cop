package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.SweetsRepositoryContract
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class ObserveSweetsUseCase(
    private val sweetsRepository: SweetsRepositoryContract
) : ObserveSweetsUseCaseContract {
    override operator fun invoke(sweetsId: Long): Flow<RunStatus<Sweets>> =
        sweetsRepository
            .observeSweets(sweetsId)
            .map { sweets -> if (sweets == null) RunStatus.Error("スイーツが見つかりません") else RunStatus.Success(sweets) }
            .catch { e ->
                logd(message = "スイーツを読み込めませんでした: ${e.message}")
                emit(RunStatus.Error("スイーツを読み込めませんでした"))
            }
}
