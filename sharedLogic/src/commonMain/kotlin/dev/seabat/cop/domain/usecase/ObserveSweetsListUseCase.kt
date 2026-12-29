package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.SweetsRepositoryContract
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class ObserveSweetsListUseCase(
    private val sweetsRepository: SweetsRepositoryContract
) : ObserveSweetsListUseCaseContract {
    override operator fun invoke(): Flow<RunStatus<List<Sweets>>> =
        sweetsRepository
            .observeSweetsList()
            .map<List<Sweets>, RunStatus<List<Sweets>>> { RunStatus.Success(it) }
            .catch { e ->
                logd(message = "スイーツの一覧を読み込めませんでした: ${e.message}")
                emit(RunStatus.Error("スイーツを読み込めませんでした"))
            }
}
