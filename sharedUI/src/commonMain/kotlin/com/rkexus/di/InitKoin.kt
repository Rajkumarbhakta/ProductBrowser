package com.rkexus.di

import com.rkexus.di.module.dbModule
import com.rkexus.di.module.networkModule
import com.rkexus.di.module.platformModule
import com.rkexus.di.module.provideRepositories
import com.rkexus.di.module.provideViewModels
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(provideRepositories, provideViewModels, platformModule, networkModule, dbModule)
    }
}