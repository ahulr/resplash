package com.codemybrainsout.imageviewer.view.collection

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem

import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle

import kotlinx.coroutines.launch
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

import dagger.hilt.android.AndroidEntryPoint

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.databinding.ActivityCollectionBinding
import com.codemybrainsout.imageviewer.listener.EndlessRecyclerViewScrollListener
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.BaseModel
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.view.base.BaseActivity
import com.codemybrainsout.imageviewer.view.single.SingleCollectionActivity
import com.codemybrainsout.imageviewer.view.user.UserActivity
import com.codemybrainsout.imageviewer.viewmodel.CollectionListEvent
import com.codemybrainsout.imageviewer.viewmodel.CollectionListViewModel

import javax.inject.Inject

@AndroidEntryPoint
class CollectionActivity : BaseActivity(), RecyclerViewItemClickListener, SwipeRefreshLayout.OnRefreshListener {

    private lateinit var binding: ActivityCollectionBinding

    @Inject
    lateinit var collectionAdapter: CollectionAdapter

    private val collectionListViewModel: CollectionListViewModel by viewModels()

    private val limit = 20

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setToolbar()

        collectionAdapter.recyclerViewItemClickListener = this
        val linearLayoutManager = LinearLayoutManager(this)
        binding.activityCollectionRV.layoutManager = linearLayoutManager
        binding.activityCollectionRV.adapter = collectionAdapter
        binding.activityCollectionSwipeRefreshLayout.setOnRefreshListener(this)
        binding.activityCollectionRV.addOnScrollListener(object : EndlessRecyclerViewScrollListener(linearLayoutManager) {
            override fun onLoadMore(page: Int, totalItemsCount: Int, view: RecyclerView) {
                collectionListViewModel.loadMoreCollections(limit)
            }
        })

        collectionListViewModel.loadCollections(limit)
        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    collectionListViewModel.loading.collect { loading ->
                        if (loading) showLoading() else hideLoading()
                    }
                }
                launch {
                    collectionListViewModel.collections.collect { collections ->
                        collectionAdapter.submitList(collections)
                    }
                }
                launch {
                    collectionListViewModel.error.collect { error ->
                        showErrorSnackbar(binding.parent, error)
                    }
                }
                launch {
                    collectionListViewModel.events.collect { event ->
                        when (event) {
                            is CollectionListEvent.OpenCollection ->
                                startActivity(SingleCollectionActivity.getSingleCollectionIntent(this@CollectionActivity, event.collection))

                            is CollectionListEvent.OpenUser ->
                                startActivity(UserActivity.getUserActivityIntent(this@CollectionActivity, event.user))
                        }
                    }
                }
            }
        }
    }

    private fun showLoading() {
        binding.activityCollectionSwipeRefreshLayout.isRefreshing = true
    }

    private fun hideLoading() {
        if (binding.activityCollectionSwipeRefreshLayout.isRefreshing) {
            binding.activityCollectionSwipeRefreshLayout.isRefreshing = false
        }
    }

    override fun onRefresh() {
        collectionListViewModel.loadCollections(limit)
    }

    override fun onItemClick(baseModel: BaseModel) {
        collectionListViewModel.openCollection(baseModel as Collection)
    }

    override fun onUserClick(user: User) {
        collectionListViewModel.openUser(user)
    }

    override fun setToolbar() {
        setSupportActionBar(binding.activityCollectionToolbar)
        val actionBar = supportActionBar
        actionBar?.apply {
            setTitle(R.string.title_collection)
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
        fun getCollectionActivityIntent(context: Context): Intent = Intent(context, CollectionActivity::class.java)
    }
}