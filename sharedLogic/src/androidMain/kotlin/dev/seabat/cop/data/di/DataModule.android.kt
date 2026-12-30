package dev.seabat.cop.data.di

import dev.seabat.cop.data.database.AndroidDatabaseFactory
import dev.seabat.cop.data.database.DatabaseFactoryContract
import dev.seabat.cop.data.datasource.AndroidImageProcessorDataSource
import dev.seabat.cop.data.datasource.AndroidImageStorageDataSource
import dev.seabat.cop.data.datasource.AndroidReservationNotificationDataSource
import dev.seabat.cop.data.datasource.ImageDownloadDataSource
import dev.seabat.cop.data.datasource.ImageDownloadDataSourceContract
import dev.seabat.cop.data.datasource.ImageProcessorDataSourceContract
import dev.seabat.cop.data.datasource.ImageStorageDataSourceContract
import dev.seabat.cop.data.datasource.ReservationNotificationDataSourceContract
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private const val REQUEST_TIMEOUT_MILLIS = 30_000L

actual val dataSourceModule =
    module {
        single<HttpClient> {
            HttpClient(OkHttp) {
                install(HttpTimeout) { requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS }
            }
        }
        single<ImageStorageDataSourceContract> { AndroidImageStorageDataSource(androidContext()) }
        single<ImageProcessorDataSourceContract> { AndroidImageProcessorDataSource() }
        single<ImageDownloadDataSourceContract> { ImageDownloadDataSource(get()) }
        single<ReservationNotificationDataSourceContract> { AndroidReservationNotificationDataSource(androidContext()) }
    }

actual val factoryModule =
    module {
        single<DatabaseFactoryContract> { AndroidDatabaseFactory(androidContext()) }
    }
