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
import com.codemybrainsout.imageviewer.model.Collection

/**
 *
 * Viewmodel required for binding collection data to item_collection.xml
 *
 * Created by ahulr on 08-06-2017.
 */
class CollectionViewModel(private val context: Context, var collection: Collection) : BaseObservable() {

    var recyclerViewItemClickListener: RecyclerViewItemClickListener? = null

    val color: Int
        get() {
            val coverColor = collection.coverPhoto?.color
            if (coverColor.isNullOrEmpty()) {
                return ContextCompat.getColor(context, R.color.grey)
            }
            return Color.parseColor(coverColor)
        }

    val user: String
        get() = collection.user?.name.orEmpty()

    val username: String
        get() = collection.user?.username?.let { "@$it" }.orEmpty()

    val title: String
        get() = collection.title.orEmpty()

    val description: String
        get() = collection.description.orEmpty()

    val imageUrl: String
        get() = collection.coverPhoto?.urls?.regular.orEmpty()

    val userImageUrl: String
        get() = collection.user?.profileImage?.medium.orEmpty()

    fun onClickCollection(): View.OnClickListener = View.OnClickListener {
        recyclerViewItemClickListener?.onItemClick(collection)
    }

    fun onClickUser(): View.OnClickListener = View.OnClickListener {
        collection.user?.let { recyclerViewItemClickListener?.onUserClick(it) }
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