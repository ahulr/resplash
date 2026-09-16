package com.codemybrainsout.imageviewer.api

import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.Photo
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Created by ahulr on 07-06-2017.
 */
interface CollectionService {

    @GET("/collections")
    suspend fun getCollections(@Query("page") page: Int, @Query("per_page") limit: Int): List<Collection>

    @GET("/collections/{id}/related")
    suspend fun getRelatedCollections(
        @Path("id") id: String,
        @Query("page") page: Int,
        @Query("per_page") limit: Int
    ): List<Collection>

    @GET("collections/{id}/photos")
    suspend fun getSingleCollection(
        @Path("id") id: String,
        @Query("page") page: Int,
        @Query("per_page") limit: Int
    ): List<Photo>
}