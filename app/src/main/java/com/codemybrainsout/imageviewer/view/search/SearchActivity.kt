package com.codemybrainsout.imageviewer.view.search

import android.content.Context
import android.content.Intent
import android.os.Bundle

import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle

import kotlinx.coroutines.launch
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

import dagger.hilt.android.AndroidEntryPoint

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.databinding.ActivitySearchBinding
import com.codemybrainsout.imageviewer.listener.EndlessRecyclerViewScrollListener
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener
import com.codemybrainsout.imageviewer.model.BaseModel
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.utility.PrefHelper
import com.codemybrainsout.imageviewer.view.base.BaseActivity
import com.codemybrainsout.imageviewer.view.detail.DetailActivity
import com.codemybrainsout.imageviewer.view.home.MultiViewAdapter
import com.codemybrainsout.imageviewer.viewmodel.SearchEvent
import com.codemybrainsout.imageviewer.viewmodel.SearchViewModel
import com.mancj.materialsearchbar.MaterialSearchBar

import timber.log.Timber

import javax.inject.Inject

@AndroidEntryPoint
class SearchActivity : BaseActivity(), MaterialSearchBar.OnSearchActionListener, RecyclerViewItemClickListener, SwipeRefreshLayout.OnRefreshListener {

    private lateinit var binding: ActivitySearchBinding

    @Inject
    lateinit var multiViewAdapter: MultiViewAdapter

    private val searchViewModel: SearchViewModel by viewModels()

    private val limit = 20

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.activitySearchSwipeRefreshLayout.isEnabled = false
        binding.activitySearchSwipeRefreshLayout.setOnRefreshListener(this)
        multiViewAdapter.recyclerViewItemClickListener = this
        binding.activitySearchRV.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.activitySearchRV.adapter = multiViewAdapter
        binding.activitySearchRV.addOnScrollListener(object : EndlessRecyclerViewScrollListener(binding.activitySearchRV.layoutManager as StaggeredGridLayoutManager) {
            override fun onLoadMore(page: Int, totalItemsCount: Int, view: RecyclerView) {
                searchViewModel.searchMorePhotos(limit)
            }
        })

        binding.activitySearchBar.setSpeechMode(false)
        binding.activitySearchBar.setNavButtonEnabled(true)
        binding.activitySearchBar.setArrowIcon(R.drawable.ic_arrow_back)
        binding.activitySearchBar.setOnSearchActionListener(this)
        val lastSearches = loadSearchSuggestionFromDisk()
        binding.activitySearchBar.setLastSuggestions(lastSearches)
        binding.activitySearchBar.performClick()

        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    searchViewModel.loading.collect { loading ->
                        if (loading) showLoading() else hideLoading()
                    }
                }
                launch {
                    searchViewModel.photos.collect { photos ->
                        if (photos.isNotEmpty()) {
                            binding.activitySearchSwipeRefreshLayout.isEnabled = true
                        }
                        multiViewAdapter.submitList(photos)
                    }
                }
                launch {
                    searchViewModel.error.collect { error ->
                        showErrorSnackbar(binding.parent, error)
                    }
                }
                launch {
                    searchViewModel.events.collect { event ->
                        when (event) {
                            is SearchEvent.OpenPhoto ->
                                startActivity(DetailActivity.getDetailActivityIntent(this@SearchActivity, event.photo))
                        }
                    }
                }
            }
        }
    }

    private fun loadSearchSuggestionFromDisk(): List<String> = PrefHelper.loadList(this, SEARCH)

    private fun saveSearchSuggestionToDisk(lastSuggestions: List<String>) {
        PrefHelper.storeList(this, SEARCH, lastSuggestions)
    }

    override fun onDestroy() {
        super.onDestroy()
        //save last queries to disk
        saveSearchSuggestionToDisk(binding.activitySearchBar.lastSuggestions.map { it.toString() })
    }

    override fun setToolbar() {
    }

    private fun showLoading() {
        binding.activitySearchSwipeRefreshLayout.isRefreshing = true
    }

    private fun hideLoading() {
        if (binding.activitySearchSwipeRefreshLayout.isRefreshing) {
            binding.activitySearchSwipeRefreshLayout.isRefreshing = false
        }
    }

    override fun onSearchStateChanged(enabled: Boolean) {
        Timber.i("Search " + if (enabled) "enabled" else "disabled")
    }

    override fun onSearchConfirmed(text: CharSequence) {
        searchViewModel.searchPhotos(text.toString(), limit)
    }

    override fun onButtonClicked(buttonCode: Int) {
        when (buttonCode) {
            MaterialSearchBar.BUTTON_NAVIGATION -> finish()
        }
    }

    override fun onItemClick(baseModel: BaseModel) {
        searchViewModel.openPhoto(baseModel as Photo)
    }

    override fun onUserClick(user: User) {
    }

    override fun onRefresh() {
        searchViewModel.refresh(limit)
    }

    companion object {
        private const val SEARCH = "search"

        fun getSearchIntent(context: Context): Intent = Intent(context, SearchActivity::class.java)
    }
}