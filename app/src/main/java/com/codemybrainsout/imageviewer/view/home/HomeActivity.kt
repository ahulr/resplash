package com.codemybrainsout.imageviewer.view.home

import android.os.Bundle

import androidx.recyclerview.widget.StaggeredGridLayoutManager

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

import javax.inject.Inject

class HomeActivity : BaseActivity(), HomeContract.View, RecyclerViewItemClickListener, FooterItemClickListener {

    private lateinit var binding: ActivityHomeBinding

    @Inject
    lateinit var multiViewAdapter: MultiViewAdapter

    @Inject
    lateinit var homePresenter: HomePresenter

    private val limit = 6
    private val orderBy = "latest"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val homeComponent = DaggerHomeComponent.builder()
            .appComponent(appComponent)
            .homeModule(HomeModule(this))
            .build()
        homeComponent.inject(this)

        multiViewAdapter.recyclerViewItemClickListener = this
        multiViewAdapter.footerItemClickListener = this

        binding.activityHomeRV.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.activityHomeRV.adapter = multiViewAdapter

        binding.activityHomeSearchCV.setOnClickListener { openSearch() }

        homePresenter.loadPhotos(limit, orderBy)
    }

    override fun showLoading() {
        addProgressLayout(this, binding.parent)
    }

    override fun hideLoading() {
        removeProgressLayout(binding.parent)
    }

    override fun setPhotos(list: List<Photo>) {
        homePresenter.loadCollections(limit)
        multiViewAdapter.addPhotos(list)
        multiViewAdapter.setFooter(Footer.Type.Photo)
    }

    override fun setCollections(list: List<Collection>) {
        multiViewAdapter.addCollections(list)
        multiViewAdapter.setFooter(Footer.Type.Collection)
    }

    override fun openAllCollections() {
        val intent = CollectionActivity.getCollectionActivityIntent(this)
        startActivity(intent)
    }

    override fun openAllPhotos() {
        val intent = PhotoActivity.getPhotoActivityIntent(this)
        startActivity(intent)
    }

    override fun showError(s: String) {
        showErrorSnackbar(binding.parent, s)
    }

    override fun showPhoto(photo: Photo) {
        val intent = DetailActivity.getDetailActivityIntent(this, photo)
        startActivity(intent)
    }

    override fun showCollection(collection: Collection) {
        val intent = SingleCollectionActivity.getSingleCollectionIntent(this, collection)
        startActivity(intent)
    }

    override fun onFooterClick(footer: Footer) {
        when (footer.type) {
            Footer.Type.Collection -> homePresenter.viewAllCollections()
            else -> homePresenter.viewAllPhotos()
        }
    }

    override fun onItemClick(baseModel: BaseModel) {
        when (baseModel) {
            is Photo -> homePresenter.openPhoto(baseModel)
            is Collection -> homePresenter.openCollection(baseModel)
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