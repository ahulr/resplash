package com.codemybrainsout.imageviewer.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Created by ahulr on 11-06-2017.
 */
@Serializable
data class Search(
    val total: Int? = null,
    @SerialName("total_pages") val totalPages: Int? = null,
    val results: List<Photo>? = null
) : java.io.Serializable