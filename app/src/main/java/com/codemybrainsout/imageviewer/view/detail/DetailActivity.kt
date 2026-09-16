package com.codemybrainsout.imageviewer.view.detail

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.View

import androidx.core.content.IntentCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager

import com.bumptech.glide.Glide
import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.api.PhotoService
import com.codemybrainsout.imageviewer.custom.ExifDialog
import com.codemybrainsout.imageviewer.databinding.ActivityDetailBinding
import com.codemybrainsout.imageviewer.model.Exif
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.service.FileDownloadService
import com.codemybrainsout.imageviewer.utility.Extra
import com.codemybrainsout.imageviewer.view.base.BaseActivity
import com.codemybrainsout.imageviewer.view.user.UserActivity

import pub.devrel.easypermissions.AppSettingsDialog
import pub.devrel.easypermissions.EasyPermissions

import javax.inject.Inject

class DetailActivity : BaseActivity(), DetailContract.View, EasyPermissions.PermissionCallbacks {

    private lateinit var binding: ActivityDetailBinding

    private var photo: Photo? = null

    @Inject
    lateinit var photoService: PhotoService

    lateinit var mPresenter: DetailPresenter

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

        val detailComponent = DaggerDetailComponent.builder()
            .appComponent(appComponent)
            .detailModule(DetailModule(this))
            .build()
        detailComponent.inject(this)

        if (intent.hasExtra(EXTRA_PHOTO)) {
            photo = IntentCompat.getSerializableExtra(intent, EXTRA_PHOTO, Photo::class.java)
            val currentPhoto = photo ?: return
            mPresenter = DetailPresenter(photoService, this, currentPhoto)
            mPresenter.loadPhoto()
        }
    }

    override fun showLoading() {
        addProgressLayout(this, binding.parent)
    }

    override fun hideLoading() {
        removeProgressLayout(binding.parent)
    }

    override fun showPhoto(photo: Photo) {
        this.photo = photo
        val user = photo.user

        val profileImage = user?.profileImage?.medium
        if (!profileImage.isNullOrEmpty()) {
            Glide.with(this)
                .load(profileImage)
                .into(binding.activityDetailUserIV)
        }

        binding.activityDetailUserTV.text = user?.name.orEmpty()
        binding.activityDetailUserLL.setOnClickListener {
            user?.let { mPresenter.openUserDetails(it) }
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
        val currentPhoto = photo ?: return
        val fullUrl = currentPhoto.urls?.full
        if (EasyPermissions.hasPermissions(this, *per)) {
            if (!fullUrl.isNullOrEmpty()) {
                binding.activityDetailSetWallpaperIV.performClick()
                mPresenter.setAsWallpaper(this, fullUrl)
            }
        } else {
            request()
        }
    }

    fun downloadImage() {
        val currentPhoto = photo ?: return
        val fullUrl = currentPhoto.urls?.full
        if (EasyPermissions.hasPermissions(this, *per)) {
            if (!fullUrl.isNullOrEmpty()) {
                mPresenter.downloadPhoto(this, fullUrl)
            }
        } else {
            request()
        }
    }

    fun openInfo() {
        val currentPhoto = photo ?: return
        val exif = currentPhoto.exif
        if (exif != null) {
            currentPhoto.downloads?.let { exif.downloads = it }
            currentPhoto.likes?.let { exif.likes = it }
            mPresenter.showExif(exif)
        }
    }

    override fun showExif(exif: Exif) {
        //show exif view
        ExifDialog(this, exif).show()
    }

    override fun showUserDetails(user: User) {
        val intent = UserActivity.getUserActivityIntent(this, user)
        startActivity(intent)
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

    override fun showError(s: String) {
        showErrorSnackbar(binding.parent, s)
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
        private const val EXTRA_PHOTO = "photo_extra"

        fun getDetailActivityIntent(context: Context, photo: Photo): Intent {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra(EXTRA_PHOTO, photo)
            return intent
        }
    }
}