package com.codemybrainsout.imageviewer.view.collection

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator

import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

import com.bumptech.glide.Glide
import com.codemybrainsout.imageviewer.databinding.ItemCollectionBinding
import com.codemybrainsout.imageviewer.item.CollectionItemViewModel
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.utility.Utils

import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class CollectionAdapter @Inject constructor(
    @ApplicationContext private val mContext: Context
) : ListAdapter<Collection, CollectionAdapter.BindingHolder>(CollectionDiffCallback()) {

    private var lastAnimatedPosition = -1
    private val ANIMATED_ITEMS_COUNT = 2

    var recyclerViewItemClickListener: RecyclerViewItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BindingHolder {
        val collectionBinding = ItemCollectionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BindingHolder(collectionBinding)
    }

    override fun onBindViewHolder(holder: BindingHolder, position: Int) {
        runEnterAnimation(holder.itemView, position)
        val collectionBinding = holder.binding
        val collectionViewModel = CollectionItemViewModel(mContext, getItem(position))
        collectionViewModel.recyclerViewItemClickListener = recyclerViewItemClickListener

        collectionBinding.itemCollectionLL.setOnClickListener { collectionViewModel.onCollectionClick() }
        collectionBinding.itemCollectionUserRL.setOnClickListener { collectionViewModel.onUserClick() }

        collectionBinding.itemCollectionUserTV.text = collectionViewModel.user
        collectionBinding.itemCollectionUsernameTV.text = collectionViewModel.username
        collectionBinding.itemCollectionTitleTV.text = collectionViewModel.title
        collectionBinding.itemCollectionDescriptionTV.text = collectionViewModel.description

        collectionBinding.itemCollectionIV.setBackgroundColor(collectionViewModel.color)
        if (!collectionViewModel.imageUrl.isNullOrEmpty()) {
            Glide.with(mContext)
                .load(collectionViewModel.imageUrl)
                .into(collectionBinding.itemCollectionIV)
        }

        if (!collectionViewModel.userImageUrl.isNullOrEmpty()) {
            Glide.with(mContext)
                .load(collectionViewModel.userImageUrl)
                .into(collectionBinding.itemCollectionUserIV)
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

    class BindingHolder(val binding: ItemCollectionBinding) : RecyclerView.ViewHolder(binding.cardView)
}

private class CollectionDiffCallback : DiffUtil.ItemCallback<Collection>() {

    override fun areItemsTheSame(oldItem: Collection, newItem: Collection): Boolean = oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: Collection, newItem: Collection): Boolean = oldItem == newItem
}