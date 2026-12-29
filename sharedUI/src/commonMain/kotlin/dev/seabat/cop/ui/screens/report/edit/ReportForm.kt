package dev.seabat.cop.ui.screens.report.edit

import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.ui.components.ShopAndSweets
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/**
 * レポートの登録画面の入力内容
 *
 * @property rating 未入力なら null
 */
@Serializable
data class ReportForm(
    val dateTime: LocalDateTime,
    val names: ShopAndSweets = ShopAndSweets(),
    val rating: Int? = null,
    val comment: String = ""
) {
    val canSave: Boolean get() = names.isFilled && rating != null

    /** [canSave] が true のときだけ呼ぶ */
    fun toReport(id: Long) =
        Report(
            id = id,
            dateTime = dateTime,
            shopId = names.shopId,
            shopName = names.shopName.trim(),
            sweetsId = names.sweetsId,
            sweetsName = names.sweetsName.trim(),
            rating = requireNotNull(rating),
            comment = comment.trim()
        )

    companion object {
        fun from(report: Report) =
            ReportForm(
                dateTime = report.dateTime,
                names = ShopAndSweets(report.shopId, report.shopName, report.sweetsId, report.sweetsName),
                rating = report.rating,
                comment = report.comment
            )

        /** 予約から書くレポート。評価と感想のほかを入力済みにする */
        fun from(reservation: Reservation) =
            ReportForm(
                dateTime = reservation.dateTime,
                names =
                    ShopAndSweets(
                        reservation.shopId,
                        reservation.shopName,
                        reservation.sweetsId,
                        reservation.sweetsName
                    )
            )
    }
}
