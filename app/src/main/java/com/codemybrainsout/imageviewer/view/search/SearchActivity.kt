package com.codemybrainsout.imageviewer.view.search

import android.content.Context
import android.content.Intent
import android.os.Bundle

import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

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
import com.mancj.materialsearchbar.MaterialSearchBar

import timber.log.Timber

import javax.inject.Inject

class SearchActivity : BaseActivity(), SearchContract.View, MaterialSearchBar.OnSearchActionListener, RecyclerViewItemClickListener, SwipeRefreshLayout.OnRefreshListener {

    private lateinit var binding: ActivitySearchBinding

    @Inject
    lateinit var searchPresenter: SearchPresenter

    @Inject
    lateinit var multiViewAdapter: MultiViewAdapter

    private var page = 1
    private val limit = 20
    private var query: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val searchComponent = DaggerSearchComponent.builder()
            .appComponent(appComponent)
            .searchModule(SearchModule(this))
            .build()
        searchComponent.inject(this)

        binding.activitySearchSwipeRefreshLayout.isEnabled = false
        binding.activitySearchSwipeRefreshLayout.setOnRefreshListener(this)
        multiViewAdapter.recyclerViewItemClickListener = this
        binding.activitySearchRV.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.activitySearchRV.adapter = multiViewAdapter
        binding.activitySearchRV.addOnScrollListener(object : EndlessRecyclerViewScrollListener(binding.activitySearchRV.layoutManager as StaggeredGridLayoutManager) {
            override fun onLoadMore(page: Int, totalItemsCount: Int, view: RecyclerView) {
                searchPresenter.searchMorePhotos(query, page, limit)
            }
        })

        binding.activitySearchBar.setSpeechMode(false)
        binding.activitySearchBar.setNavButtonEnabled(true)
        binding.activitySearchBar.setArrowIcon(R.drawable.ic_arrow_back)
        binding.activitySearchBar.setOnSearchActionListener(this)
        val lastSearches = loadSearchSuggestionFromDisk()
        binding.activitySearchBar.setLastSuggestions(lastSearches)
        binding.activitySearchBar.performClick()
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

    override fun showLoading() {
        binding.activitySearchSwipeRefreshLayout.isRefreshing = true
    }

    override fun hideLoading() {
        if (binding.activitySearchSwipeRefreshLayout.isRefreshing) {
            binding.activitySearchSwipeRefreshLayout.isRefreshing = false
        }
    }

    override fun showUser(user: User) {
    }

    override fun showPhoto(photo: Photo) {
        val intent = DetailActivity.getDetailActivityIntent(this, photo)
        startActivity(intent)
    }

    override fun refreshPhotos(list: List<Photo>) {
        if (list.isNotEmpty()) {
            binding.activitySearchSwipeRefreshLayout.isEnabled = true
        }
        multiViewAdapter.setPhotos(list)
    }

    override fun addPhotos(list: List<Photo>) {
        multiViewAdapter.addPhotos(list)
    }

    override fun showError(s: String) {
        showErrorSnackbar(binding.parent, s)
    }

    override fun onSearchStateChanged(enabled: Boolean) {
        Timber.i("Search " + if (enabled) "enabled" else "disabled")
    }

    override fun onSearchConfirmed(text: CharSequence) {
        query = text.toString()
        searchPresenter.searchPhotos(text.toString(), page, limit)
    }

    override fun onButtonClicked(buttonCode: Int) {
        when (buttonCode) {
            MaterialSearchBar.BUTTON_NAVIGATION -> finish()
        }
    }

    override fun onItemClick(baseModel: BaseModel) {
        searchPresenter.openPhoto(baseModel as Photo)
    }

    override fun onUserClick(user: User) {
        searchPresenter.openUser(user)
    }

    override fun onRefresh() {
        page = 1
        searchPresenter.searchPhotos(query, page, limit)
    }

    companion object {
        private const val SEARCH = "search"

        fun getSearchIntent(context: Context): Intent = Intent(context, SearchActivity::class.java)
    }
}