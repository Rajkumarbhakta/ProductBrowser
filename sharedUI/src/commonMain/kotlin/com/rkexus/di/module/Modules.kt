package com.rkexus.di.module

import com.rkexus.db.PerfManager
import com.rkexus.network.ApiClient
import com.rkexus.network.ApiService
import com.rkexus.ui.screens.product_details.ProductDetailsRepository
import com.rkexus.ui.screens.product_details.ProductDetailsViewModel
import com.rkexus.ui.screens.productlist.ProductListRepository
import com.rkexus.ui.screens.productlist.ProductListViewModel
import com.rkexus.ui.screens.search.SearchRepository
import com.rkexus.ui.screens.search.SearchViewModel
import com.russhwolf.settings.Settings
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

//for platform specific dependencies
expect val platformModule: Module

val provideRepositories = module {
    factory { ProductListRepository(get()) }
    factory { ProductDetailsRepository(get()) }
    factory { SearchRepository(get(),get()) }
}

val networkModule = module {
    single { ApiClient.build() }
    single { ApiService(get()) }
}

val dbModule = module {
    single { Settings() }
    single { PerfManager(get()) }
}

val provideViewModels = module {
    viewModelOf(::ProductListViewModel)
    viewModelOf(::ProductDetailsViewModel)
    viewModelOf(::SearchViewModel)

}