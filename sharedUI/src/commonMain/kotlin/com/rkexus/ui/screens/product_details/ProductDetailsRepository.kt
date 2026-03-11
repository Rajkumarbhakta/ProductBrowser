package com.rkexus.ui.screens.product_details

import com.rkexus.models.Product
import com.rkexus.network.ApiService
import com.rkexus.network.NetworkResponse
import com.rkexus.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProductDetailsRepository(
    private val apiService: ApiService
) {
    private val _productDetails = MutableStateFlow<UiState<Product>>(UiState())
    val productDetails = _productDetails.asStateFlow()



    suspend fun loadProductDetails(productId:Int){
        _productDetails.value = UiState(isLoading = true)
        when(val response = apiService.productDetails(productId)){
            is NetworkResponse.Error.HttpError -> {
                _productDetails.value = UiState(error = response.error.message)
            }
            NetworkResponse.Error.NetworkError -> {
                _productDetails.value = UiState(error = "Network Error, Please check your network connection")
            }
            NetworkResponse.Error.SerializationError -> {
                _productDetails.value = UiState(error = "Something went wrong")
            }
            is NetworkResponse.Error.UnknownError -> {
                _productDetails.value = UiState(error = response.error.message)
            }
            is NetworkResponse.Success<Product> -> {
                _productDetails.value = UiState(data = response.value)
            }
        }
    }



}