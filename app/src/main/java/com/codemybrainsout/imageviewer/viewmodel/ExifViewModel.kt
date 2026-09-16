package com.codemybrainsout.imageviewer.viewmodel

import androidx.databinding.BaseObservable

import com.codemybrainsout.imageviewer.model.Exif

/**
 *
 * Viewmodel required for binding exif data to layout_exif.xml
 *
 * Created by ahulr on 11-06-2017.
 */
class ExifViewModel(private val exif: Exif) : BaseObservable() {

    val make: String
        get() = if (exif.make.isNullOrEmpty()) "NA" else exif.make

    val model: String
        get() = if (exif.model.isNullOrEmpty()) "NA" else exif.model

    val focal: String
        get() = if (exif.focalLength.isNullOrEmpty()) "NA" else "${exif.focalLength}mm"

    val aperture: String
        get() = if (exif.aperture.isNullOrEmpty()) "NA" else "f/${exif.aperture}"

    val exposure: String
        get() = if (exif.exposureTime.isNullOrEmpty()) "NA" else "${exif.exposureTime}s"

    val iso: String
        get() = if (exif.iso == null) "NA" else "ISO ${exif.iso}"

    val likes: String
        get() = exif.likes?.toString() ?: "NA"

    val downloads: String
        get() = exif.downloads?.toString() ?: "NA"
}