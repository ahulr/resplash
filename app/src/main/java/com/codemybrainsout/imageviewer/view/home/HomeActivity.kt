package com.codemybrainsout.imageviewer.view.home

import android.os.Bundle

import androidx.activity.viewModels
import androidx.recyclerview.widget.StaggeredGridLayoutManager

import dagger.hilt.android.AndroidEntryPoint

import com.codemybrainsout.imageviewer.databinding.ActivityHomeBinding
import com.codemybrainsout.imageviewer.listener.FooterItemClickListener
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.BaseModel
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.Footer
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.view.base.BaseActivity
import com.codemybrainsout.imageviewer.view.collection.CollectionActivity
import com.codemybrainsout.imageviewer.view.detail.DetailActivity
import com.codemybrainsout.imageviewer.view.photo.PhotoActivity
import com.codemybrainsout.imageviewer.view.search.SearchActivity
import com.codemybrainsout.imageviewer.view.single.SingleCollectionActivity
import com.codemybrainsout.imageviewer.viewmodel.HomeEffect
import com.codemybrainsout.imageviewer.viewmodel.HomeIntent
import com.codemybrainsout.imageviewer.viewmodel.HomeViewModel

import javax.inject.Inject

@AndroidEntryPoint
class HomeActivity : BaseActivity(), RecyclerViewItemClickListener, FooterItemClickListener {

    private lateinit var binding: ActivityHomeBinding

    @Inject
    lateinit var multiViewAdapter: MultiViewAdapter

    private val homeViewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        multiViewAdapter.recyclerViewItemClickListener = this
        multiViewAdapter.footerItemClickListener = this

        binding.activityHomeRV.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.activityHomeRV.adapter = multiViewAdapter

        binding.activityHomeSearchCV.setOnClickListener { openSearch() }

        homeViewModel.onIntent(HomeIntent.LoadPhotos)
        observeViewModel()
    }

    private fun observeViewModel() {
        homeViewModel.state.collectWhenStarted { state ->
            if (state.loading) showLoading() else hideLoading()
            multiViewAdapter.submitList(state.items)
        }
        homeViewModel.effects.collectWhenStarted { effect ->
            when (effect) {
                is HomeEffect.OpenPhoto ->
                    startActivity(DetailActivity.getDetailActivityIntent(this, effect.photo))

                is HomeEffect.OpenCollection ->
                    startActivity(SingleCollectionActivity.getSingleCollectionIntent(this, effect.collection))

                HomeEffect.OpenAllPhotos ->
                    startActivity(PhotoActivity.getPhotoActivityIntent(this))

                HomeEffect.OpenAllCollections ->
                    startActivity(CollectionActivity.getCollectionActivityIntent(this))

                is HomeEffect.ShowError ->
                    showErrorSnackbar(binding.parent, effect.message)
            }
        }
    }

    private fun showLoading() {
        addProgressLayout(this, binding.parent)
    }

    private fun hideLoading() {
        removeProgressLayout(binding.parent)
    }

    override fun onFooterClick(footer: Footer) {
        when (footer.type) {
            Footer.Type.Collection -> homeViewModel.onIntent(HomeIntent.ViewAllCollections)
            else -> homeViewModel.onIntent(HomeIntent.ViewAllPhotos)
        }
    }

    override fun onItemClick(baseModel: BaseModel) {
        when (baseModel) {
            is Photo -> homeViewModel.onIntent(HomeIntent.OpenPhoto(baseModel))
            is Collection -> homeViewModel.onIntent(HomeIntent.OpenCollection(baseModel))
        }
    }

    override fun onUserClick(user: User) {
    }

    override fun setToolbar() {
    }

    fun openSearch() {
        val intent = SearchActivity.getSearchIntent(this)
        startActivity(intent)
    }
}