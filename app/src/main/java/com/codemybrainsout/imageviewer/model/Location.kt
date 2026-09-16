package com.codemybrainsout.imageviewer.model

import kotlinx.serialization.Serializable

/**
 * Created by ahulr on 08-06-2017.
 */
@Serializable
data class Location(
    val city: String? = null,
    val country: String? = null
) : java.io.Serializable