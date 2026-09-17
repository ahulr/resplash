package com.codemybrainsout.imageviewer.view.search

import android.content.Context
import android.content.Intent
import android.os.Bundle

import androidx.activity.viewModels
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
import com.codemybrainsout.imageviewer.viewmodel.SearchEffect
import com.codemybrainsout.imageviewer.viewmodel.SearchIntent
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
                searchViewModel.onIntent(SearchIntent.LoadMorePhotos)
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
        searchViewModel.state.collectWhenStarted { state ->
            if (state.loading) showLoading() else hideLoading()
            if (state.photos.isNotEmpty()) {
                binding.activitySearchSwipeRefreshLayout.isEnabled = true
            }
            multiViewAdapter.submitList(state.photos)
        }
        searchViewModel.effects.collectWhenStarted { effect ->
            when (effect) {
                is SearchEffect.OpenPhoto ->
                    startActivity(DetailActivity.getDetailActivityIntent(this, effect.photo))

                is SearchEffect.ShowError ->
                    showErrorSnackbar(binding.parent, effect.message)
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
        searchViewModel.onIntent(SearchIntent.SearchPhotos(text.toString()))
    }

    override fun onButtonClicked(buttonCode: Int) {
        when (buttonCode) {
            MaterialSearchBar.BUTTON_NAVIGATION -> finish()
        }
    }

    override fun onItemClick(baseModel: BaseModel) {
        searchViewModel.onIntent(SearchIntent.OpenPhoto(baseModel as Photo))
    }

    override fun onUserClick(user: User) {
    }

    override fun onRefresh() {
        searchViewModel.onIntent(SearchIntent.Refresh)
    }

    companion object {
        private const val SEARCH = "search"

        fun getSearchIntent(context: Context): Intent = Intent(context, SearchActivity::class.java)
    }
}