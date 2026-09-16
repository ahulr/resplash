package com.codemybrainsout.imageviewer.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: Int? = null,
    val title: String? = null,
    @SerialName("photo_count") val photoCount: Int? = null
) : java.io.Serializable