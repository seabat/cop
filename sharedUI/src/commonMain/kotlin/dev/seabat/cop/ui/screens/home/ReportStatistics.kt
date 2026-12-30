package dev.seabat.cop.ui.screens.home

import dev.seabat.cop.domain.model.Report
import kotlinx.datetime.number

/**
 * 1年分の、月別のレポートの件数
 *
 * @property monthlyCounts 1月から12月までの件数
 * @property hasPrevious 前の年に切り替えられるか
 * @property hasNext 次の年に切り替えられるか
 */
data class ReportStatistics(
    val year: Int,
    val monthlyCounts: List<Int>,
    val hasPrevious: Boolean,
    val hasNext: Boolean
) {
    val total: Int get() = monthlyCounts.sum()

    companion object {
        private const val MONTHS = 12

        /**
         * 切り替えられるのは、レポートがある最も古い年から今年まで。
         * 先の日付のレポートがあれば、その年まで進める
         *
         * @param selectedYear 表示する年。切り替えられる範囲の外なら、範囲の端の年にする
         */
        fun from(reports: List<Report>, selectedYear: Int, currentYear: Int): ReportStatistics {
            val years = reports.map { it.dateTime.year } + currentYear
            val year = selectedYear.coerceIn(years.min(), years.max())
            val counts =
                reports
                    .filter { it.dateTime.year == year }
                    .groupingBy { it.dateTime.month.number }
                    .eachCount()
            return ReportStatistics(
                year = year,
                monthlyCounts = List(MONTHS) { counts[it + 1] ?: 0 },
                hasPrevious = year > years.min(),
                hasNext = year < years.max()
            )
        }
    }
}
