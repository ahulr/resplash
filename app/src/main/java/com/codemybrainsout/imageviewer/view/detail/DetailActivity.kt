package com.codemybrainsout.imageviewer.view.detail

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.View

import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle

import kotlinx.coroutines.launch
import androidx.localbroadcastmanager.content.LocalBroadcastManager

import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.custom.ExifDialog
import com.codemybrainsout.imageviewer.databinding.ActivityDetailBinding
import com.codemybrainsout.imageviewer.model.Exif
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.service.FileDownloadService
import com.codemybrainsout.imageviewer.utility.Extra
import com.codemybrainsout.imageviewer.view.base.BaseActivity
import com.codemybrainsout.imageviewer.view.user.UserActivity
import com.codemybrainsout.imageviewer.viewmodel.DetailEvent
import com.codemybrainsout.imageviewer.viewmodel.DetailViewModel

import pub.devrel.easypermissions.AppSettingsDialog
import pub.devrel.easypermissions.EasyPermissions

@AndroidEntryPoint
class DetailActivity : BaseActivity(), EasyPermissions.PermissionCallbacks {

    private lateinit var binding: ActivityDetailBinding

    private val detailViewModel: DetailViewModel by viewModels()

    private val PERMISSIONS = 100
    private val per = arrayOf(
        android.Manifest.permission.READ_EXTERNAL_STORAGE,
        android.Manifest.permission.WRITE_EXTERNAL_STORAGE
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setToolbar()

        binding.activityDetailSetWallpaper.setOnClickListener { setAsWallpaper() }
        binding.activityDetailDownload.setOnClickListener { downloadImage() }
        binding.activityDetailInfoLL.setOnClickListener { openInfo() }

        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    detailViewModel.loading.collect { loading ->
                        if (loading) showLoading() else hideLoading()
                    }
                }
                launch {
                    detailViewModel.photo.collect { photo ->
                        photo?.let { showPhoto(it) }
                    }
                }
                launch {
                    detailViewModel.error.collect { error ->
                        showErrorSnackbar(binding.parent, error)
                    }
                }
                launch {
                    detailViewModel.events.collect { event ->
                        when (event) {
                            is DetailEvent.OpenUser ->
                                startActivity(UserActivity.getUserActivityIntent(this@DetailActivity, event.user))
                        }
                    }
                }
            }
        }
    }

    private fun showLoading() {
        addProgressLayout(this, binding.parent)
    }

    private fun hideLoading() {
        removeProgressLayout(binding.parent)
    }

    private fun showPhoto(photo: Photo) {
        val user = photo.user

        val profileImage = user?.profileImage?.medium
        if (!profileImage.isNullOrEmpty()) {
            Glide.with(this)
                .load(profileImage)
                .into(binding.activityDetailUserIV)
        }

        binding.activityDetailUserTV.text = user?.name.orEmpty()
        binding.activityDetailUserLL.setOnClickListener {
            user?.let { detailViewModel.openUserDetails(it) }
        }

        val regularUrl = photo.urls?.regular
        if (!regularUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(regularUrl)
                .placeholder(Color.parseColor(photo.color ?: "#000000"))
                .into(binding.activityDetailIVT)
        }

        binding.activityDetailInfoLL.visibility = View.VISIBLE
    }

    fun setAsWallpaper() {
        val fullUrl = detailViewModel.photo.value?.urls?.full
        if (EasyPermissions.hasPermissions(this, *per)) {
            if (!fullUrl.isNullOrEmpty()) {
                binding.activityDetailSetWallpaperIV.performClick()
                detailViewModel.setAsWallpaper(fullUrl)
            }
        } else {
            request()
        }
    }

    fun downloadImage() {
        val fullUrl = detailViewModel.photo.value?.urls?.full
        if (EasyPermissions.hasPermissions(this, *per)) {
            if (!fullUrl.isNullOrEmpty()) {
                detailViewModel.downloadPhoto(fullUrl)
            }
        } else {
            request()
        }
    }

    fun openInfo() {
        val currentPhoto = detailViewModel.photo.value ?: return
        val exif = currentPhoto.exif
        if (exif != null) {
            currentPhoto.downloads?.let { exif.downloads = it }
            currentPhoto.likes?.let { exif.likes = it }
            showExif(exif)
        }
    }

    private fun showExif(exif: Exif) {
        //show exif view
        ExifDialog(this, exif).show()
    }

    private val downloadReceiver = object : BroadcastReceiver() {

        // Called when the broadcast is received
        override fun onReceive(context: Context, intent: Intent) {
            val success = intent.getBooleanExtra(Extra.SUCCESS, false)
            val wallpaper = intent.getBooleanExtra(Extra.WALLPAPER, false)

            if (success) {
                if (wallpaper) {
                    showErrorSnackbar(binding.parent, R.string.wallpaper_success)
                } else {
                    showErrorSnackbar(binding.parent, R.string.download_success)
                }
            } else {
                showErrorSnackbar(binding.parent, R.string.error)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        //set filter to only when download is complete and register broadcast receiver
        val filter = IntentFilter(FileDownloadService.ACTION_DOWNLOAD_COMPLETE)
        LocalBroadcastManager.getInstance(this).registerReceiver(downloadReceiver, filter)
    }

    override fun onPause() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(downloadReceiver)
        super.onPause()
    }

    override fun setToolbar() {
        setSupportActionBar(binding.activityDetailToolbar)
        val actionBar = supportActionBar
        actionBar?.apply {
            setDisplayShowTitleEnabled(false)
            setDisplayHomeAsUpEnabled(true)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id = item.itemId
        if (id == android.R.id.home) {
            onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun request() {
        EasyPermissions.requestPermissions(this, getString(R.string.permission_rationale), PERMISSIONS, *per)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // Forward results to EasyPermissions
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
    }

    override fun onPermissionsGranted(requestCode: Int, perms: MutableList<String>) {
        if (!EasyPermissions.hasPermissions(this, *per)) {
            request()
        }
    }

    override fun onPermissionsDenied(requestCode: Int, perms: MutableList<String>) {
        if (EasyPermissions.somePermissionPermanentlyDenied(this, perms)) {
            AppSettingsDialog.Builder(this).build().show()
        }
    }

    companion object {
        fun getDetailActivityIntent(context: Context, photo: Photo): Intent {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra(DetailViewModel.EXTRA_PHOTO, photo)
            return intent
        }
    }
}