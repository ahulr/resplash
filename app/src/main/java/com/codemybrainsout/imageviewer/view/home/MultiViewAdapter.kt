package com.codemybrainsout.imageviewer.view.home

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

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

import java.util.ArrayList

/**
 * Created by ahulr on 10-06-2017.
 */
class MultiViewAdapter(private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val VIEW_TYPE_PHOTO = 100
    private val VIEW_TYPE_COLLECTION = 101
    private val VIEW_TYPE_FOOTER = 102

    var itemList: MutableList<BaseModel> = ArrayList()

    var recyclerViewItemClickListener: RecyclerViewItemClickListener? = null

    var footerItemClickListener: FooterItemClickListener? = null

    override fun getItemViewType(position: Int): Int = when (itemList[position]) {
        is Photo -> VIEW_TYPE_PHOTO
        is Collection -> VIEW_TYPE_COLLECTION
        is Footer -> VIEW_TYPE_FOOTER
        else -> VIEW_TYPE_PHOTO
    }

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
        when (holder.itemViewType) {
            VIEW_TYPE_PHOTO -> setPhoto(holder as PhotoViewHolder, position)

            VIEW_TYPE_COLLECTION -> setCollection(holder as CollectionViewHolder, position)

            VIEW_TYPE_FOOTER -> setFooter(holder as FooterViewHolder, position)
        }
    }

    private fun setFooter(holder: FooterViewHolder, position: Int) {
        val footer = itemList[position] as Footer
        if (footer.type == Footer.Type.Collection) {
            holder.itemFooterTV.text = context.getString(R.string.browse_all_collections)
        } else {
            holder.itemFooterTV.text = context.getString(R.string.browse_all_photos)
        }
    }

    private fun setCollection(holder: CollectionViewHolder, position: Int) {
        val collection = itemList[position] as Collection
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
        val photo = itemList[position] as Photo
        holder.itemPhotoMinimalIV.setBackgroundColor(photo.color?.let { Color.parseColor(it) } ?: Color.GRAY)
        Glide.with(context)
            .load(photo.urls?.small)
            .into(holder.itemPhotoMinimalIV)
    }

    override fun getItemCount(): Int = itemList.size

    fun setFooter(type: Footer.Type) {
        val footer = Footer(type)
        itemList.add(footer)
        notifyItemInserted(itemList.size - 1)
    }

    fun addItem(baseModel: BaseModel) {
        if (!itemList.contains(baseModel)) {
            itemList.add(baseModel)
            notifyItemInserted(itemList.size - 1)
        } else {
            itemList[itemList.indexOf(baseModel)] = baseModel
            notifyItemChanged(itemList.indexOf(baseModel))
        }
    }

    fun setPhotos(list: List<Photo>) {
        itemList.clear()
        notifyDataSetChanged()
        addPhotos(list)
    }

    fun addPhotos(list: List<Photo>) {
        for (item in list) {
            addItem(item)
        }
    }

    fun addCollections(list: List<Collection>) {
        for (item in list) {
            addItem(item)
        }
    }

    inner class PhotoViewHolder(binding: ItemPhotoMinimalBinding) : RecyclerView.ViewHolder(binding.root), View.OnClickListener {

        val itemPhotoMinimalIV: SquareImageView = binding.itemPhotoMinimalIV

        init {
            itemView.setOnClickListener(this)
        }

        override fun onClick(view: View) {
            recyclerViewItemClickListener?.onItemClick(itemList[bindingAdapterPosition] as Photo)
        }
    }

    inner class CollectionViewHolder(binding: ItemCollectionMinimalBinding) : RecyclerView.ViewHolder(binding.root), View.OnClickListener {

        val itemCollectionMinimalIV: SquareImageView = binding.itemCollectionMinimalIV

        init {
            itemView.setOnClickListener(this)
        }

        override fun onClick(view: View) {
            recyclerViewItemClickListener?.onItemClick(itemList[bindingAdapterPosition] as Collection)
        }
    }

    inner class FooterViewHolder(binding: ItemFooterBinding) : RecyclerView.ViewHolder(binding.root), View.OnClickListener {

        val itemFooterTV: TextView = binding.itemFooterTV

        init {
            itemView.setOnClickListener(this)
        }

        override fun onClick(view: View) {
            footerItemClickListener?.onFooterClick(itemList[bindingAdapterPosition] as Footer)
        }
    }
}