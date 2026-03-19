package com.neo.kroma.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import com.neo.kroma.viewmodel.GameViewModel
import com.neo.kroma.viewmodel.Screen

@Composable
fun KromaApp(viewModel: GameViewModel) {
    val state by viewModel.gameState.collectAsState()
    
    // Initialize Coil with Network Support
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                add(KtorNetworkFetcherFactory())
            }
            .build()
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        when (state.currentScreen) {
            Screen.START -> StartScreen(viewModel = viewModel)
            Screen.GAME -> GameScreen(viewModel = viewModel)
        }
    }
}