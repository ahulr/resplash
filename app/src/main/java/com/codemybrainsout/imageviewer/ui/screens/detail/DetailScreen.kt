package com.codemybrainsout.imageviewer.ui.screens.detail

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.localbroadcastmanager.content.LocalBroadcastManager

import coil3.compose.AsyncImage

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.custom.ExifDialog
import com.codemybrainsout.imageviewer.model.Exif
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.ProfileImage
import com.codemybrainsout.imageviewer.model.Urls
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.service.FileDownloadService
import com.codemybrainsout.imageviewer.ui.components.ResplashSnackbarHost
import com.codemybrainsout.imageviewer.ui.components.showError
import com.codemybrainsout.imageviewer.ui.components.showMessage
import com.codemybrainsout.imageviewer.ui.components.ZoomableImage
import com.codemybrainsout.imageviewer.ui.theme.ColorWhite
import com.codemybrainsout.imageviewer.ui.theme.ResplashTheme
import com.codemybrainsout.imageviewer.ui.theme.TransparentBlack
import com.codemybrainsout.imageviewer.ui.theme.WindowBackground
import com.codemybrainsout.imageviewer.utility.Extra
import com.codemybrainsout.imageviewer.viewmodel.DetailViewModel

import io.github.inflationx.viewpump.ViewPumpContextWrapper

import kotlinx.coroutines.launch

@Composable
fun DetailScreen(
    onBackClick: () -> Unit,
    onUserClick: (User) -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val photo by viewModel.photo.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val permissionRationale = stringResource(R.string.permission_rationale)
    val wallpaperSuccessMessage = stringResource(R.string.wallpaper_success)
    val downloadSuccessMessage = stringResource(R.string.download_success)
    val genericErrorMessage = stringResource(R.string.error)
    val permissions = remember {
        arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
    }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.all { it }) {
            pendingAction?.invoke()
        } else {
            val activity = context as? Activity
            val permanentlyDenied = activity != null && grants.any { (permission, granted) ->
                !granted && !activity.shouldShowRequestPermissionRationale(permission)
            }
            if (permanentlyDenied) {
                showPermissionDialog = true
            } else {
                scope.launch { snackbarHostState.showMessage(permissionRationale) }
            }
        }
    }

    fun withStoragePermissions(action: () -> Unit) {
        val granted = permissions.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
        if (granted) {
            action()
        } else {
            pendingAction = action
            permissionLauncher.launch(permissions)
        }
    }

    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context, intent: Intent) {
                val success = intent.getBooleanExtra(Extra.SUCCESS, false)
                val wallpaper = intent.getBooleanExtra(Extra.WALLPAPER, false)
                scope.launch {
                    when {
                        success && wallpaper -> snackbarHostState.showMessage(wallpaperSuccessMessage)
                        success -> snackbarHostState.showMessage(downloadSuccessMessage)
                        else -> snackbarHostState.showMessage(genericErrorMessage)
                    }
                }
            }
        }
        LocalBroadcastManager.getInstance(context).registerReceiver(
            receiver,
            IntentFilter(FileDownloadService.ACTION_DOWNLOAD_COMPLETE)
        )
        onDispose {
            LocalBroadcastManager.getInstance(context).unregisterReceiver(receiver)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.error.collect { snackbarHostState.showError(it) }
        }
    }

    DetailContent(
        photo = photo,
        loading = loading,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onUserClick = onUserClick,
        onWallpaperClick = {
            withStoragePermissions {
                photo?.urls?.full?.takeIf { it.isNotEmpty() }?.let(viewModel::setAsWallpaper)
            }
        },
        onDownloadClick = {
            withStoragePermissions {
                photo?.urls?.full?.takeIf { it.isNotEmpty() }?.let(viewModel::downloadPhoto)
            }
        },
        onInfoClick = { currentPhoto ->
            currentPhoto.exif?.let { exif ->
                currentPhoto.downloads?.let { exif.downloads = it }
                currentPhoto.likes?.let { exif.likes = it }
                ExifDialog(ViewPumpContextWrapper.wrap(context), exif).show()
            }
        }
    )

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            text = { Text(text = permissionRationale) },
            confirmButton = {
                TextButton(onClick = {
                    showPermissionDialog = false
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                    )
                }) {
                    Text(text = stringResource(android.R.string.ok))
                }
            }
        )
    }
}

@Composable
private fun DetailContent(
    photo: Photo?,
    loading: Boolean,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onUserClick: (User) -> Unit,
    onWallpaperClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onInfoClick: (Photo) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(WindowBackground)) {
        photo?.urls?.regular?.takeIf { it.isNotEmpty() }?.let { url ->
            ZoomableImage(
                model = url,
                placeholderColor = Color((photo?.color ?: "#000000").toColorInt()),
                modifier = Modifier.fillMaxSize()
            )
        }
        DetailTopBar(
            onBackClick = onBackClick,
            onWallpaperClick = onWallpaperClick,
            onDownloadClick = onDownloadClick
        )
        DetailBottomBar(
            photo = photo,
            onUserClick = onUserClick,
            onInfoClick = onInfoClick
        )
        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ColorWhite)
            }
        }
        ResplashSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun DetailTopBar(
    onBackClick: () -> Unit,
    onWallpaperClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(TransparentBlack),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = null,
                tint = ColorWhite
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier.clickable(onClick = onWallpaperClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.set_wallpaper),
                color = ColorWhite,
                modifier = Modifier.padding(start = 10.dp)
            )
            Icon(
                painter = painterResource(R.drawable.ic_wallpaper),
                contentDescription = null,
                modifier = Modifier
                    .padding(start = 10.dp, end = 10.dp)
                    .size(20.dp)
            )
        }
        Row(
            modifier = Modifier.clickable(onClick = onDownloadClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_download),
                contentDescription = null,
                modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .size(20.dp)
            )
        }
    }
}

@Composable
private fun DetailBottomBar(
    photo: Photo?,
    onUserClick: (User) -> Unit,
    onInfoClick: (Photo) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(TransparentBlack),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clickable { photo?.user?.let(onUserClick) }
                .padding(10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape)) {
                val avatarUrl = photo?.user?.profileImage?.medium
                if (!avatarUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Text(
                text = photo?.user?.name.orEmpty(),
                color = ColorWhite,
                modifier = Modifier.padding(start = 10.dp, end = 10.dp)
            )
        }
        photo?.let { currentPhoto ->
            IconButton(onClick = { onInfoClick(currentPhoto) }) {
                Icon(
                    painter = painterResource(R.drawable.ic_info),
                    contentDescription = null,
                    tint = ColorWhite,
                    modifier = Modifier.size(25.dp)
                )
            }
        }
    }
}

private val previewUser = User(
    id = "preview-user-id",
    username = "codemybrainsout",
    name = "Rahul Juneja",
    profileImage = ProfileImage(medium = "https://images.unsplash.com/preview-profile.jpg")
)

private val previewPhoto = Photo(
    id = "preview-photo-id",
    color = "#22CC88",
    downloads = 1240,
    likes = 356,
    exif = Exif(
        make = "Canon",
        model = "Canon EOS R5",
        exposureTime = "1/2000",
        aperture = "2.8",
        focalLength = "85",
        iso = 400
    ),
    urls = Urls(
        regular = "https://images.unsplash.com/preview-photo-regular",
        full = "https://images.unsplash.com/preview-photo-full"
    ),
    user = previewUser
)

@Preview(showBackground = true)
@Composable
private fun DetailScreenLoadedPreview() {
    ResplashTheme {
        DetailContent(
            photo = previewPhoto,
            loading = false,
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onUserClick = {},
            onWallpaperClick = {},
            onDownloadClick = {},
            onInfoClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailScreenLoadingPreview() {
    ResplashTheme {
        DetailContent(
            photo = null,
            loading = true,
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onUserClick = {},
            onWallpaperClick = {},
            onDownloadClick = {},
            onInfoClick = {}
        )
    }
}