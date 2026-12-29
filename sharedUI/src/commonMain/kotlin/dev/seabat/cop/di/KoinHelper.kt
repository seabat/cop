package dev.seabat.cop.di

import dev.seabat.cop.data.di.dataSourceModule
import dev.seabat.cop.data.di.databaseModule
import dev.seabat.cop.data.di.factoryModule
import dev.seabat.cop.data.di.repositoryModule
import dev.seabat.cop.domain.di.useCaseModule
import dev.seabat.cop.ui.di.uiModule
import dev.seabat.cop.ui.di.viewModelModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/**
 * Koin を開始する。Android は Application、iOS は iOSApp から呼ぶ
 *
 * @param declaration プラットフォーム固有の設定（Android の androidContext など）
 */
fun initKoin(declaration: KoinAppDeclaration) {
    startKoin {
        declaration()
        modules(
            uiModule,
            viewModelModule,
            repositoryModule,
            databaseModule,
            factoryModule,
            useCaseModule,
            dataSourceModule
        )
    }
}

/** Swift から引数なしで呼ぶための関数 */
fun initKoin() = initKoin {}
