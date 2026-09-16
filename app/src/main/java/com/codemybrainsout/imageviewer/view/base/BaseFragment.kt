package com.codemybrainsout.imageviewer.view.base

import android.view.View
import android.widget.TextView

import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

import com.codemybrainsout.imageviewer.R
import com.google.android.material.snackbar.Snackbar

/**
 * Created by ahulr on 07-06-2017.
 */
abstract class BaseFragment : Fragment() {

    protected fun showErrorSnackbar(view: View, strId: Int) {
        val snackbar = Snackbar.make(view, strId, Snackbar.LENGTH_SHORT)
        val snackbarView = snackbar.view
        snackbarView.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.colorPrimaryDark))
        val tv = snackbarView.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.textColorLight))
        snackbar.show()
    }
}