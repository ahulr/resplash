package com.codemybrainsout.imageviewer.ui.components

import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.codemybrainsout.imageviewer.ui.theme.CardBackground
import com.codemybrainsout.imageviewer.ui.theme.ColorWhite

import kotlinx.coroutines.flow.SharedFlow

@Composable
fun ResplashSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState = hostState, modifier = modifier) { snackbarData ->
        Snackbar(
            snackbarData = snackbarData,
            containerColor = CardBackground,
            contentColor = ColorWhite,
            actionColor = ColorWhite,
            dismissActionContentColor = ColorWhite
        )
    }
}

@Composable
fun ErrorSnackbarEffect(
    error: SharedFlow<String>,
    snackbarHostState: SnackbarHostState
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(error, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            error.collect { snackbarHostState.showError(it) }
        }
    }
}

fun resolveErrorMessage(message: String): String = when {
    message.contains("HTTP 403 ") -> "API Limit Exhausted."
    message.contains("Unable to resolve host") -> "No Internet Connection."
    else -> message
}

suspend fun SnackbarHostState.showError(message: String) {
    showSnackbar(
        message = resolveErrorMessage(message),
        withDismissAction = true,
        duration = SnackbarDuration.Indefinite
    )
}

suspend fun SnackbarHostState.showMessage(message: String) {
    showSnackbar(message = message, duration = SnackbarDuration.Long)
}