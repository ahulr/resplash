package com.codemybrainsout.imageviewer.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data class DetailRoute(val photoId: String)

@Serializable
data class UserRoute(val username: String)

@Serializable
data object CollectionsRoute

@Serializable
data object PhotoRoute

@Serializable
data object SearchRoute

@Serializable
data class SingleCollectionRoute(val collectionId: String, val title: String = "")