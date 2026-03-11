package com.rkexus.network

import com.rkexus.models.Product
import com.rkexus.models.ProductList
import com.rkexus.models.Products
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class ApiService(
    private val client: HttpClient
) {

    suspend fun getAllProducts(
        limit: Int = 10,
        skip: Int,
    ): NetworkResponse<ProductList> = safeRequest {
        //products?limit=10&skip=10&select=title,price,brand,stock,discountPercentage,rating,brand,images,thumbnail
        client.get("products"){
            parameter("limit",limit)
            parameter("skip",skip)
            parameter("select","title,price,brand,stock,discountPercentage,rating,brand,images,thumbnail")
        }.body<ProductList>()
    }

    suspend fun productDetails(productId:Int): NetworkResponse<Product> = safeRequest {
        client.get("products/$productId").body<Product>()
    }

    suspend fun getCategoryList(): NetworkResponse<List<String>> = safeRequest {
        client.get("products/category-list").body<List<String>>()
    }

    suspend fun getProductsByCategory(
        category:String,
        limit: Int = 10,
        skip: Int,
    ): NetworkResponse<ProductList> = safeRequest {
        //products/category/smartphones
        client.get("products/category/$category"){
            parameter("limit",limit)
            parameter("skip",skip)
            parameter("select","title,price,brand,stock,discountPercentage,rating,brand,images,thumbnail")
        }.body<ProductList>()
    }

    suspend fun searchProducts(
        query:String,
    ):NetworkResponse<ProductList> = safeRequest{
        //search?q=lipstick&select=title,price,brand,stock,discountPercentage,rating,brand,images,thumbnail
        client.get("products/search"){
            parameter("q",query)
            parameter("select","title,price,brand,stock,discountPercentage,rating,brand,images,thumbnail")
        }.body<ProductList>()
    }




}