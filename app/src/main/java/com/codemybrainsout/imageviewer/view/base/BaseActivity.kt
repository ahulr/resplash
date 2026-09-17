package com.codemybrainsout.imageviewer.view.base

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

import com.codemybrainsout.imageviewer.R
import com.google.android.material.snackbar.Snackbar

import io.github.inflationx.viewpump.ViewPumpContextWrapper

/**
 * Created by ahulr on 06-06-2017.
 */
abstract class BaseActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(ViewPumpContextWrapper.wrap(newBase))
    }

    protected fun showErrorSnackbar(view: View, strId: Int) {
        val snackbar = Snackbar.make(view, strId, Snackbar.LENGTH_LONG)
        val snackbarView = snackbar.view
        snackbarView.setBackgroundColor(ContextCompat.getColor(this, R.color.cardBackground))
        val tv = snackbarView.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
        tv.setTextColor(ContextCompat.getColor(this, R.color.white))
        snackbar.show()
    }

    protected fun showErrorSnackbar(view: View, str: String) {
        val s = resolveError(str)
        val snackbar = Snackbar.make(view, s, Snackbar.LENGTH_INDEFINITE)
        val snackbarView = snackbar.view
        snackbarView.setBackgroundColor(ContextCompat.getColor(this, R.color.cardBackground))
        val tv = snackbarView.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
        tv.setTextColor(ContextCompat.getColor(this, R.color.white))
        snackbar.setAction("OK") { snackbar.dismiss() }
        snackbar.show()
    }

    private fun resolveError(str: String): String = when {
        str.contains("HTTP 403 ") -> "API Limit Exhausted."
        str.contains("Unable to resolve host") -> "No Internet Connection."
        else -> str
    }

    fun addProgressLayout(context: Context, parent: ViewGroup) {
        val vi = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val v = vi.inflate(R.layout.view_progress, null)
        parent.addView(v, parent.childCount, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    }

    fun retryClicked() {
    }

    fun removeProgressLayout(parent: ViewGroup) {
        parent.findViewById<View?>(R.id.view_progress)?.let { parent.removeView(it) }
    }

    protected fun <T> Flow<T>.collectWhenStarted(block: (T) -> Unit) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                collect { block(it) }
            }
        }
    }

    abstract fun setToolbar()
}