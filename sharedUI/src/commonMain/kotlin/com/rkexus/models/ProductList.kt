package com.rkexus.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName


@Serializable
data class ProductList(

    @SerialName("products") val products: ArrayList<Products> = arrayListOf(),
    @SerialName("total") val total: Int? = null,
    @SerialName("skip") val skip: Int? = null,
    @SerialName("limit") val limit: Int? = null

)