package com.codemybrainsout.imageviewer.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Created by ahulr on 06-06-2017.
 */
@Serializable
data class User(
    val id: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    val username: String? = null,
    val name: String? = null,
    @SerialName("first_name") val firstName: String? = null,
    @SerialName("last_name") val lastName: String? = null,
    @SerialName("portfolio_url") val portfolioUrl: String? = null,
    val bio: String? = null,
    val location: String? = null,
    @SerialName("total_likes") val totalLikes: Int? = null,
    @SerialName("total_photos") val totalPhotos: Int? = null,
    @SerialName("total_collections") val totalCollections: Int? = null,
    @SerialName("followed_by_user") val followedByUser: Boolean? = null,
    @SerialName("followers_count") val followersCount: Int? = null,
    @SerialName("following_count") val followingCount: Int? = null,
    val downloads: Int? = null,
    @SerialName("profile_image") val profileImage: ProfileImage? = null
) : java.io.Serializable