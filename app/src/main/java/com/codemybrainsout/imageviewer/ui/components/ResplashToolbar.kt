package com.codemybrainsout.imageviewer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.ui.theme.ColorPrimary
import com.codemybrainsout.imageviewer.ui.theme.ColorWhite

@Composable
fun ResplashToolbar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = ColorPrimary,
    titleAlpha: Float = 1f
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(containerColor),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = null,
                tint = ColorWhite
            )
        }
        Text(
            text = title,
            color = ColorWhite,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            modifier = Modifier.alpha(titleAlpha)
        )
    }
}