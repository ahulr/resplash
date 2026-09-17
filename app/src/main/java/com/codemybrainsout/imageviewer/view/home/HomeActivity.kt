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
import com.codemybrainsout.imageviewer.viewmodel.HomeEvent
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

        homeViewModel.loadPhotos()
        observeViewModel()
    }

    private fun observeViewModel() {
        homeViewModel.loading.collectWhenStarted { loading ->
            if (loading) showLoading() else hideLoading()
        }
        homeViewModel.items.collectWhenStarted { items ->
            multiViewAdapter.submitList(items)
        }
        homeViewModel.error.collectWhenStarted { error ->
            showErrorSnackbar(binding.parent, error)
        }
        homeViewModel.events.collectWhenStarted { event ->
            when (event) {
                is HomeEvent.OpenPhoto ->
                    startActivity(DetailActivity.getDetailActivityIntent(this, event.photo))

                is HomeEvent.OpenCollection ->
                    startActivity(SingleCollectionActivity.getSingleCollectionIntent(this, event.collection))

                HomeEvent.OpenAllPhotos ->
                    startActivity(PhotoActivity.getPhotoActivityIntent(this))

                HomeEvent.OpenAllCollections ->
                    startActivity(CollectionActivity.getCollectionActivityIntent(this))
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
            Footer.Type.Collection -> homeViewModel.viewAllCollections()
            else -> homeViewModel.viewAllPhotos()
        }
    }

    override fun onItemClick(baseModel: BaseModel) {
        when (baseModel) {
            is Photo -> homeViewModel.openPhoto(baseModel)
            is Collection -> homeViewModel.openCollection(baseModel)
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