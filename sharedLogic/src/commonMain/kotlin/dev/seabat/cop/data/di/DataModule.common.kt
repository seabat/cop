package dev.seabat.cop.data.di

import dev.seabat.cop.data.database.CopDatabase
import dev.seabat.cop.data.database.createCopDatabase
import dev.seabat.cop.data.repository.CategoryRepository
import dev.seabat.cop.data.repository.CategoryRepositoryContract
import dev.seabat.cop.data.repository.ImageRepository
import dev.seabat.cop.data.repository.ImageRepositoryContract
import dev.seabat.cop.data.repository.ReportRepository
import dev.seabat.cop.data.repository.ReportRepositoryContract
import dev.seabat.cop.data.repository.ReservationNotificationRepository
import dev.seabat.cop.data.repository.ReservationNotificationRepositoryContract
import dev.seabat.cop.data.repository.ReservationRepository
import dev.seabat.cop.data.repository.ReservationRepositoryContract
import dev.seabat.cop.data.repository.ShopRepository
import dev.seabat.cop.data.repository.ShopRepositoryContract
import dev.seabat.cop.data.repository.SweetsRepository
import dev.seabat.cop.data.repository.SweetsRepositoryContract
import org.koin.core.module.Module
import org.koin.dsl.module

val databaseModule =
    module {
        single<CopDatabase> { createCopDatabase(get()) }
    }

val repositoryModule =
    module {
        single<ShopRepositoryContract> { ShopRepository(get<CopDatabase>().shopDao(), get()) }
        single<SweetsRepositoryContract> { SweetsRepository(get<CopDatabase>().sweetsDao(), get()) }
        single<ReportRepositoryContract> { ReportRepository(get<CopDatabase>().reportDao(), get()) }
        single<ReservationRepositoryContract> { ReservationRepository(get<CopDatabase>().reservationDao(), get()) }
        single<ReservationNotificationRepositoryContract> { ReservationNotificationRepository(get()) }
        single<CategoryRepositoryContract> { CategoryRepository(get<CopDatabase>().categoryDao()) }
        single<ImageRepositoryContract> { ImageRepository(get(), get(), get()) }
    }

expect val dataSourceModule: Module

expect val factoryModule: Module
