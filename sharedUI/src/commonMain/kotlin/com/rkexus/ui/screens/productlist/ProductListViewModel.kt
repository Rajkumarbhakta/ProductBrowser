package com.rkexus.ui.screens.productlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cash.paging.cachedIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch

class ProductListViewModel(
    private val repository: ProductListRepository
) : ViewModel() {

    val categoryList = repository.categoryList
    val selectedCategory = repository.selectedCategory
    val productList = repository.products.cachedIn(viewModelScope)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.loadCategoryList()
        }
    }

    fun changeCategory(category:String) = repository.changeCategory(category)




}