package com.codemybrainsout.imageviewer.viewmodel;

import android.content.Context;
import android.content.Intent;
import androidx.databinding.BaseObservable;
import androidx.databinding.BindingAdapter;
import android.graphics.Color;
import androidx.core.content.ContextCompat;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.codemybrainsout.imageviewer.R;
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener;
import com.codemybrainsout.imageviewer.model.Collection;
import com.codemybrainsout.imageviewer.model.Photo;
import com.codemybrainsout.imageviewer.view.user.UserActivity;

/**
 *
 * Viewmodel required for binding collection data to item_collection.xml
 *
 * Created by ahulr on 08-06-2017.
 */

public class CollectionViewModel extends BaseObservable {

    private Context context;
    public Collection collection;
    private RecyclerViewItemClickListener recyclerViewItemClickListener;

    public CollectionViewModel(Context context, Collection collection) {
        this.context = context;
        this.collection = collection;
    }

    public void setRecyclerViewItemClickListener(RecyclerViewItemClickListener recyclerViewItemClickListener) {
        this.recyclerViewItemClickListener = recyclerViewItemClickListener;
    }

    public int getColor() {
        if (collection.getCoverPhoto() == null || TextUtils.isEmpty(collection.getCoverPhoto().getColor())) {
            return ContextCompat.getColor(context, R.color.grey);
        }
        return Color.parseColor(collection.getCoverPhoto().getColor());
    }

    public String getUser() {
        if (collection.getUser() == null) {
            return "";
        }
        return TextUtils.isEmpty(collection.getUser().getName()) ? "" : collection.getUser().getName();
    }

    public String getUsername() {
        if (collection.getUser() == null) {
            return "";
        }
        return TextUtils.isEmpty(collection.getUser().getUsername()) ? "" : "@" + collection.getUser().getUsername();
    }

    public String getTitle() {
        return TextUtils.isEmpty(collection.getTitle()) ? "" : collection.getTitle();
    }

    public String getDescription() {
        return TextUtils.isEmpty(collection.getDescription()) ? "" : collection.getDescription();
    }

    public String getImageUrl() {
        if (collection.getCoverPhoto() == null || collection.getCoverPhoto().getUrls() == null) {
            return "";
        }
        return TextUtils.isEmpty(collection.getCoverPhoto().getUrls().getRegular()) ? "" : collection.getCoverPhoto().getUrls().getRegular();
    }

    @BindingAdapter(value = {"imageUrl", "color"}, requireAll = false)
    public static void loadImage(ImageView view, String imageUrl, int color) {

        view.setBackgroundColor(color);
        if (!TextUtils.isEmpty(imageUrl)) {
            Glide.with(view.getContext())
                    .load(imageUrl)
                    //.placeholder(Color.parseColor(color))
                    .into(view);
        }
    }

    public String getUserImageUrl() {
        if (collection.getUser() == null || collection.getUser().getProfileImage() == null) {
            return "";
        }
        return TextUtils.isEmpty(collection.getUser().getProfileImage().getMedium()) ? "" : collection.getUser().getProfileImage().getMedium();
    }

    @BindingAdapter("userImageUrl")
    public static void loadUserImage(ImageView view, String userImageUrl) {
        if (!TextUtils.isEmpty(userImageUrl)) {
            Glide.with(view.getContext())
                    .load(userImageUrl)
                    .into(view);
        }
    }

    public View.OnClickListener onClickCollection() {
        return new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (recyclerViewItemClickListener != null) {
                    recyclerViewItemClickListener.onItemClick(collection);
                }
            }
        };
    }

    public View.OnClickListener onClickUser() {
        return new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (recyclerViewItemClickListener != null) {
                    recyclerViewItemClickListener.onUserClick(collection.getUser());
                }
            }
        };
    }
}
