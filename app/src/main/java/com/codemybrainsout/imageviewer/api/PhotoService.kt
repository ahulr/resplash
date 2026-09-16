package com.codemybrainsout.imageviewer.api

import com.codemybrainsout.imageviewer.model.Photo
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Created by ahulr on 07-06-2017.
 */
interface PhotoService {

    //orderBy: latest, oldest, popular
    @GET("/photos")
    suspend fun getPhotos(
        @Query("page") page: Int,
        @Query("per_page") limit: Int,
        @Query("order_by") orderBy: String
    ): List<Photo>

    @GET("/photos/{id}")
    suspend fun getSinglePhoto(@Path("id") id: String): Photo
}