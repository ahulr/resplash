package com.codemybrainsout.imageviewer.ui.components

import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.codemybrainsout.imageviewer.ui.theme.CardBackground
import com.codemybrainsout.imageviewer.ui.theme.ColorWhite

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