package com.bominventory.di

import com.bominventory.data.local.BomDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
    // Application-level dependencies
}

val databaseModule = module {
    single { BomDatabase.getInstance(androidContext()) }
    single { get<BomDatabase>().componentDao() }
    single { get<BomDatabase>().projectDao() }
    single { get<BomDatabase>().purchaseDao() }
    single { get<BomDatabase>().supplierDao() }
}
