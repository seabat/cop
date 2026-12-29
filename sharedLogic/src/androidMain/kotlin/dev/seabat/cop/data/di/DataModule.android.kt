package dev.seabat.cop.data.di

import dev.seabat.cop.data.database.AndroidDatabaseFactory
import dev.seabat.cop.data.database.DatabaseFactoryContract
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

actual val dataSourceModule = module {}

actual val factoryModule =
    module {
        single<DatabaseFactoryContract> { AndroidDatabaseFactory(androidContext()) }
    }
