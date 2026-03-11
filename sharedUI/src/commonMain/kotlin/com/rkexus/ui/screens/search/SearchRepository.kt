package com.rkexus.ui.screens.search

import com.rkexus.db.PerfManager
import com.rkexus.models.ProductList
import com.rkexus.network.ApiService
import com.rkexus.network.NetworkResponse
import com.rkexus.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SearchRepository(
    private val apiService: ApiService,
    private val setting: PerfManager
) {

    private val  _searchResult = MutableStateFlow<UiState<ProductList>>(UiState())
    val searchResult = _searchResult.asStateFlow()

    private val _categoryList = MutableStateFlow<UiState<List<String>>>(UiState())
    val categoryList = _categoryList.asStateFlow()
    
    private val _searchHistory = MutableStateFlow<List<String>>(emptyList())
    val searchHistory = _searchHistory.asStateFlow()

    init {
        loadSearchHistory()
    }

    private fun loadSearchHistory() {
        val history = setting.getSearchHistory()
        // getSearchHistory returns a list containing one empty string if it was empty, handle that
        _searchHistory.value = history.filter { it.isNotBlank() }
    }

    fun saveSearchQuery(query: String) {
        if (query.isBlank()) return
        
        val currentHistory = _searchHistory.value.toMutableList()
        // Remove if exists to move it to the top
        currentHistory.remove(query)
        // Add to the top
        currentHistory.add(0, query)
        // Keep only top 10 recent searches
        val newHistory = currentHistory.take(10)
        
        setting.setSearchHistory(newHistory)
        _searchHistory.value = newHistory
    }

    fun removeSearchQuery(query: String) {
        val currentHistory = _searchHistory.value.toMutableList()
        currentHistory.remove(query)
        setting.setSearchHistory(currentHistory)
        _searchHistory.value = currentHistory
    }

    fun clearSearchHistory() {
        setting.clearSearchHistory()
        _searchHistory.value = emptyList()
    }


    suspend fun loadSearchResult(query:String) {
        saveSearchQuery(query)
        
        _searchResult.value = UiState(isLoading = true)
        when (val response = apiService.searchProducts(query)) {
            is NetworkResponse.Error.HttpError -> {
                _searchResult.value = UiState(error = response.error.message)
            }
            NetworkResponse.Error.NetworkError -> {
                _searchResult.value = UiState(error = "Network Error, Please check your network connection")
            }
            NetworkResponse.Error.SerializationError -> {
                _searchResult.value = UiState(error = "Something went wrong")
            }
            is NetworkResponse.Error.UnknownError ->{
                _searchResult.value = UiState(error = response.error.message)
            }
            is NetworkResponse.Success<ProductList> -> {
                _searchResult.value = UiState(data = response.value)
            }
        }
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

}