package com.codemybrainsout.imageviewer.custom

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater

import androidx.appcompat.app.AppCompatDialog
import androidx.databinding.DataBindingUtil

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.databinding.LayoutExifBinding
import com.codemybrainsout.imageviewer.item.ExifItemViewModel
import com.codemybrainsout.imageviewer.model.Exif

/**
 * Created by ahulr on 11-06-2017.
 */
class ExifDialog(context: Context, private val exif: Exif) : AppCompatDialog(context, R.style.DialogTheme) {

    init {
        setCancelable(true)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //Data binding to set exif data directly to the UI
        val exifBinding = DataBindingUtil.inflate<LayoutExifBinding>(
            LayoutInflater.from(context),
            R.layout.layout_exif,
            null,
            false
        )
        setContentView(exifBinding.root)
        exifBinding.exif = ExifItemViewModel(exif)

        exifBinding.layoutExifLL.setOnClickListener { dismiss() }
    }
}