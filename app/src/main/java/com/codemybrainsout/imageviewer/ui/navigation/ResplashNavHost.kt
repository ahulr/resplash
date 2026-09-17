package com.codemybrainsout.imageviewer.ui.navigation

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.codemybrainsout.imageviewer.ui.screens.collection.CollectionScreen
import com.codemybrainsout.imageviewer.ui.screens.detail.DetailScreen
import com.codemybrainsout.imageviewer.ui.screens.photo.PhotoScreen
import com.codemybrainsout.imageviewer.ui.screens.search.SearchScreen
import com.codemybrainsout.imageviewer.ui.screens.singlecollection.SingleCollectionScreen
import com.codemybrainsout.imageviewer.ui.screens.user.UserScreen
import com.codemybrainsout.imageviewer.ui.theme.WindowBackground
import com.codemybrainsout.imageviewer.view.home.HomeActivity

@Composable
fun ResplashNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = HomeRoute) {
        composable<HomeRoute> {
            LegacyScreen { context -> Intent(context, HomeActivity::class.java) }
        }
        composable<CollectionsRoute> {
            CollectionScreen(
                onBackClick = { navController.popBackStack() },
                onCollectionClick = { collection ->
                    collection.id?.let { id ->
                        navController.navigate(
                            SingleCollectionRoute(id, collection.title.orEmpty())
                        )
                    }
                },
                onUserClick = { user ->
                    user.username?.let { navController.navigate(UserRoute(it)) }
                }
            )
        }
        composable<PhotoRoute> {
            PhotoScreen(
                onBackClick = { navController.popBackStack() },
                onPhotoClick = { photo ->
                    photo.id?.let { navController.navigate(DetailRoute(it)) }
                },
                onUserClick = { user ->
                    user.username?.let { navController.navigate(UserRoute(it)) }
                }
            )
        }
        composable<SearchRoute> {
            SearchScreen(
                onBackClick = { navController.popBackStack() },
                onPhotoClick = { photo ->
                    photo.id?.let { navController.navigate(DetailRoute(it)) }
                }
            )
        }
        composable<DetailRoute> {
            DetailScreen(
                onBackClick = { navController.popBackStack() },
                onUserClick = { user ->
                    user.username?.let { navController.navigate(UserRoute(it)) }
                }
            )
        }
        composable<UserRoute> {
            UserScreen(
                onBackClick = { navController.popBackStack() },
                onPhotoClick = { photo ->
                    photo.id?.let { navController.navigate(DetailRoute(it)) }
                }
            )
        }
        composable<SingleCollectionRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<SingleCollectionRoute>()
            SingleCollectionScreen(
                title = route.title,
                onBackClick = { navController.popBackStack() },
                onPhotoClick = { photo ->
                    photo.id?.let { navController.navigate(DetailRoute(it)) }
                },
                onUserClick = { user ->
                    user.username?.let { navController.navigate(UserRoute(it)) }
                }
            )
        }
    }
}

@Composable
private fun LegacyScreen(launch: (Context) -> Intent) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val launchLegacy = {
            context.startActivity(launch(context))
            Unit
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                launchLegacy()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            launchLegacy()
        }
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    Box(modifier = Modifier.fillMaxSize().background(WindowBackground))
}

@Composable
private fun PlaceholderScreen() {
    Box(modifier = Modifier.fillMaxSize().background(WindowBackground))
}