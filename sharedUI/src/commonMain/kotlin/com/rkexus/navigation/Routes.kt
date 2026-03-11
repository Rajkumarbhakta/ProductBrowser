package com.rkexus.navigation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed class Routes {
    @Serializable
    @SerialName("products")
    data object ProductList: Routes()

    @Serializable
    @SerialName("productDetail")
    data class ProductDetail(val productId: Int): Routes()

    @Serializable
    @SerialName("search")
    data object Search: Routes()



}