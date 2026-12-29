package dev.seabat.cop.data.di

import dev.seabat.cop.data.database.DatabaseFactoryContract
import dev.seabat.cop.data.database.IosDatabaseFactory
import org.koin.dsl.module

actual val dataSourceModule = module {}

actual val factoryModule =
    module {
        single<DatabaseFactoryContract> { IosDatabaseFactory() }
    }
