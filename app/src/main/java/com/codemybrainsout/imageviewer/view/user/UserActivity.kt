package com.codemybrainsout.imageviewer.view.user

import android.animation.Animator
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.ViewAnimationUtils
import android.view.animation.AccelerateInterpolator

import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle

import kotlinx.coroutines.launch
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager

import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint

import com.codemybrainsout.imageviewer.databinding.ActivityUserBinding
import com.codemybrainsout.imageviewer.listener.EndlessRecyclerViewScrollListener
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.BaseModel
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.transformation.BlurTransformation
import com.codemybrainsout.imageviewer.view.base.BaseActivity
import com.codemybrainsout.imageviewer.view.detail.DetailActivity
import com.codemybrainsout.imageviewer.view.home.MultiViewAdapter
import com.codemybrainsout.imageviewer.viewmodel.UserEvent
import com.codemybrainsout.imageviewer.viewmodel.UserViewModel

import javax.inject.Inject

@AndroidEntryPoint
class UserActivity : BaseActivity(), RecyclerViewItemClickListener {

    private lateinit var binding: ActivityUserBinding

    @Inject
    lateinit var multiViewAdapter: MultiViewAdapter

    private val userViewModel: UserViewModel by viewModels()

    private val limit = 20

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setToolbar()

        multiViewAdapter.recyclerViewItemClickListener = this
        val staggeredGridLayoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.activityUserPhotosRV.layoutManager = staggeredGridLayoutManager
        binding.activityUserPhotosRV.adapter = multiViewAdapter
        binding.activityUserPhotosRV.addOnScrollListener(object : EndlessRecyclerViewScrollListener(staggeredGridLayoutManager) {
            override fun onLoadMore(page: Int, totalItemsCount: Int, view: RecyclerView) {
                userViewModel.loadMorePhotos(limit)
            }
        })

        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    userViewModel.loading.collect { loading ->
                        if (loading) showLoading() else hideLoading()
                    }
                }
                launch {
                    userViewModel.user.collect { user ->
                        user?.let { showUser(it) }
                    }
                }
                launch {
                    userViewModel.photos.collect { photos ->
                        multiViewAdapter.submitList(photos)
                    }
                }
                launch {
                    userViewModel.error.collect { error ->
                        showErrorSnackbar(binding.parent, error)
                    }
                }
                launch {
                    userViewModel.events.collect { event ->
                        when (event) {
                            is UserEvent.OpenPhoto ->
                                startActivity(DetailActivity.getDetailActivityIntent(this@UserActivity, event.photo))
                        }
                    }
                }
            }
        }
    }

    private fun showLoading() {
        addProgressLayout(this, binding.parent)
    }

    private fun hideLoading() {
        removeProgressLayout(binding.parent)
    }

    private fun beginEnterTransition() {
        binding.activityUserBackgroundIV.post {
            val circularReveal: Animator = ViewAnimationUtils.createCircularReveal(
                binding.activityUserBackgroundIV,
                binding.activityUserBackgroundIV.width / 2,
                0,
                0f,
                binding.activityUserBackgroundIV.width.toFloat()
            )
            circularReveal.interpolator = AccelerateInterpolator(1.5f)
            circularReveal.duration = 500
            circularReveal.start()
        }
    }

    private fun showUser(user: User) {
        val profileImage = user.profileImage?.large

        if (!profileImage.isNullOrEmpty()) {
            Glide.with(this)
                .load(profileImage)
                .into(binding.activityUserProfileIV)
        }

        if (!profileImage.isNullOrEmpty()) {
            Glide.with(this)
                .load(profileImage)
                .transform(BlurTransformation(this, 15))
                .into(binding.activityUserBackgroundIV)
        }

        beginEnterTransition()

        binding.activityUserCollapsingToolbar.setTitleEnabled(true)
        binding.activityUserCollapsingToolbar.setExpandedTitleColor(Color.TRANSPARENT)
        binding.activityUserCollapsingToolbar.setCollapsedTitleTextColor(Color.WHITE)
        binding.activityUserCollapsingToolbar.title = user.name.orEmpty()

        binding.activityUserNameTV.text = user.name.orEmpty()
        binding.activityUserBioTV.text = user.bio.orEmpty()
        binding.activityUsersFollowersTV.text = "${user.followersCount ?: 0} Followers"
        binding.activityUsersFollowingTV.text = "${user.followingCount ?: 0} Following"
    }

    override fun onItemClick(baseModel: BaseModel) {
        userViewModel.openPhoto(baseModel as Photo)
    }

    override fun onUserClick(user: User) {
    }

    override fun setToolbar() {
        setSupportActionBar(binding.activityUserToolbar)
        val actionBar = supportActionBar
        actionBar?.apply {
            setDisplayShowTitleEnabled(false)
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
        fun getUserActivityIntent(context: Context, user: User): Intent {
            val intent = Intent(context, UserActivity::class.java)
            intent.putExtra(UserViewModel.EXTRA_USER, user)
            return intent
        }
    }
}