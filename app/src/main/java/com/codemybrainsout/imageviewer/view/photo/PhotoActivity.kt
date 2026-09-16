package com.codemybrainsout.imageviewer.view.photo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.api.PhotoService
import com.codemybrainsout.imageviewer.databinding.ActivityPhotoBinding
import com.codemybrainsout.imageviewer.listener.EndlessRecyclerViewScrollListener
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.BaseModel
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.view.base.BaseActivity
import com.codemybrainsout.imageviewer.view.detail.DetailActivity
import com.codemybrainsout.imageviewer.view.user.UserActivity

import javax.inject.Inject

class PhotoActivity : BaseActivity(), PhotoContract.View, RecyclerViewItemClickListener, SwipeRefreshLayout.OnRefreshListener {

    private lateinit var binding: ActivityPhotoBinding

    @Inject
    lateinit var photoAdapter: PhotoAdapter

    @Inject
    lateinit var photoService: PhotoService

    @Inject
    lateinit var photoPresenter: PhotoPresenter

    private var page = 1
    private val limit = 20
    private val orderBy = "latest"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPhotoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setToolbar()

        val photoComponent = DaggerPhotoComponent.builder()
            .appComponent(appComponent)
            .photoModule(PhotoModule(this))
            .build()
        photoComponent.inject(this)

        binding.activityPhotoSwipeRefreshLayout.setOnRefreshListener(this)
        photoAdapter.recyclerViewItemClickListener = this
        val linearLayoutManager = LinearLayoutManager(this)
        binding.activityPhotoRV.layoutManager = linearLayoutManager
        binding.activityPhotoRV.adapter = photoAdapter
        binding.activityPhotoRV.addOnScrollListener(object : EndlessRecyclerViewScrollListener(linearLayoutManager) {
            override fun onLoadMore(page: Int, totalItemsCount: Int, view: RecyclerView) {
                photoPresenter.loadMorePhotos(page, limit, orderBy)
            }
        })

        photoPresenter.loadPhotos(page, limit, orderBy)
    }

    override fun showLoading() {
        binding.activityPhotoSwipeRefreshLayout.isRefreshing = true
    }

    override fun hideLoading() {
        if (binding.activityPhotoSwipeRefreshLayout.isRefreshing) {
            binding.activityPhotoSwipeRefreshLayout.isRefreshing = false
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
        setSupportActionBar(binding.activityPhotoToolbar)
        val actionBar = supportActionBar
        actionBar?.apply {
            setTitle(R.string.title_photo)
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
        photoPresenter.openPhoto(baseModel as Photo)
    }

    override fun onUserClick(user: User) {
        photoPresenter.openUser(user)
    }

    override fun onRefresh() {
        page = 1
        photoPresenter.loadPhotos(page, limit, orderBy)
    }

    companion object {
        fun getPhotoActivityIntent(context: Context): Intent = Intent(context, PhotoActivity::class.java)
    }
}