package com.codemybrainsout.imageviewer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.codemybrainsout.imageviewer.ui.screens.collection.CollectionScreen
import com.codemybrainsout.imageviewer.ui.screens.detail.DetailScreen
import com.codemybrainsout.imageviewer.ui.screens.home.HomeScreen
import com.codemybrainsout.imageviewer.ui.screens.photo.PhotoScreen
import com.codemybrainsout.imageviewer.ui.screens.search.SearchScreen
import com.codemybrainsout.imageviewer.ui.screens.singlecollection.SingleCollectionScreen
import com.codemybrainsout.imageviewer.ui.screens.user.UserScreen

@Composable
fun ResplashNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = HomeRoute) {
        composable<HomeRoute> {
            HomeScreen(
                onPhotoClick = { photo ->
                    photo.id?.let { navController.navigate(DetailRoute(it)) }
                },
                onCollectionClick = { collection ->
                    collection.id?.let { id ->
                        navController.navigate(
                            SingleCollectionRoute(id, collection.title.orEmpty())
                        )
                    }
                },
                onViewAllPhotos = { navController.navigate(PhotoRoute) },
                onViewAllCollections = { navController.navigate(CollectionsRoute) },
                onSearchClick = { navController.navigate(SearchRoute) }
            )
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