package com.codemybrainsout.imageviewer.view.photo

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
import com.codemybrainsout.imageviewer.databinding.ActivityPhotoBinding
import com.codemybrainsout.imageviewer.listener.EndlessRecyclerViewScrollListener
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.BaseModel
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.view.base.BaseActivity
import com.codemybrainsout.imageviewer.view.detail.DetailActivity
import com.codemybrainsout.imageviewer.view.user.UserActivity
import com.codemybrainsout.imageviewer.viewmodel.PhotoListEffect
import com.codemybrainsout.imageviewer.viewmodel.PhotoListIntent
import com.codemybrainsout.imageviewer.viewmodel.PhotoListViewModel

import javax.inject.Inject

@AndroidEntryPoint
class PhotoActivity : BaseActivity(), RecyclerViewItemClickListener, SwipeRefreshLayout.OnRefreshListener {

    private lateinit var binding: ActivityPhotoBinding

    @Inject
    lateinit var photoAdapter: PhotoAdapter

    private val photoListViewModel: PhotoListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPhotoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setToolbar()

        binding.activityPhotoSwipeRefreshLayout.setOnRefreshListener(this)
        photoAdapter.recyclerViewItemClickListener = this
        val linearLayoutManager = LinearLayoutManager(this)
        binding.activityPhotoRV.layoutManager = linearLayoutManager
        binding.activityPhotoRV.adapter = photoAdapter
        binding.activityPhotoRV.addOnScrollListener(object : EndlessRecyclerViewScrollListener(linearLayoutManager) {
            override fun onLoadMore(page: Int, totalItemsCount: Int, view: RecyclerView) {
                photoListViewModel.onIntent(PhotoListIntent.LoadMorePhotos)
            }
        })

        photoListViewModel.onIntent(PhotoListIntent.LoadPhotos)
        observeViewModel()
    }

    private fun observeViewModel() {
        photoListViewModel.state.collectWhenStarted { state ->
            if (state.loading) showLoading() else hideLoading()
            photoAdapter.submitList(state.photos)
        }
        photoListViewModel.effects.collectWhenStarted { effect ->
            when (effect) {
                is PhotoListEffect.OpenPhoto ->
                    startActivity(DetailActivity.getDetailActivityIntent(this, effect.photo))

                is PhotoListEffect.OpenUser ->
                    startActivity(UserActivity.getUserActivityIntent(this, effect.user))

                is PhotoListEffect.ShowError ->
                    showErrorSnackbar(binding.parent, effect.message)
            }
        }
    }

    private fun showLoading() {
        binding.activityPhotoSwipeRefreshLayout.isRefreshing = true
    }

    private fun hideLoading() {
        if (binding.activityPhotoSwipeRefreshLayout.isRefreshing) {
            binding.activityPhotoSwipeRefreshLayout.isRefreshing = false
        }
    }

    override fun onRefresh() {
        photoListViewModel.onIntent(PhotoListIntent.LoadPhotos)
    }

    override fun onItemClick(baseModel: BaseModel) {
        photoListViewModel.onIntent(PhotoListIntent.OpenPhoto(baseModel as Photo))
    }

    override fun onUserClick(user: User) {
        photoListViewModel.onIntent(PhotoListIntent.OpenUser(user))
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

    companion object {
        fun getPhotoActivityIntent(context: Context): Intent = Intent(context, PhotoActivity::class.java)
    }
}