package dev.seabat.cop.domain.di

import dev.seabat.cop.domain.usecase.ConvertImageUseCase
import dev.seabat.cop.domain.usecase.ConvertImageUseCaseContract
import dev.seabat.cop.domain.usecase.DeleteShopUseCase
import dev.seabat.cop.domain.usecase.DeleteShopUseCaseContract
import dev.seabat.cop.domain.usecase.DownloadImageUseCase
import dev.seabat.cop.domain.usecase.DownloadImageUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveShopUseCase
import dev.seabat.cop.domain.usecase.ObserveShopUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveShopsUseCase
import dev.seabat.cop.domain.usecase.ObserveShopsUseCaseContract
import dev.seabat.cop.domain.usecase.SaveShopUseCase
import dev.seabat.cop.domain.usecase.SaveShopUseCaseContract
import org.koin.dsl.module

val useCaseModule =
    module {
        single<ObserveShopsUseCaseContract> { ObserveShopsUseCase(get()) }
        single<ObserveShopUseCaseContract> { ObserveShopUseCase(get()) }
        single<SaveShopUseCaseContract> { SaveShopUseCase(get(), get()) }
        single<DeleteShopUseCaseContract> { DeleteShopUseCase(get(), get()) }
        single<ConvertImageUseCaseContract> { ConvertImageUseCase(get()) }
        single<DownloadImageUseCaseContract> { DownloadImageUseCase(get()) }
    }
