package io.github.sinatoe.slideclick

import android.app.Application
import io.github.sinatoe.slideclick.preferences.preferencesModule
import io.github.sinatoe.slideclick.remote.remoteModule
import io.github.sinatoe.slideclick.setup.setupModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MainApplication)
            androidLogger()
            modules(
                appModule,
                preferencesModule,
                remoteModule,
                setupModule,
            )
        }
    }
}
