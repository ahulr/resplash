package com.codemybrainsout.imageviewer.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Created by ahulr on 06-06-2017.
 */
@Serializable
data class Collection(
    val id: String? = null,
    val title: String? = null,
    val description: String? = null,
    @SerialName("published_at") val publishedAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    val curated: Boolean? = null,
    val featured: Boolean? = null,
    @SerialName("total_photos") val totalPhotos: Int? = null,
    @SerialName("private") val isPrivate: Boolean? = null,
    @SerialName("share_key") val shareKey: String? = null,
    @SerialName("cover_photo") val coverPhoto: CoverPhoto? = null,
    val user: User? = null
) : BaseModel, java.io.Serializable