package com.codemybrainsout.imageviewer.model

import kotlinx.serialization.Serializable

@Serializable
data class Urls(
    val raw: String? = null,
    val full: String? = null,
    val regular: String? = null,
    val small: String? = null,
    val thumb: String? = null
) : java.io.Serializable