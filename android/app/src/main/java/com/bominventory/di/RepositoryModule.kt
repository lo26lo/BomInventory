package com.bominventory.di

import com.bominventory.data.repository.ComponentRepository
import com.bominventory.data.repository.ComponentRepositoryImpl
import com.bominventory.data.repository.ProjectRepository
import com.bominventory.data.repository.ProjectRepositoryImpl
import com.bominventory.data.repository.PurchaseRepository
import com.bominventory.data.repository.PurchaseRepositoryImpl
import org.koin.dsl.module

val repositoryModule = module {
    single<ComponentRepository> { ComponentRepositoryImpl(get(), get()) }
    single<ProjectRepository> { ProjectRepositoryImpl(get()) }
    single<PurchaseRepository> { PurchaseRepositoryImpl(get()) }
}
