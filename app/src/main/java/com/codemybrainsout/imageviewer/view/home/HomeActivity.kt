package com.codemybrainsout.imageviewer.view.home

import android.os.Bundle

import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.StaggeredGridLayoutManager

import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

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
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    homeViewModel.loading.collect { loading ->
                        if (loading) showLoading() else hideLoading()
                    }
                }
                launch {
                    homeViewModel.items.collect { items ->
                        multiViewAdapter.submitList(items)
                    }
                }
                launch {
                    homeViewModel.error.collect { error ->
                        showErrorSnackbar(binding.parent, error)
                    }
                }
                launch {
                    homeViewModel.events.collect { event ->
                        when (event) {
                            is HomeEvent.OpenPhoto ->
                                startActivity(DetailActivity.getDetailActivityIntent(this@HomeActivity, event.photo))

                            is HomeEvent.OpenCollection ->
                                startActivity(SingleCollectionActivity.getSingleCollectionIntent(this@HomeActivity, event.collection))

                            HomeEvent.OpenAllPhotos ->
                                startActivity(PhotoActivity.getPhotoActivityIntent(this@HomeActivity))

                            HomeEvent.OpenAllCollections ->
                                startActivity(CollectionActivity.getCollectionActivityIntent(this@HomeActivity))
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