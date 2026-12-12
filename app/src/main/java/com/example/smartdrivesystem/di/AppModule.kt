package com.example.smartdrivesystem.di

import com.example.smartdrivesystem.data.SystemInspectorRepository
import com.example.smartdrivesystem.presentation.SystemInspectorViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single {
        SystemInspectorRepository(context = androidContext())
    }

    viewModel {
        SystemInspectorViewModel(get())
    }
}