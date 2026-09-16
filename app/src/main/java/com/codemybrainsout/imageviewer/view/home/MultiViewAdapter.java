package com.codemybrainsout.imageviewer.view.home;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.bumptech.glide.Glide;
import com.codemybrainsout.imageviewer.R;
import com.codemybrainsout.imageviewer.custom.SquareImageView;
import com.codemybrainsout.imageviewer.databinding.ItemCollectionMinimalBinding;
import com.codemybrainsout.imageviewer.databinding.ItemFooterBinding;
import com.codemybrainsout.imageviewer.databinding.ItemPhotoMinimalBinding;
import com.codemybrainsout.imageviewer.listener.FooterItemClickListener;
import com.codemybrainsout.imageviewer.model.BaseModel;
import com.codemybrainsout.imageviewer.model.Collection;
import com.codemybrainsout.imageviewer.model.Footer;
import com.codemybrainsout.imageviewer.model.Photo;
import com.codemybrainsout.imageviewer.listener.RecyclerViewItemClickListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by ahulr on 10-06-2017.
 */

public class MultiViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private Context context;
    private final int VIEW_TYPE_PHOTO = 100;
    private final int VIEW_TYPE_COLLECTION = 101;
    private final int VIEW_TYPE_FOOTER = 102;
    List<BaseModel> itemList = new ArrayList<>();

    private RecyclerViewItemClickListener recyclerViewItemClickListener;
    private FooterItemClickListener footerItemClickListener;

    public MultiViewAdapter(Context context) {
        this.context = context;
    }

    @Override
    public int getItemViewType(int position) {

        if (itemList.get(position) instanceof Photo) {
            return VIEW_TYPE_PHOTO;
        } else if (itemList.get(position) instanceof Collection) {
            return VIEW_TYPE_COLLECTION;
        } else if (itemList.get(position) instanceof Footer) {
            return VIEW_TYPE_FOOTER;
        } else {
            return VIEW_TYPE_PHOTO;
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        switch (viewType) {
            case VIEW_TYPE_PHOTO:
                viewHolder = new PhotoViewHolder(ItemPhotoMinimalBinding.inflate(inflater, parent, false));
                break;

            case VIEW_TYPE_COLLECTION:
                viewHolder = new CollectionViewHolder(ItemCollectionMinimalBinding.inflate(inflater, parent, false));
                break;

            case VIEW_TYPE_FOOTER:
                viewHolder = new FooterViewHolder(ItemFooterBinding.inflate(inflater, parent, false));
                StaggeredGridLayoutManager.LayoutParams layoutParams = (StaggeredGridLayoutManager.LayoutParams) viewHolder.itemView.getLayoutParams();
                layoutParams.setFullSpan(true);
                break;
        }
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {

        switch (holder.getItemViewType()) {
            case VIEW_TYPE_PHOTO:
                setPhoto((PhotoViewHolder) holder, position);
                break;

            case VIEW_TYPE_COLLECTION:
                setCollection((CollectionViewHolder) holder, position);
                break;

            case VIEW_TYPE_FOOTER:
                setFooter((FooterViewHolder) holder, position);
                break;
        }
    }

    private void setFooter(FooterViewHolder holder, int position) {

        Footer footer = (Footer) itemList.get(position);
        if (footer.getType() == Footer.Type.Collection) {
            holder.itemFooterTV.setText(context.getString(R.string.browse_all_collections));
        } else {
            holder.itemFooterTV.setText(context.getString(R.string.browse_all_photos));
        }

    }

    private void setCollection(CollectionViewHolder holder, int position) {
        Collection collection = (Collection) itemList.get(position);
        if (collection.getCoverPhoto() != null && !android.text.TextUtils.isEmpty(collection.getCoverPhoto().getColor())) {
            holder.itemCollectionalMinimalIV.setBackgroundColor(Color.parseColor(collection.getCoverPhoto().getColor()));
        } else {
            holder.itemCollectionalMinimalIV.setBackgroundColor(Color.GRAY);
        }
        if (collection.getCoverPhoto() != null && collection.getCoverPhoto().getUrls() != null) {
            Glide.with(context)
                    .load(collection.getCoverPhoto().getUrls().getSmall())
                    .into(holder.itemCollectionalMinimalIV);
        }
    }

    private void setPhoto(PhotoViewHolder holder, int position) {

        Photo photo = (Photo) itemList.get(position);
        holder.itemPhotoMinimalIV.setBackgroundColor(Color.parseColor(photo.getColor()));
        Glide.with(context)
                .load(photo.getUrls().getSmall())
                .into(holder.itemPhotoMinimalIV);
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public void setFooter(Footer.Type type) {
        Footer footer = new Footer();
        footer.setType(type);
        itemList.add(footer);
        notifyItemInserted(itemList.size() - 1);
    }

    public void addItem(BaseModel baseModel) {
        if (!itemList.contains(baseModel)) {
            itemList.add(baseModel);
            notifyItemInserted(itemList.size() - 1);
        } else {
            itemList.set(itemList.indexOf(baseModel), baseModel);
            notifyItemChanged(itemList.indexOf(baseModel));
        }
    }

    public void setFooterItemClickListener(FooterItemClickListener footerItemClickListener) {
        this.footerItemClickListener = footerItemClickListener;
    }

    public void setPhotos(List<Photo> list) {
        itemList.clear();
        notifyDataSetChanged();
        addPhotos(list);
    }

    public void addPhotos(List<Photo> list) {
        for (int i = 0; i < list.size(); i++) {
            addItem(list.get(i));
        }
    }

    public void addCollections(List<Collection> list) {
        for (int i = 0; i < list.size(); i++) {
            addItem(list.get(i));
        }
    }

    public class PhotoViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        SquareImageView itemPhotoMinimalIV;

        public PhotoViewHolder(ItemPhotoMinimalBinding binding) {
            super(binding.getRoot());
            this.itemPhotoMinimalIV = binding.itemPhotoMinimalIV;
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {

            if (recyclerViewItemClickListener != null) {
                recyclerViewItemClickListener.onItemClick((Photo) itemList.get(getAdapterPosition()));
            }
        }
    }

    public class CollectionViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        SquareImageView itemCollectionalMinimalIV;

        public CollectionViewHolder(ItemCollectionMinimalBinding binding) {
            super(binding.getRoot());
            this.itemCollectionalMinimalIV = binding.itemCollectionMinimalIV;
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            if (recyclerViewItemClickListener != null) {
                recyclerViewItemClickListener.onItemClick((Collection) itemList.get(getAdapterPosition()));
            }
        }
    }

    public class FooterViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        public TextView itemFooterTV;

        public FooterViewHolder(ItemFooterBinding binding) {
            super(binding.getRoot());
            this.itemFooterTV = binding.itemFooterTV;
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            if (footerItemClickListener != null) {
                footerItemClickListener.onFooterClick((Footer) itemList.get(getAdapterPosition()));
            }
        }
    }

    public void setRecyclerViewItemClickListener(RecyclerViewItemClickListener recyclerViewItemClickListener) {
        this.recyclerViewItemClickListener = recyclerViewItemClickListener;
    }

}