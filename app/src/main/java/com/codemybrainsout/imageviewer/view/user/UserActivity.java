package com.codemybrainsout.imageviewer.view.user;

import android.animation.Animator;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.ViewAnimationUtils;
import android.view.animation.AccelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.codemybrainsout.imageviewer.R;
import com.codemybrainsout.imageviewer.api.UserService;
import com.codemybrainsout.imageviewer.custom.CircleImageView;
import com.codemybrainsout.imageviewer.databinding.ActivityUserBinding;
import com.codemybrainsout.imageviewer.listener.EndlessRecyclerViewScrollListener;
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener;
import com.codemybrainsout.imageviewer.model.BaseModel;
import com.codemybrainsout.imageviewer.model.Photo;
import com.codemybrainsout.imageviewer.model.User;
import com.codemybrainsout.imageviewer.transformation.BlurTransformation;
import com.codemybrainsout.imageviewer.view.base.BaseActivity;
import com.codemybrainsout.imageviewer.view.detail.DetailActivity;
import com.codemybrainsout.imageviewer.view.home.MultiViewAdapter;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;

import java.util.List;

import javax.inject.Inject;

public class UserActivity extends BaseActivity implements UserContract.View, RecyclerViewItemClickListener {

    private static final String EXTRA_USER = "extra_user";

    private ActivityUserBinding binding;

    @Inject
    public MultiViewAdapter multiViewAdapter;

    @Inject
    public UserPresenter userPresenter;
    private int page = 1, limit = 20;
    private String username;

    public static Intent getUserActivityIntent(Context context, User user) {
        Intent intent = new Intent(context, UserActivity.class);
        intent.putExtra(EXTRA_USER, user);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUserBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setToolbar();

        UserComponent userComponent = DaggerUserComponent.builder()
                .appComponent(getAppComponent())
                .userModule(new UserModule(this))
                .build();
        userComponent.inject(this);

        multiViewAdapter.setRecyclerViewItemClickListener(this);
        StaggeredGridLayoutManager staggeredGridLayoutManager = new StaggeredGridLayoutManager(2, 1);
        binding.activityUserPhotosRV.setLayoutManager(staggeredGridLayoutManager);
        binding.activityUserPhotosRV.setAdapter(multiViewAdapter);
        binding.activityUserPhotosRV.addOnScrollListener(new EndlessRecyclerViewScrollListener(staggeredGridLayoutManager) {
            @Override
            public void onLoadMore(int page, int totalItemsCount, RecyclerView view) {
                userPresenter.loadMorePhotos(username, page, limit);
            }
        });

        if (getIntent().hasExtra(EXTRA_USER)) {
            User user = (User) getIntent().getSerializableExtra(EXTRA_USER);
            username = user.getUsername();
            userPresenter.loadUser(username);
        }
    }

    private void beginEnterTransition() {
        binding.activityUserBackgroundIV.post(new Runnable() {
            @Override
            public void run() {

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    final Animator circularReveal = ViewAnimationUtils.createCircularReveal(binding.activityUserBackgroundIV, binding.activityUserBackgroundIV.getWidth() / 2, 0, 0, binding.activityUserBackgroundIV.getWidth());
                    circularReveal.setInterpolator(new AccelerateInterpolator(1.5f));
                    circularReveal.setDuration(500);
                    circularReveal.start();
                }

            }
        });
    }

    @Override
    public void showLoading() {
        addProgressLayout(this, binding.parent);
    }

    @Override
    public void hideLoading() {
        removeProgressLayout(binding.parent);
    }

    @Override
    public void showUser(User user) {

        if (!TextUtils.isEmpty(user.getProfileImage().getLarge())) {
            Glide.with(this)
                    .load(user.getProfileImage().getLarge())
                    .into(binding.activityUserProfileIV);
        }

        if (!TextUtils.isEmpty(user.getProfileImage().getLarge())) {
            Glide.with(this)
                    .load(user.getProfileImage().getLarge())
                    .transform(new BlurTransformation(this, 15))
                    .into(binding.activityUserBackgroundIV);
        }

        beginEnterTransition();

        binding.activityUserCollapsingToolbar.setTitleEnabled(true);
        binding.activityUserCollapsingToolbar.setExpandedTitleColor(Color.TRANSPARENT);
        binding.activityUserCollapsingToolbar.setCollapsedTitleTextColor(Color.WHITE);
        binding.activityUserCollapsingToolbar.setTitle(TextUtils.isEmpty(user.getName()) ? "" : user.getName());

        binding.activityUserNameTV.setText(TextUtils.isEmpty(user.getName()) ? "" : user.getName());
        binding.activityUserBioTV.setText(TextUtils.isEmpty(user.getBio()) ? "" : user.getBio());
        binding.activityUsersFollowersTV.setText(user.getFollowersCount() + " Followers");
        binding.activityUsersFollowingTV.setText(user.getFollowingCount() + " Following");

        userPresenter.loadPhotos(user.getUsername(), page, limit);
    }

    @Override
    public void refreshPhotos(List<Photo> list) {
        multiViewAdapter.setPhotos(list);
    }

    @Override
    public void addPhotos(List<Photo> list) {
        multiViewAdapter.addPhotos(list);
    }

    @Override
    public void showPhotoDetails(Photo photo) {
        Intent intent = DetailActivity.getDetailActivityIntent(this, photo);
        startActivity(intent);
    }

    @Override
    public void showError(String s) {
        showErrorSnackbar(binding.parent, s);
    }

    @Override
    public void onItemClick(BaseModel baseModel) {
        userPresenter.openPhotoDetails((Photo) baseModel);
    }

    @Override
    public void onUserClick(User user) {

    }

    @Override
    public void setToolbar() {

        setSupportActionBar(binding.activityUserToolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowTitleEnabled(false);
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

}