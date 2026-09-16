package com.codemybrainsout.imageviewer.view.collection

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator

import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.databinding.ItemCollectionBinding
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.utility.Utils
import com.codemybrainsout.imageviewer.viewmodel.CollectionViewModel

import java.util.ArrayList

/**
 * Created by ahulr on 06-06-2017.
 */
class CollectionAdapter(private val mContext: Context) : RecyclerView.Adapter<CollectionAdapter.BindingHolder>() {

    private val collectionList: MutableList<Collection> = ArrayList()
    private var lastAnimatedPosition = -1
    private val ANIMATED_ITEMS_COUNT = 2

    var recyclerViewItemClickListener: RecyclerViewItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BindingHolder {
        val collectionBinding = DataBindingUtil.inflate<ItemCollectionBinding>(
            LayoutInflater.from(parent.context),
            R.layout.item_collection,
            parent,
            false
        )
        return BindingHolder(collectionBinding)
    }

    // Used Data binding to set values directly to the view item
    override fun onBindViewHolder(holder: BindingHolder, position: Int) {
        runEnterAnimation(holder.itemView, position)
        val collectionBinding = holder.binding
        val collectionViewModel = CollectionViewModel(mContext, collectionList[position])
        collectionViewModel.recyclerViewItemClickListener = recyclerViewItemClickListener
        collectionBinding.viewModel = collectionViewModel
    }

    private fun runEnterAnimation(view: View, position: Int) {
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

    fun addItem(collection: Collection) {
        if (!collectionList.contains(collection)) {
            collectionList.add(collection)
            notifyItemInserted(collectionList.size - 1)
        } else {
            collectionList[collectionList.indexOf(collection)] = collection
            notifyItemChanged(collectionList.indexOf(collection))
        }
    }

    fun setCollections(list: List<Collection>) {
        collectionList.clear()
        notifyDataSetChanged()
        addCollections(list)
    }

    fun addCollections(list: List<Collection>) {
        for (collection in list) {
            addItem(collection)
        }
    }

    override fun getItemCount(): Int = collectionList.size

    class BindingHolder(val binding: ItemCollectionBinding) : RecyclerView.ViewHolder(binding.cardView)
}