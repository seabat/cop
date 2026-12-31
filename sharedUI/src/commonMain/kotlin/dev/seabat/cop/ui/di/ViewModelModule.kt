package dev.seabat.cop.ui.di

import dev.seabat.cop.ui.AppViewModel
import dev.seabat.cop.ui.screens.home.HomeViewModel
import dev.seabat.cop.ui.screens.report.detail.ReportDetailViewModel
import dev.seabat.cop.ui.screens.report.edit.ReportEditViewModel
import dev.seabat.cop.ui.screens.report.list.ReportListViewModel
import dev.seabat.cop.ui.screens.reservation.detail.ReservationDetailViewModel
import dev.seabat.cop.ui.screens.reservation.edit.ReservationEditViewModel
import dev.seabat.cop.ui.screens.reservation.list.ReservationListViewModel
import dev.seabat.cop.ui.screens.settings.category.CategoryListViewModel
import dev.seabat.cop.ui.screens.shop.detail.ShopDetailViewModel
import dev.seabat.cop.ui.screens.shop.edit.ShopEditViewModel
import dev.seabat.cop.ui.screens.shop.list.ShopListViewModel
import dev.seabat.cop.ui.screens.sweets.detail.SweetsDetailViewModel
import dev.seabat.cop.ui.screens.sweets.edit.SweetsEditViewModel
import dev.seabat.cop.ui.screens.sweets.list.SweetsListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule =
    module {
        viewModel { AppViewModel(get(), get()) }
        viewModel { HomeViewModel(get(), get(), get()) }
        viewModel { SweetsListViewModel(get(), get(), get()) }
        // 記録の ID は画面から渡す
        viewModel { params -> SweetsDetailViewModel(params.get(), get(), get(), get()) }
        viewModel { params -> SweetsEditViewModel(params.get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { ShopListViewModel(get()) }
        viewModel { params -> ShopDetailViewModel(params.get(), get(), get()) }
        viewModel { params -> ShopEditViewModel(params.get(), get(), get(), get(), get(), get()) }
        viewModel { ReportListViewModel(get()) }
        viewModel { params -> ReportDetailViewModel(params.get(), get(), get()) }
        // 予約の ID は null のことがあるため、順番で受け取る
        viewModel { params ->
            ReportEditViewModel(params[0], params[1], get(), get(), get(), get(), get(), get(), get(), get())
        }
        viewModel { ReservationListViewModel(get()) }
        viewModel { params -> ReservationDetailViewModel(params.get(), get(), get()) }
        viewModel { params -> ReservationEditViewModel(params.get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { CategoryListViewModel(get(), get(), get()) }
    }
