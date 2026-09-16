package com.codemybrainsout.imageviewer.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Created by ahulr on 06-06-2017.
 */
@Serializable
data class Photo(
    val id: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    val width: Int? = null,
    val height: Int? = null,
    val color: String? = null,
    val downloads: Int? = null,
    val likes: Int? = null,
    @SerialName("liked_by_user") val likedByUser: Boolean? = null,
    val exif: Exif? = null,
    val location: Location? = null,
    val urls: Urls? = null,
    val categories: List<Category>? = null,
    val user: User? = null
) : BaseModel, java.io.Serializable