package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.RunStatus

interface SetSweetsFavoriteUseCaseContract {
    /** お気に入りに入れる・外す */
    suspend operator fun invoke(sweetsId: Long, isFavorite: Boolean): RunStatus<Unit>
}
