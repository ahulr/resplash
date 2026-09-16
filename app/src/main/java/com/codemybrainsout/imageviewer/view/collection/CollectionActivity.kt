package com.codemybrainsout.imageviewer.view.collection

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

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

import javax.inject.Inject

class CollectionActivity : BaseActivity(), CollectionContract.View, RecyclerViewItemClickListener, SwipeRefreshLayout.OnRefreshListener {

    private lateinit var binding: ActivityCollectionBinding

    @Inject
    lateinit var collectionAdapter: CollectionAdapter

    @Inject
    lateinit var collectionPresenter: CollectionPresenter

    private var page = 1
    private val limit = 20

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setToolbar()

        val collectionComponent = DaggerCollectionComponent.builder()
            .appComponent(appComponent)
            .collectionModule(CollectionModule(this)).build()
        collectionComponent.inject(this)

        collectionAdapter.recyclerViewItemClickListener = this
        val linearLayoutManager = LinearLayoutManager(this)
        binding.activityCollectionRV.layoutManager = linearLayoutManager
        binding.activityCollectionRV.adapter = collectionAdapter
        binding.activityCollectionSwipeRefreshLayout.setOnRefreshListener(this)
        binding.activityCollectionRV.addOnScrollListener(object : EndlessRecyclerViewScrollListener(linearLayoutManager) {
            override fun onLoadMore(page: Int, totalItemsCount: Int, view: RecyclerView) {
                collectionPresenter.loadMoreCollections(page, limit)
            }
        })

        collectionPresenter.loadCollections(page, limit)
    }

    override fun showLoading() {
        binding.activityCollectionSwipeRefreshLayout.isRefreshing = true
    }

    override fun hideLoading() {
        if (binding.activityCollectionSwipeRefreshLayout.isRefreshing) {
            binding.activityCollectionSwipeRefreshLayout.isRefreshing = false
        }
    }

    override fun showUser(user: User) {
        val intent = UserActivity.getUserActivityIntent(this, user)
        startActivity(intent)
    }

    override fun showCollection(collection: Collection) {
        val intent = SingleCollectionActivity.getSingleCollectionIntent(this, collection)
        startActivity(intent)
    }

    override fun refreshCollections(list: List<Collection>) {
        collectionAdapter.setCollections(list)
    }

    override fun addCollections(list: List<Collection>) {
        collectionAdapter.addCollections(list)
    }

    override fun showError(s: String) {
        showErrorSnackbar(binding.parent, s)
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

    override fun onItemClick(baseModel: BaseModel) {
        collectionPresenter.openCollection(baseModel as Collection)
    }

    override fun onUserClick(user: User) {
        collectionPresenter.openUser(user)
    }

    override fun onRefresh() {
        page = 1
        collectionPresenter.loadCollections(page, limit)
    }

    companion object {
        fun getCollectionActivityIntent(context: Context): Intent = Intent(context, CollectionActivity::class.java)
    }
}