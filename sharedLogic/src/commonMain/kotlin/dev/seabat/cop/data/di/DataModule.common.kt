package dev.seabat.cop.data.di

import dev.seabat.cop.data.database.CopDatabase
import dev.seabat.cop.data.database.createCopDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

val databaseModule =
    module {
        single<CopDatabase> { createCopDatabase(get()) }
    }

val repositoryModule = module {}

expect val dataSourceModule: Module

expect val factoryModule: Module
