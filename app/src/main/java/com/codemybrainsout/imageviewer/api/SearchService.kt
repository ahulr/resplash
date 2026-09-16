package com.codemybrainsout.imageviewer.api

import com.codemybrainsout.imageviewer.model.Search
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Created by ahulr on 07-06-2017.
 */
interface SearchService {

    @GET("/search/photos")
    suspend fun searchPhoto(
        @Query("query") query: String,
        @Query("page") page: Int,
        @Query("per_page") limit: Int
    ): Search
}