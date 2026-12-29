package dev.seabat.cop.ui.di

import dev.seabat.cop.ui.screens.shop.detail.ShopDetailViewModel
import dev.seabat.cop.ui.screens.shop.edit.ShopEditViewModel
import dev.seabat.cop.ui.screens.shop.list.ShopListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule =
    module {
        viewModel { ShopListViewModel(get()) }
        // お店の ID は画面から渡す
        viewModel { params -> ShopDetailViewModel(params.get(), get(), get()) }
        viewModel { params -> ShopEditViewModel(params.get(), get(), get(), get(), get(), get()) }
    }
