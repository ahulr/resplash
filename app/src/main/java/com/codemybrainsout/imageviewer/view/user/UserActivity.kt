package com.codemybrainsout.imageviewer.view.user

import android.animation.Animator
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.ViewAnimationUtils
import android.view.animation.AccelerateInterpolator

import androidx.core.content.IntentCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager

import com.bumptech.glide.Glide
import com.codemybrainsout.imageviewer.R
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

import javax.inject.Inject

class UserActivity : BaseActivity(), UserContract.View, RecyclerViewItemClickListener {

    private lateinit var binding: ActivityUserBinding

    @Inject
    lateinit var multiViewAdapter: MultiViewAdapter

    @Inject
    lateinit var userPresenter: UserPresenter

    private var page = 1
    private val limit = 20
    private var username: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setToolbar()

        val userComponent = DaggerUserComponent.builder()
            .appComponent(appComponent)
            .userModule(UserModule(this))
            .build()
        userComponent.inject(this)

        multiViewAdapter.recyclerViewItemClickListener = this
        val staggeredGridLayoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.activityUserPhotosRV.layoutManager = staggeredGridLayoutManager
        binding.activityUserPhotosRV.adapter = multiViewAdapter
        binding.activityUserPhotosRV.addOnScrollListener(object : EndlessRecyclerViewScrollListener(staggeredGridLayoutManager) {
            override fun onLoadMore(page: Int, totalItemsCount: Int, view: RecyclerView) {
                userPresenter.loadMorePhotos(username.orEmpty(), page, limit)
            }
        })

        if (intent.hasExtra(EXTRA_USER)) {
            val user = IntentCompat.getSerializableExtra(intent, EXTRA_USER, User::class.java)
            username = user?.username
            user?.let { userPresenter.loadUser(username.orEmpty()) }
        }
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

    override fun showLoading() {
        addProgressLayout(this, binding.parent)
    }

    override fun hideLoading() {
        removeProgressLayout(binding.parent)
    }

    override fun showUser(user: User) {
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

        userPresenter.loadPhotos(user.username.orEmpty(), page, limit)
    }

    override fun refreshPhotos(list: List<Photo>) {
        multiViewAdapter.setPhotos(list)
    }

    override fun addPhotos(list: List<Photo>) {
        multiViewAdapter.addPhotos(list)
    }

    override fun showPhotoDetails(photo: Photo) {
        val intent = DetailActivity.getDetailActivityIntent(this, photo)
        startActivity(intent)
    }

    override fun showError(s: String) {
        showErrorSnackbar(binding.parent, s)
    }

    override fun onItemClick(baseModel: BaseModel) {
        userPresenter.openPhotoDetails(baseModel as Photo)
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
        private const val EXTRA_USER = "extra_user"

        fun getUserActivityIntent(context: Context, user: User): Intent {
            val intent = Intent(context, UserActivity::class.java)
            intent.putExtra(EXTRA_USER, user)
            return intent
        }
    }
}