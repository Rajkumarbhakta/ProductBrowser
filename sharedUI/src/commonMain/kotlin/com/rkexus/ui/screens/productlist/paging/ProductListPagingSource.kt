package com.rkexus.ui.screens.productlist.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.rkexus.models.ProductList
import com.rkexus.models.Products
import com.rkexus.network.ApiConstants
import com.rkexus.network.ApiService
import com.rkexus.network.NetworkResponse
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

class ProductListPagingSource(
    private val apiService: ApiService,
    private val selectedCategory: String
): PagingSource<Int, Products>(){

    override fun getRefreshKey(state: PagingState<Int, Products>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(ApiConstants.PRODUCT_PER_PAGE) ?: anchorPage?.nextKey?.minus(
                ApiConstants.PRODUCT_PER_PAGE)
        }
    }


    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Products> {
        val currentPage = params.key ?: 0 // Start from 0
        return try {
            val response = if (selectedCategory == "All") {
                apiService.getAllProducts(
                    limit = ApiConstants.PRODUCT_PER_PAGE,
                    skip = currentPage
                )
            } else {
                apiService.getProductsByCategory(
                    category = selectedCategory,
                    limit = ApiConstants.PRODUCT_PER_PAGE,
                    skip = currentPage
                )
            }

            when (response) {
                is NetworkResponse.Error.HttpError -> {
                    LoadResult.Error(response.error)
                }
                is NetworkResponse.Error.NetworkError -> {
                    LoadResult.Error(IOException())
                }
                is NetworkResponse.Error.SerializationError -> {
                    LoadResult.Error(SerializationException())
                }
                is NetworkResponse.Error.UnknownError -> {
                    LoadResult.Error(response.error)
                }
                is NetworkResponse.Success<ProductList> -> {
                    val isEndOfList = (currentPage + ApiConstants.PRODUCT_PER_PAGE) >= (response.value.total ?: 0)
                    LoadResult.Page(
                        data = response.value.products,
                        prevKey = if (currentPage == 0) null else currentPage - ApiConstants.PRODUCT_PER_PAGE,
                        nextKey = if (isEndOfList || response.value.products.isEmpty()) null else currentPage + ApiConstants.PRODUCT_PER_PAGE
                    )
                }
            }

        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }



}