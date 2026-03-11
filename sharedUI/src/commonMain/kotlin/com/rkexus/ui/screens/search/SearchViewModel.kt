package com.rkexus.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class SearchViewModel (
    private val repository: SearchRepository
): ViewModel(){

    val searchResult = repository.searchResult
    val categoryList = repository.categoryList
    val searchHistory = repository.searchHistory

    init {
        viewModelScope.launch {
            repository.loadCategoryList()
        }
    }

    fun searchProduct(query: String) {
        viewModelScope.launch {
            repository.loadSearchResult(query)
        }
    }

    fun removeSearchQuery(query: String) {
        repository.removeSearchQuery(query)
    }

    fun clearSearchHistory() {
        repository.clearSearchHistory()
    }
}