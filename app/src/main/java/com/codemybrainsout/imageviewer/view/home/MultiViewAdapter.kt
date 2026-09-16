package com.codemybrainsout.imageviewer.view.home

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager

import com.bumptech.glide.Glide
import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.custom.SquareImageView
import com.codemybrainsout.imageviewer.databinding.ItemCollectionMinimalBinding
import com.codemybrainsout.imageviewer.databinding.ItemFooterBinding
import com.codemybrainsout.imageviewer.databinding.ItemPhotoMinimalBinding
import com.codemybrainsout.imageviewer.listener.FooterItemClickListener
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.BaseModel
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.Footer
import com.codemybrainsout.imageviewer.model.Photo

import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class MultiViewAdapter @Inject constructor(
    @ApplicationContext private val context: Context
) : ListAdapter<BaseModel, RecyclerView.ViewHolder>(BaseModelDiffCallback()) {

    var recyclerViewItemClickListener: RecyclerViewItemClickListener? = null

    var footerItemClickListener: FooterItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_PHOTO -> PhotoViewHolder(ItemPhotoMinimalBinding.inflate(inflater, parent, false))

            VIEW_TYPE_COLLECTION -> CollectionViewHolder(ItemCollectionMinimalBinding.inflate(inflater, parent, false))

            VIEW_TYPE_FOOTER -> {
                val viewHolder: RecyclerView.ViewHolder = FooterViewHolder(ItemFooterBinding.inflate(inflater, parent, false))
                val layoutParams = viewHolder.itemView.layoutParams as StaggeredGridLayoutManager.LayoutParams
                layoutParams.isFullSpan = true
                viewHolder
            }

            else -> PhotoViewHolder(ItemPhotoMinimalBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is PhotoViewHolder -> setPhoto(holder, position)
            is CollectionViewHolder -> setCollection(holder, position)
            is FooterViewHolder -> setFooter(holder, position)
            else -> setPhoto(holder as PhotoViewHolder, position)
        }
    }

    private fun setFooter(holder: FooterViewHolder, position: Int) {
        val footer = getItem(position) as Footer
        if (footer.type == Footer.Type.Collection) {
            holder.itemFooterTV.text = context.getString(R.string.browse_all_collections)
        } else {
            holder.itemFooterTV.text = context.getString(R.string.browse_all_photos)
        }
    }

    private fun setCollection(holder: CollectionViewHolder, position: Int) {
        val collection = getItem(position) as Collection
        if (collection.coverPhoto != null && !collection.coverPhoto.color.isNullOrEmpty()) {
            holder.itemCollectionMinimalIV.setBackgroundColor(Color.parseColor(collection.coverPhoto.color))
        } else {
            holder.itemCollectionMinimalIV.setBackgroundColor(Color.GRAY)
        }
        val urls = collection.coverPhoto?.urls
        if (urls != null) {
            Glide.with(context)
                .load(urls.small)
                .into(holder.itemCollectionMinimalIV)
        }
    }

    private fun setPhoto(holder: PhotoViewHolder, position: Int) {
        val photo = getItem(position) as Photo
        holder.itemPhotoMinimalIV.setBackgroundColor(photo.color?.let { Color.parseColor(it) } ?: Color.GRAY)
        Glide.with(context)
            .load(photo.urls?.small)
            .into(holder.itemPhotoMinimalIV)
    }

    override fun getItemViewType(position: Int): Int = when (val item = getItem(position)) {
        is Photo -> VIEW_TYPE_PHOTO
        is Collection -> VIEW_TYPE_COLLECTION
        is Footer -> VIEW_TYPE_FOOTER
        else -> throw IllegalArgumentException("Unknown item type: ${item::class.java.simpleName}")
    }

    inner class PhotoViewHolder(binding: ItemPhotoMinimalBinding) : RecyclerView.ViewHolder(binding.root), View.OnClickListener {

        val itemPhotoMinimalIV: SquareImageView = binding.itemPhotoMinimalIV

        init {
            itemView.setOnClickListener(this)
        }

        override fun onClick(view: View) {
            recyclerViewItemClickListener?.onItemClick(getItem(bindingAdapterPosition) as Photo)
        }
    }

    inner class CollectionViewHolder(binding: ItemCollectionMinimalBinding) : RecyclerView.ViewHolder(binding.root), View.OnClickListener {

        val itemCollectionMinimalIV: SquareImageView = binding.itemCollectionMinimalIV

        init {
            itemView.setOnClickListener(this)
        }

        override fun onClick(view: View) {
            recyclerViewItemClickListener?.onItemClick(getItem(bindingAdapterPosition) as Collection)
        }
    }

    inner class FooterViewHolder(binding: ItemFooterBinding) : RecyclerView.ViewHolder(binding.root), View.OnClickListener {

        val itemFooterTV: TextView = binding.itemFooterTV

        init {
            itemView.setOnClickListener(this)
        }

        override fun onClick(view: View) {
            footerItemClickListener?.onFooterClick(getItem(bindingAdapterPosition) as Footer)
        }
    }

    private companion object {
        const val VIEW_TYPE_PHOTO = 100
        const val VIEW_TYPE_COLLECTION = 101
        const val VIEW_TYPE_FOOTER = 102
    }
}

private class BaseModelDiffCallback : DiffUtil.ItemCallback<BaseModel>() {

    override fun areItemsTheSame(oldItem: BaseModel, newItem: BaseModel): Boolean = when {
        oldItem is Photo && newItem is Photo -> oldItem.id == newItem.id
        oldItem is Collection && newItem is Collection -> oldItem.id == newItem.id
        oldItem is Footer && newItem is Footer -> oldItem.type == newItem.type
        else -> false
    }

    override fun areContentsTheSame(oldItem: BaseModel, newItem: BaseModel): Boolean = oldItem == newItem
}