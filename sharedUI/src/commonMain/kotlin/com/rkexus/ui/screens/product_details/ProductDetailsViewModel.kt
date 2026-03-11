package com.rkexus.ui.screens.product_details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.rkexus.navigation.Routes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch

class ProductDetailsViewModel(
    private val repository: ProductDetailsRepository,
    savedStateHandle: SavedStateHandle
): ViewModel() {

    val productDetails = repository.productDetails

    private val route = savedStateHandle.toRoute<Routes.ProductDetail>()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.loadProductDetails(route.productId)
        }
    }


}