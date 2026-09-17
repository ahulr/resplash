package com.codemybrainsout.imageviewer.custom

import android.content.Context
import android.os.Bundle

import androidx.appcompat.app.AppCompatDialog

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.databinding.LayoutExifBinding
import com.codemybrainsout.imageviewer.item.ExifItemViewModel
import com.codemybrainsout.imageviewer.model.Exif

class ExifDialog(context: Context, private val exif: Exif) : AppCompatDialog(context, R.style.DialogTheme) {

    init {
        setCancelable(true)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val exifViewModel = ExifItemViewModel(exif)
        val exifBinding = LayoutExifBinding.inflate(layoutInflater)
        setContentView(exifBinding.root)

        exifBinding.layoutExifMakeTV.text = exifViewModel.make
        exifBinding.layoutExifModelTV.text = exifViewModel.model
        exifBinding.layoutExifFocalTV.text = exifViewModel.focal
        exifBinding.layoutExifApertureTV.text = exifViewModel.aperture
        exifBinding.layoutExifExposureTV.text = exifViewModel.exposure
        exifBinding.layoutExifIsoTV.text = exifViewModel.iso
        exifBinding.layoutExifLikesTV.text = exifViewModel.likes
        exifBinding.layoutExifDownloadsTV.text = exifViewModel.downloads

        exifBinding.layoutExifLL.setOnClickListener { dismiss() }
    }
}