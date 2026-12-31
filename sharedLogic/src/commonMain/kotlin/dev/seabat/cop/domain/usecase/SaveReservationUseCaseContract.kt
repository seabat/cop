package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus

interface SaveReservationUseCaseContract {
    /**
     * 予約を登録・更新し、画像を保存する
     *
     * 店名とスイーツ名が登録済みのものと同じなら、そのお店・スイーツにつなぐ。未登録でも、お店とスイーツは登録しない
     *
     * @return 成功したら予約の ID
     */
    suspend operator fun invoke(reservation: Reservation, imageChange: ImageChange): RunStatus<Long>
}
