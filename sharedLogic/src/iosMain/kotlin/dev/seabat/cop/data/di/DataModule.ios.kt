package dev.seabat.cop.data.di

import dev.seabat.cop.data.database.DatabaseFactoryContract
import dev.seabat.cop.data.database.IosDatabaseFactory
import dev.seabat.cop.data.datasource.ImageDownloadDataSource
import dev.seabat.cop.data.datasource.ImageDownloadDataSourceContract
import dev.seabat.cop.data.datasource.ImageProcessorDataSourceContract
import dev.seabat.cop.data.datasource.ImageStorageDataSourceContract
import dev.seabat.cop.data.datasource.IosImageProcessorDataSource
import dev.seabat.cop.data.datasource.IosImageStorageDataSource
import dev.seabat.cop.data.datasource.IosReservationNotificationDataSource
import dev.seabat.cop.data.datasource.ReservationNotificationDataSourceContract
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.plugins.HttpTimeout
import org.koin.dsl.module

private const val REQUEST_TIMEOUT_MILLIS = 30_000L

actual val dataSourceModule =
    module {
        single<HttpClient> {
            HttpClient(Darwin) {
                install(HttpTimeout) { requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS }
            }
        }
        single<ImageStorageDataSourceContract> { IosImageStorageDataSource() }
        single<ImageProcessorDataSourceContract> { IosImageProcessorDataSource() }
        single<ImageDownloadDataSourceContract> { ImageDownloadDataSource(get()) }
        single<ReservationNotificationDataSourceContract> { IosReservationNotificationDataSource() }
    }

actual val factoryModule =
    module {
        single<DatabaseFactoryContract> { IosDatabaseFactory() }
    }
