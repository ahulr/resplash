package com.codemybrainsout.imageviewer.view.single

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem

import androidx.core.content.IntentCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.api.CollectionService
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

import javax.inject.Inject

class SingleCollectionActivity : BaseActivity(), SingleContract.View, RecyclerViewItemClickListener, SwipeRefreshLayout.OnRefreshListener {

    private lateinit var binding: ActivitySingleCollectionBinding

    private var page = 1
    private val limit = 20

    @Inject
    lateinit var collectionService: CollectionService

    var collection: Collection? = null

    @Inject
    lateinit var photoAdapter: PhotoAdapter

    lateinit var singlePresenter: SinglePresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySingleCollectionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setToolbar()

        val singleComponent = DaggerSingleComponent.builder()
            .appComponent(appComponent)
            .singleModule(SingleModule(this))
            .build()
        singleComponent.inject(this)

        binding.activitySingleSwipeRefreshLayout.setOnRefreshListener(this)
        photoAdapter.recyclerViewItemClickListener = this
        val linearLayoutManager = LinearLayoutManager(this)
        binding.activitySingleRV.layoutManager = linearLayoutManager
        binding.activitySingleRV.adapter = photoAdapter
        binding.activitySingleRV.addOnScrollListener(object : EndlessRecyclerViewScrollListener(linearLayoutManager) {
            override fun onLoadMore(page: Int, totalItemsCount: Int, view: RecyclerView) {
                singlePresenter.loadMorePhotos(page, limit)
            }
        })

        if (intent.hasExtra(EXTRA_COLLECTION)) {
            collection = IntentCompat.getSerializableExtra(intent, EXTRA_COLLECTION, Collection::class.java)
            val currentCollection = collection ?: return
            singlePresenter = SinglePresenter(collectionService, this, currentCollection)
            singlePresenter.loadCollection(currentCollection)
            singlePresenter.loadPhotos(page, limit)
        }
    }

    override fun showLoading() {
        binding.activitySingleSwipeRefreshLayout.isRefreshing = true
    }

    override fun hideLoading() {
        if (binding.activitySingleSwipeRefreshLayout.isRefreshing) {
            binding.activitySingleSwipeRefreshLayout.isRefreshing = false
        }
    }

    override fun showUser(user: User) {
        val intent = UserActivity.getUserActivityIntent(this, user)
        startActivity(intent)
    }

    override fun showPhoto(photo: Photo) {
        val intent = DetailActivity.getDetailActivityIntent(this, photo)
        startActivity(intent)
    }

    override fun showCollectionDetails(collection: Collection) {
        supportActionBar?.setTitle(collection.title.orEmpty())
    }

    override fun refreshPhotos(list: List<Photo>) {
        photoAdapter.setPhotos(list)
    }

    override fun addPhotos(list: List<Photo>) {
        photoAdapter.addPhotos(list)
    }

    override fun showError(s: String) {
        showErrorSnackbar(binding.parent, s)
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

    override fun onItemClick(baseModel: BaseModel) {
        singlePresenter.openPhoto(baseModel as Photo)
    }

    override fun onUserClick(user: User) {
        singlePresenter.openUser(user)
    }

    override fun onRefresh() {
        page = 1
        singlePresenter.loadPhotos(page, limit)
    }

    companion object {
        private const val EXTRA_COLLECTION = "extra_collection"

        fun getSingleCollectionIntent(context: Context, collection: Collection): Intent {
            val intent = Intent(context, SingleCollectionActivity::class.java)
            intent.putExtra(EXTRA_COLLECTION, collection)
            return intent
        }
    }
}