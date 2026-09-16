package com.codemybrainsout.imageviewer.view.base;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.codemybrainsout.imageviewer.R;
import com.google.android.material.snackbar.Snackbar;

/**
 * Created by ahulr on 07-06-2017.
 */

public abstract class BaseFragment extends Fragment {

    protected void showErrorSnackbar(View view, int strId) {
        Snackbar snackbar = Snackbar.make(view, strId, Snackbar.LENGTH_SHORT);
        View snackbarView = snackbar.getView();
        snackbarView.setBackgroundColor(ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
        TextView tv = (TextView) snackbarView.findViewById(com.google.android.material.R.id.snackbar_text);
        tv.setTextColor(ContextCompat.getColor(getContext(), R.color.textColorLight));
        snackbar.show();
    }

}