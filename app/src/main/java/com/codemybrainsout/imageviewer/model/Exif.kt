package com.codemybrainsout.imageviewer.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Created by ahulr on 08-06-2017.
 */
@Serializable
data class Exif(
    val make: String? = null,
    val model: String? = null,
    @SerialName("exposure_time") val exposureTime: String? = null,
    val aperture: String? = null,
    @SerialName("focal_length") val focalLength: String? = null,
    val iso: Int? = null
) : java.io.Serializable {
    // Populated from the parent Photo when showing the Exif dialog
    var downloads: Int? = null
    var likes: Int? = null
}