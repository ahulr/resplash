package com.codemybrainsout.imageviewer.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CoverPhoto(
    val id: String? = null,
    val width: Int? = null,
    val height: Int? = null,
    val color: String? = null,
    val likes: Int? = null,
    @SerialName("liked_by_user") val likedByUser: Boolean? = null,
    val user: User? = null,
    val urls: Urls? = null,
    val categories: List<Category>? = null
) : java.io.Serializable