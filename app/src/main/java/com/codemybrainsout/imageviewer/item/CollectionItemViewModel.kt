package com.codemybrainsout.imageviewer.item

import android.content.Context
import android.graphics.Color

import androidx.core.content.ContextCompat

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.Collection

class CollectionItemViewModel(private val context: Context, var collection: Collection) {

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

    fun onCollectionClick() {
        recyclerViewItemClickListener?.onItemClick(collection)
    }

    fun onUserClick() {
        collection.user?.let { recyclerViewItemClickListener?.onUserClick(it) }
    }
}