package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus

interface SaveReportUseCaseContract {
    /**
     * レポートを登録・更新し、画像を保存する
     *
     * 店名とスイーツ名が登録済みのものと同じなら、そのお店・スイーツにつなぐ。未登録でも、お店とスイーツは登録しない
     *
     * @param reservationId レポートの元になった予約。保存できたら予約と、予約の画像を削除する。なければ null
     * @return 成功したらレポートの ID
     */
    suspend operator fun invoke(report: Report, imageChange: ImageChange, reservationId: Long? = null): RunStatus<Long>
}
