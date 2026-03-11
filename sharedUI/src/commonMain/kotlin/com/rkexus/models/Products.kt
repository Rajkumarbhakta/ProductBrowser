package com.rkexus.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName


@Serializable
data class Products(

    @SerialName("id") val id: Int? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("price") val price: Double? = null,
    @SerialName("brand") val brand: String? = null,
    @SerialName("stock") val stock: Int? = null,
    @SerialName("discountPercentage") val discountPercentage: Double? = null,
    @SerialName("rating") val rating: Double? = null,
    @SerialName("images") val images: ArrayList<String> = arrayListOf(),
    @SerialName("thumbnail") val thumbnail: String? = null

)