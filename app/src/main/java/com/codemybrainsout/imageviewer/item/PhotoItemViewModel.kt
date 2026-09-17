package com.codemybrainsout.imageviewer.item

import android.content.Context
import android.graphics.Color

import androidx.core.content.ContextCompat

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.Photo

class PhotoItemViewModel(private val context: Context, var photo: Photo) {

    var recyclerViewItemClickListener: RecyclerViewItemClickListener? = null

    val color: Int
        get() = if (photo.color.isNullOrEmpty()) {
            ContextCompat.getColor(context, R.color.grey)
        } else {
            Color.parseColor(photo.color)
        }

    val user: String
        get() = photo.user?.name.orEmpty()

    val username: String
        get() = photo.user?.username?.let { "@$it" }.orEmpty()

    val imageUrl: String
        get() = photo.urls?.regular.orEmpty()

    val userImageUrl: String
        get() = photo.user?.profileImage?.medium.orEmpty()

    fun onPhotoClick() {
        recyclerViewItemClickListener?.onItemClick(photo)
    }

    fun onUserClick() {
        photo.user?.let { recyclerViewItemClickListener?.onUserClick(it) }
    }
}