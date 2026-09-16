package com.codemybrainsout.imageviewer.viewmodel

import android.content.Context
import android.graphics.Color
import android.view.View
import android.widget.ImageView

import androidx.core.content.ContextCompat
import androidx.databinding.BaseObservable
import androidx.databinding.BindingAdapter

import com.bumptech.glide.Glide
import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.Photo

/**
 *
 *  Viewmodel required for binding photo data to item_photo.xml
 *
 * Created by ahulr on 08-06-2017.
 */
class PhotoViewModel(private val context: Context, var photo: Photo) : BaseObservable() {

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

    fun onClickPhoto(): View.OnClickListener = View.OnClickListener {
        recyclerViewItemClickListener?.onItemClick(photo)
    }

    fun onClickUser(): View.OnClickListener = View.OnClickListener {
        photo.user?.let { recyclerViewItemClickListener?.onUserClick(it) }
    }

    companion object {

        @JvmStatic
        @BindingAdapter(value = ["imageUrl", "color"], requireAll = false)
        fun loadImage(view: ImageView, imageUrl: String?, color: Int) {
            view.setBackgroundColor(color)
            if (!imageUrl.isNullOrEmpty()) {
                Glide.with(view.context)
                    .load(imageUrl)
                    //.placeholder(Color.parseColor(color))
                    .into(view)
            }
        }

        @JvmStatic
        @BindingAdapter("userImageUrl")
        fun loadUserImage(view: ImageView, userImageUrl: String?) {
            if (!userImageUrl.isNullOrEmpty()) {
                Glide.with(view.context)
                    .load(userImageUrl)
                    .into(view)
            }
        }
    }
}