package com.bominventory.di

import com.bominventory.ui.screens.component.ComponentDetailViewModel
import com.bominventory.ui.screens.component.ComponentListViewModel
import com.bominventory.ui.screens.import_data.ImportViewModel
import com.bominventory.ui.screens.project.ProjectListViewModel
import com.bominventory.ui.screens.scanner.ScannerViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { ComponentListViewModel(get()) }
    viewModel { parameters -> ComponentDetailViewModel(parameters.get(), get(), get()) }
    viewModel { ProjectListViewModel(get()) }
    viewModel { ScannerViewModel(get()) }
    viewModel { ImportViewModel(get()) }
}
