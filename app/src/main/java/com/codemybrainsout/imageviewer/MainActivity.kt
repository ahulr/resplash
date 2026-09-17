package com.codemybrainsout.imageviewer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.codemybrainsout.imageviewer.ui.navigation.ResplashNavHost
import com.codemybrainsout.imageviewer.ui.theme.ResplashTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ResplashTheme {
                ResplashNavHost()
            }
        }
    }
}