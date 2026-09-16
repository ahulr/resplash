package com.codemybrainsout.imageviewer.view.photo;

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
import com.codemybrainsout.imageviewer.api.PhotoService;
import com.codemybrainsout.imageviewer.databinding.ActivityPhotoBinding;
import com.codemybrainsout.imageviewer.listener.EndlessRecyclerViewScrollListener;
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener;
import com.codemybrainsout.imageviewer.model.BaseModel;
import com.codemybrainsout.imageviewer.model.Photo;
import com.codemybrainsout.imageviewer.model.User;
import com.codemybrainsout.imageviewer.view.base.BaseActivity;
import com.codemybrainsout.imageviewer.view.detail.DetailActivity;
import com.codemybrainsout.imageviewer.view.user.UserActivity;

import java.util.List;

import javax.inject.Inject;

public class PhotoActivity extends BaseActivity implements PhotoContract.View, RecyclerViewItemClickListener, SwipeRefreshLayout.OnRefreshListener {

    private ActivityPhotoBinding binding;

    @Inject
    public PhotoAdapter photoAdapter;

    @Inject
    public PhotoService photoService;

    @Inject
    public PhotoPresenter photoPresenter;

    int page = 1, limit = 20;
    String orderBy = "latest";

    public static Intent getPhotoActivityIntent(Context context) {
        Intent intent = new Intent(context, PhotoActivity.class);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPhotoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setToolbar();

        PhotoComponent photoComponent = DaggerPhotoComponent.builder()
                .appComponent(getAppComponent())
                .photoModule(new PhotoModule(this))
                .build();
        photoComponent.inject(this);

        binding.activityPhotoSwipeRefreshLayout.setOnRefreshListener(this);
        photoAdapter.setRecyclerViewItemClickListener(this);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        binding.activityPhotoRV.setLayoutManager(linearLayoutManager);
        binding.activityPhotoRV.setAdapter(photoAdapter);
        binding.activityPhotoRV.addOnScrollListener(new EndlessRecyclerViewScrollListener(linearLayoutManager) {
            @Override
            public void onLoadMore(int page, int totalItemsCount, RecyclerView view) {

                photoPresenter.loadMorePhotos(page, limit, orderBy);

            }
        });

        photoPresenter.loadPhotos(page, limit, orderBy);
    }

    @Override
    public void showLoading() {
        binding.activityPhotoSwipeRefreshLayout.setRefreshing(true);
    }

    @Override
    public void hideLoading() {
        if (binding.activityPhotoSwipeRefreshLayout.isRefreshing()) {
            binding.activityPhotoSwipeRefreshLayout.setRefreshing(false);
        }
    }

    @Override
    public void showUser(User user) {
        Intent intent = UserActivity.getUserActivityIntent(this, user);
        startActivity(intent);
    }

    @Override
    public void showPhoto(Photo photo) {
        Intent intent = DetailActivity.getDetailActivityIntent(this, photo);
        startActivity(intent);
    }

    @Override
    public void refreshPhotos(List<Photo> list) {
        photoAdapter.setPhotos(list);
    }

    @Override
    public void addPhotos(List<Photo> list) {
        photoAdapter.addPhotos(list);
    }

    @Override
    public void showError(String s) {
        showErrorSnackbar(binding.parent, s);
    }

    @Override
    public void setToolbar() {

        setSupportActionBar(binding.activityPhotoToolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(getString(R.string.title_photo));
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
        photoPresenter.openPhoto((Photo) baseModel);
    }

    @Override
    public void onUserClick(User user) {
        photoPresenter.openUser(user);
    }

    @Override
    public void onRefresh() {
        page = 1;
        photoPresenter.loadPhotos(page, limit, orderBy);
    }
}