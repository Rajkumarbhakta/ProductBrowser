package com.rkexus.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Product(

    @SerialName("id") val id: Int? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("category") val category: String? = null,
    @SerialName("price") val price: Double? = null,
    @SerialName("discountPercentage") val discountPercentage: Double? = null,
    @SerialName("rating") val rating: Double? = null,
    @SerialName("stock") val stock: Int? = null,
    @SerialName("tags") val tags: ArrayList<String> = arrayListOf(),
    @SerialName("brand") val brand: String? = null,
    @SerialName("sku") val sku: String? = null,
    @SerialName("weight") val weight: Int? = null,
    @SerialName("dimensions") val dimensions: Dimensions? = null,
    @SerialName("warrantyInformation") val warrantyInformation: String? = null,
    @SerialName("shippingInformation") val shippingInformation: String? = null,
    @SerialName("availabilityStatus") val availabilityStatus: String? = null,
    @SerialName("reviews") val reviews: ArrayList<Review> = arrayListOf(),
    @SerialName("returnPolicy") val returnPolicy: String? = null,
    @SerialName("minimumOrderQuantity") val minimumOrderQuantity: Int? = null,
    @SerialName("meta") val meta: Meta? = null,
    @SerialName("images") val images: ArrayList<String> = arrayListOf(),
    @SerialName("thumbnail") val thumbnail: String? = null

)

@Serializable
data class Dimensions(

    @SerialName("width") val width: Double? = null,
    @SerialName("height") val height: Double? = null,
    @SerialName("depth") val depth: Double? = null

)

@Serializable
data class Review(

    @SerialName("rating") val rating: Int? = null,
    @SerialName("comment") val comment: String? = null,
    @SerialName("date") val date: String? = null,
    @SerialName("reviewerName") val reviewerName: String? = null,
    @SerialName("reviewerEmail") val reviewerEmail: String? = null

)

@Serializable
data class Meta(

    @SerialName("createdAt") val createdAt: String? = null,
    @SerialName("updatedAt") val updatedAt: String? = null,
    @SerialName("barcode") val barcode: String? = null,
    @SerialName("qrCode") val qrCode: String? = null

)
