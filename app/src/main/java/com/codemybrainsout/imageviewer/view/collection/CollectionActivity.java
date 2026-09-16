package com.codemybrainsout.imageviewer.view.collection;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.appcompat.app.ActionBar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.widget.Toolbar;

import com.codemybrainsout.imageviewer.R;
import com.codemybrainsout.imageviewer.api.CollectionService;
import com.codemybrainsout.imageviewer.databinding.ActivityCollectionBinding;
import com.codemybrainsout.imageviewer.listener.EndlessRecyclerViewScrollListener;
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener;
import com.codemybrainsout.imageviewer.model.BaseModel;
import com.codemybrainsout.imageviewer.model.Collection;
import com.codemybrainsout.imageviewer.model.User;
import com.codemybrainsout.imageviewer.view.base.BaseActivity;
import com.codemybrainsout.imageviewer.view.single.SingleCollectionActivity;
import com.codemybrainsout.imageviewer.view.user.UserActivity;

import java.util.List;

import javax.inject.Inject;

import timber.log.Timber;

public class CollectionActivity extends BaseActivity implements CollectionContract.View, RecyclerViewItemClickListener, SwipeRefreshLayout.OnRefreshListener {

    private ActivityCollectionBinding binding;

    @Inject
    public CollectionAdapter collectionAdapter;

    @Inject
    public CollectionPresenter collectionPresenter;

    private int page = 1, limit = 20;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCollectionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setToolbar();

        CollectionComponent collectionComponent = DaggerCollectionComponent.builder()
                .appComponent(getAppComponent())
                .collectionModule(new CollectionModule(this)).build();
        collectionComponent.inject(this);

        collectionAdapter.setRecyclerViewItemClickListener(this);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        binding.activityCollectionRV.setLayoutManager(linearLayoutManager);
        binding.activityCollectionRV.setAdapter(collectionAdapter);
        binding.activityCollectionSwipeRefreshLayout.setOnRefreshListener(this);
        binding.activityCollectionRV.addOnScrollListener(new EndlessRecyclerViewScrollListener(linearLayoutManager) {
            @Override
            public void onLoadMore(int page, int totalItemsCount, RecyclerView view) {
                collectionPresenter.loadMoreCollections(page, limit);
            }
        });

        collectionPresenter.loadCollections(page, limit);
    }

    @Override
    public void showLoading() {
        binding.activityCollectionSwipeRefreshLayout.setRefreshing(true);
    }

    @Override
    public void hideLoading() {
        if (binding.activityCollectionSwipeRefreshLayout.isRefreshing()) {
            binding.activityCollectionSwipeRefreshLayout.setRefreshing(false);
        }
    }

    @Override
    public void showUser(User user) {
        Intent intent = UserActivity.getUserActivityIntent(this, user);
        startActivity(intent);
    }

    @Override
    public void showCollection(Collection collection) {
        Intent intent = SingleCollectionActivity.getSingleCollectionIntent(this, collection);
        startActivity(intent);
    }

    @Override
    public void refreshCollections(List<Collection> list) {
        collectionAdapter.setCollections(list);
    }

    @Override
    public void addCollections(List<Collection> list) {
        collectionAdapter.addCollections(list);
    }

    @Override
    public void showError(String s) {
        showErrorSnackbar(binding.parent, s);
    }

    public static Intent getCollectionActivityIntent(Context context) {
        Intent intent = new Intent(context, CollectionActivity.class);
        return intent;
    }

    @Override
    public void setToolbar() {
        setSupportActionBar(binding.activityCollectionToolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(getString(R.string.title_collection));
            actionBar.setDisplayShowTitleEnabled(true);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onItemClick(BaseModel baseModel) {
        collectionPresenter.openCollection((Collection) baseModel);
    }

    @Override
    public void onUserClick(User user) {
        collectionPresenter.openUser(user);
    }

    @Override
    public void onRefresh() {
        page = 1;
        collectionPresenter.loadCollections(page, limit);
    }
}