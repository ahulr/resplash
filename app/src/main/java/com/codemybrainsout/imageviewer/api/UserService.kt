package com.codemybrainsout.imageviewer.api

import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Created by ahulr on 07-06-2017.
 */
interface UserService {

    @GET("/users/{username}")
    suspend fun getUser(@Path("username") user: String): User

    @GET("/users/{username}/photos")
    suspend fun getUserPhotos(
        @Path("username") user: String,
        @Query("page") page: Int,
        @Query("per_page") limit: Int
    ): List<Photo>

    @GET("/users/{username}/likes")
    suspend fun getUserLikes(
        @Path("username") user: String,
        @Query("page") page: Int,
        @Query("per_page") limit: Int
    ): List<Photo>

    @GET("/users/{username}/collections")
    suspend fun getUserCollections(
        @Path("username") user: String,
        @Query("page") page: Int,
        @Query("per_page") limit: Int
    ): List<Collection>
}