package com.codemybrainsout.imageviewer.view.photo

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator

import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.databinding.DataBindingUtil

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.databinding.ItemPhotoBinding
import com.codemybrainsout.imageviewer.item.PhotoItemViewModel
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.utility.Utils

import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class PhotoAdapter @Inject constructor(
    @ApplicationContext private val mContext: Context
) : ListAdapter<Photo, PhotoAdapter.BindingHolder>(PhotoDiffCallback()) {

    private var lastAnimatedPosition = -1
    private val ANIMATED_ITEMS_COUNT = 3

    var recyclerViewItemClickListener: RecyclerViewItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BindingHolder {
        val photoBinding = DataBindingUtil.inflate<ItemPhotoBinding>(
            LayoutInflater.from(parent.context),
            R.layout.item_photo,
            parent,
            false
        )
        return BindingHolder(photoBinding)
    }

    // Used Data binding to set values directly to the view item
    override fun onBindViewHolder(holder: BindingHolder, position: Int) {
        runEnterAnimation(holder.itemView, position)
        val photoBinding = holder.binding
        val photoViewModel = PhotoItemViewModel(mContext, getItem(position))
        photoViewModel.recyclerViewItemClickListener = recyclerViewItemClickListener
        photoBinding.viewModel = photoViewModel
    }

    private fun runEnterAnimation(view: android.view.View, position: Int) {
        if (position >= ANIMATED_ITEMS_COUNT - 1) {
            return
        }
        if (position > lastAnimatedPosition) {
            lastAnimatedPosition = position
            view.translationY = Utils.getScreenHeight(mContext).toFloat()
            view.animate()
                .translationY(0f)
                .setInterpolator(DecelerateInterpolator(3f))
                .setDuration(1000)
                .start()
        }
    }

    class BindingHolder(val binding: ItemPhotoBinding) : RecyclerView.ViewHolder(binding.cardView)
}

private class PhotoDiffCallback : DiffUtil.ItemCallback<Photo>() {

    override fun areItemsTheSame(oldItem: Photo, newItem: Photo): Boolean = oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: Photo, newItem: Photo): Boolean = oldItem == newItem
}