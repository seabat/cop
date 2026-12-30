package dev.seabat.cop.ui.screens.home

import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets

/** ホームの表示内容。読み込めない欄があっても、ほかの欄は表示する */
data class HomeState(
    val reservations: RunStatus<HomeReservations>,
    val reports: RunStatus<HomeReports>,
    val favorites: RunStatus<List<Sweets>>
)

/**
 * @property upcoming これからの予約。近い順に、ホームに出す件数だけ
 * @property waitingCount 日時を過ぎて、レポートを待っている予約の件数
 */
data class HomeReservations(
    val upcoming: List<Reservation>,
    val waitingCount: Int
)

/** @property recent レポート。新しい順に、ホームに出す件数だけ */
data class HomeReports(
    val recent: List<Report>,
    val statistics: ReportStatistics
)
