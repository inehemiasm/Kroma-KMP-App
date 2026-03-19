package com.neo.kroma

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.neo.kroma.ui.KromaApp
import com.neo.kroma.ui.theme.KromaTheme
import com.neo.kroma.viewmodel.GameViewModel

class AndroidGameScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KromaTheme {
                val viewModel: GameViewModel = viewModel()
                KromaApp(viewModel = viewModel)
            }
        }
    }
}
