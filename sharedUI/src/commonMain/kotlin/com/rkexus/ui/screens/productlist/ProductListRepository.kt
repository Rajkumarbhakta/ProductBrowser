package com.rkexus.ui.screens.productlist

import androidx.paging.Pager
import app.cash.paging.PagingConfig
import com.rkexus.network.ApiConstants
import com.rkexus.network.ApiService
import com.rkexus.network.NetworkResponse
import com.rkexus.ui.screens.productlist.paging.ProductListPagingSource
import com.rkexus.util.UiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update

class ProductListRepository constructor(
    private val apiService: ApiService
) {

    private val _categoryList = MutableStateFlow<UiState<List<String>>>(UiState())
    val categoryList = _categoryList.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String>("All")
    val selectedCategory = _selectedCategory.asStateFlow()


    @OptIn(ExperimentalCoroutinesApi::class)
    val products = _selectedCategory.flatMapLatest { category ->
        Pager(
            config = PagingConfig(
                pageSize = ApiConstants.PRODUCT_PER_PAGE,
                enablePlaceholders = false,
                initialLoadSize = ApiConstants.PRODUCT_PER_PAGE
            ),
            pagingSourceFactory = { ProductListPagingSource(apiService, category) }
        ).flow
    }

    suspend fun loadCategoryList(){
        _categoryList.value = UiState(isLoading = true)
        when(val response = apiService.getCategoryList()){
            is NetworkResponse.Error.HttpError -> {
                _categoryList.value = UiState(error = response.error.message)
            }
            NetworkResponse.Error.NetworkError -> {
                _categoryList.value = UiState(error = "Network Error, Please check your network connection")
            }
            NetworkResponse.Error.SerializationError -> {
                _categoryList.value = UiState(error = "Something went wrong")
            }
            is NetworkResponse.Error.UnknownError ->{
                _categoryList.value = UiState(error = response.error.message)
            }
            is NetworkResponse.Success<List<String>> -> {
                _categoryList.value = UiState(data = response.value)
            }
        }
    }

    fun changeCategory(category:String){
        _selectedCategory.value = category
    }




}