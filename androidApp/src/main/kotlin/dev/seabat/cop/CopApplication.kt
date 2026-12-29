package dev.seabat.cop

import android.app.Application
import dev.seabat.cop.di.initKoin
import org.koin.android.ext.koin.androidContext

class CopApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@CopApplication) }
    }
}
