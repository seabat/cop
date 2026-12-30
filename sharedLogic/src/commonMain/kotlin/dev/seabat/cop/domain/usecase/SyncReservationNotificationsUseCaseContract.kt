package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.RunStatus

interface SyncReservationNotificationsUseCaseContract {
    /** 端末に登録した通知を、今ある予約に合わせる */
    suspend operator fun invoke(): RunStatus<Unit>
}
