package com.bominventory

import android.app.Application
import com.bominventory.di.appModule
import com.bominventory.di.databaseModule
import com.bominventory.di.networkModule
import com.bominventory.di.repositoryModule
import com.bominventory.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class BomInventoryApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@BomInventoryApp)
            modules(
                appModule,
                databaseModule,
                networkModule,
                repositoryModule,
                viewModelModule
            )
        }
    }
}
