package com.codemybrainsout.imageviewer.view.single

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem

import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

import dagger.hilt.android.AndroidEntryPoint

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.databinding.ActivitySingleCollectionBinding
import com.codemybrainsout.imageviewer.listener.EndlessRecyclerViewScrollListener
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.BaseModel
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.view.base.BaseActivity
import com.codemybrainsout.imageviewer.view.detail.DetailActivity
import com.codemybrainsout.imageviewer.view.photo.PhotoAdapter
import com.codemybrainsout.imageviewer.view.user.UserActivity
import com.codemybrainsout.imageviewer.viewmodel.SingleCollectionEffect
import com.codemybrainsout.imageviewer.viewmodel.SingleCollectionIntent
import com.codemybrainsout.imageviewer.viewmodel.SingleCollectionViewModel

import javax.inject.Inject

@AndroidEntryPoint
class SingleCollectionActivity : BaseActivity(), RecyclerViewItemClickListener, SwipeRefreshLayout.OnRefreshListener {

    private lateinit var binding: ActivitySingleCollectionBinding

    @Inject
    lateinit var photoAdapter: PhotoAdapter

    private val singleCollectionViewModel: SingleCollectionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySingleCollectionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setToolbar()

        binding.activitySingleSwipeRefreshLayout.setOnRefreshListener(this)
        photoAdapter.recyclerViewItemClickListener = this
        val linearLayoutManager = LinearLayoutManager(this)
        binding.activitySingleRV.layoutManager = linearLayoutManager
        binding.activitySingleRV.adapter = photoAdapter
        binding.activitySingleRV.addOnScrollListener(object : EndlessRecyclerViewScrollListener(linearLayoutManager) {
            override fun onLoadMore(page: Int, totalItemsCount: Int, view: RecyclerView) {
                singleCollectionViewModel.onIntent(SingleCollectionIntent.LoadMorePhotos)
            }
        })

        singleCollectionViewModel.state.value.collection?.let {
            supportActionBar?.setTitle(it.title.orEmpty())
        }
        singleCollectionViewModel.onIntent(SingleCollectionIntent.LoadPhotos)
        observeViewModel()
    }

    private fun observeViewModel() {
        singleCollectionViewModel.state.collectWhenStarted { state ->
            if (state.loading) showLoading() else hideLoading()
            photoAdapter.submitList(state.photos)
        }
        singleCollectionViewModel.effects.collectWhenStarted { effect ->
            when (effect) {
                is SingleCollectionEffect.OpenPhoto ->
                    startActivity(DetailActivity.getDetailActivityIntent(this, effect.photo))

                is SingleCollectionEffect.OpenUser ->
                    startActivity(UserActivity.getUserActivityIntent(this, effect.user))

                is SingleCollectionEffect.ShowError ->
                    showErrorSnackbar(binding.parent, effect.message)
            }
        }
    }

    private fun showLoading() {
        binding.activitySingleSwipeRefreshLayout.isRefreshing = true
    }

    private fun hideLoading() {
        if (binding.activitySingleSwipeRefreshLayout.isRefreshing) {
            binding.activitySingleSwipeRefreshLayout.isRefreshing = false
        }
    }

    override fun onRefresh() {
        singleCollectionViewModel.onIntent(SingleCollectionIntent.LoadPhotos)
    }

    override fun onItemClick(baseModel: BaseModel) {
        singleCollectionViewModel.onIntent(SingleCollectionIntent.OpenPhoto(baseModel as Photo))
    }

    override fun onUserClick(user: User) {
        singleCollectionViewModel.onIntent(SingleCollectionIntent.OpenUser(user))
    }

    override fun setToolbar() {
        setSupportActionBar(binding.activitySingleToolbar)
        val actionBar = supportActionBar
        actionBar?.apply {
            setDisplayShowTitleEnabled(true)
            setDisplayHomeAsUpEnabled(true)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id = item.itemId
        if (id == android.R.id.home) {
            onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        fun getSingleCollectionIntent(context: Context, collection: Collection): Intent {
            val intent = Intent(context, SingleCollectionActivity::class.java)
            intent.putExtra(SingleCollectionViewModel.EXTRA_COLLECTION, collection)
            return intent
        }
    }
}