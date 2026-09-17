package com.codemybrainsout.imageviewer.view.photo

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator

import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

import com.bumptech.glide.Glide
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
        val photoBinding = ItemPhotoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BindingHolder(photoBinding)
    }

    override fun onBindViewHolder(holder: BindingHolder, position: Int) {
        runEnterAnimation(holder.itemView, position)
        val photoBinding = holder.binding
        val photoViewModel = PhotoItemViewModel(mContext, getItem(position))
        photoViewModel.recyclerViewItemClickListener = recyclerViewItemClickListener

        photoBinding.itemPhotoLL.setOnClickListener { photoViewModel.onPhotoClick() }
        photoBinding.itemPhotoUserRL.setOnClickListener { photoViewModel.onUserClick() }

        photoBinding.itemPhotoUserTV.text = photoViewModel.user
        photoBinding.itemCollectionUsernameTV.text = photoViewModel.username

        photoBinding.itemPhotoIV.setBackgroundColor(photoViewModel.color)
        if (!photoViewModel.imageUrl.isNullOrEmpty()) {
            Glide.with(mContext)
                .load(photoViewModel.imageUrl)
                .into(photoBinding.itemPhotoIV)
        }

        if (!photoViewModel.userImageUrl.isNullOrEmpty()) {
            Glide.with(mContext)
                .load(photoViewModel.userImageUrl)
                .into(photoBinding.itemPhotoUserIV)
        }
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