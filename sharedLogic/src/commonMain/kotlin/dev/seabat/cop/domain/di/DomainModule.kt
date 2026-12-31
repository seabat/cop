package dev.seabat.cop.domain.di

import dev.seabat.cop.domain.usecase.ConvertImageUseCase
import dev.seabat.cop.domain.usecase.ConvertImageUseCaseContract
import dev.seabat.cop.domain.usecase.DeleteCategoryUseCase
import dev.seabat.cop.domain.usecase.DeleteCategoryUseCaseContract
import dev.seabat.cop.domain.usecase.DeleteReportUseCase
import dev.seabat.cop.domain.usecase.DeleteReportUseCaseContract
import dev.seabat.cop.domain.usecase.DeleteReservationUseCase
import dev.seabat.cop.domain.usecase.DeleteReservationUseCaseContract
import dev.seabat.cop.domain.usecase.DeleteShopUseCase
import dev.seabat.cop.domain.usecase.DeleteShopUseCaseContract
import dev.seabat.cop.domain.usecase.DeleteSweetsUseCase
import dev.seabat.cop.domain.usecase.DeleteSweetsUseCaseContract
import dev.seabat.cop.domain.usecase.DownloadImageUseCase
import dev.seabat.cop.domain.usecase.DownloadImageUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveCategoriesUseCase
import dev.seabat.cop.domain.usecase.ObserveCategoriesUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveReportUseCase
import dev.seabat.cop.domain.usecase.ObserveReportUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveReportsUseCase
import dev.seabat.cop.domain.usecase.ObserveReportsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveReservationUseCase
import dev.seabat.cop.domain.usecase.ObserveReservationUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveReservationsUseCase
import dev.seabat.cop.domain.usecase.ObserveReservationsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveShopUseCase
import dev.seabat.cop.domain.usecase.ObserveShopUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveShopsUseCase
import dev.seabat.cop.domain.usecase.ObserveShopsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveSweetsListUseCase
import dev.seabat.cop.domain.usecase.ObserveSweetsListUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveSweetsUseCase
import dev.seabat.cop.domain.usecase.ObserveSweetsUseCaseContract
import dev.seabat.cop.domain.usecase.SaveCategoryUseCase
import dev.seabat.cop.domain.usecase.SaveCategoryUseCaseContract
import dev.seabat.cop.domain.usecase.SaveReportUseCase
import dev.seabat.cop.domain.usecase.SaveReportUseCaseContract
import dev.seabat.cop.domain.usecase.SaveReservationUseCase
import dev.seabat.cop.domain.usecase.SaveReservationUseCaseContract
import dev.seabat.cop.domain.usecase.SaveShopUseCase
import dev.seabat.cop.domain.usecase.SaveShopUseCaseContract
import dev.seabat.cop.domain.usecase.SaveSweetsUseCase
import dev.seabat.cop.domain.usecase.SaveSweetsUseCaseContract
import dev.seabat.cop.domain.usecase.SetSweetsFavoriteUseCase
import dev.seabat.cop.domain.usecase.SetSweetsFavoriteUseCaseContract
import dev.seabat.cop.domain.usecase.SyncReservationNotificationsUseCase
import dev.seabat.cop.domain.usecase.SyncReservationNotificationsUseCaseContract
import org.koin.dsl.module

val useCaseModule =
    module {
        single<ObserveShopsUseCaseContract> { ObserveShopsUseCase(get()) }
        single<ObserveShopUseCaseContract> { ObserveShopUseCase(get()) }
        single<SaveShopUseCaseContract> { SaveShopUseCase(get(), get()) }
        single<DeleteShopUseCaseContract> { DeleteShopUseCase(get(), get()) }
        single<ObserveSweetsListUseCaseContract> { ObserveSweetsListUseCase(get()) }
        single<ObserveSweetsUseCaseContract> { ObserveSweetsUseCase(get()) }
        single<SaveSweetsUseCaseContract> { SaveSweetsUseCase(get(), get(), get()) }
        single<DeleteSweetsUseCaseContract> { DeleteSweetsUseCase(get(), get()) }
        single<SetSweetsFavoriteUseCaseContract> { SetSweetsFavoriteUseCase(get()) }
        single<ObserveReportsUseCaseContract> { ObserveReportsUseCase(get()) }
        single<ObserveReportUseCaseContract> { ObserveReportUseCase(get()) }
        single<SaveReportUseCaseContract> { SaveReportUseCase(get(), get(), get(), get(), get()) }
        single<DeleteReportUseCaseContract> { DeleteReportUseCase(get(), get()) }
        single<ObserveReservationsUseCaseContract> { ObserveReservationsUseCase(get()) }
        single<ObserveReservationUseCaseContract> { ObserveReservationUseCase(get()) }
        single<SaveReservationUseCaseContract> { SaveReservationUseCase(get(), get(), get(), get()) }
        single<DeleteReservationUseCaseContract> { DeleteReservationUseCase(get(), get()) }
        single<SyncReservationNotificationsUseCaseContract> { SyncReservationNotificationsUseCase(get(), get()) }
        single<ObserveCategoriesUseCaseContract> { ObserveCategoriesUseCase(get()) }
        single<SaveCategoryUseCaseContract> { SaveCategoryUseCase(get()) }
        single<DeleteCategoryUseCaseContract> { DeleteCategoryUseCase(get()) }
        single<ConvertImageUseCaseContract> { ConvertImageUseCase(get()) }
        single<DownloadImageUseCaseContract> { DownloadImageUseCase(get()) }
    }
