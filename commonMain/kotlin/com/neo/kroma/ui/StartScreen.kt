package com.neo.kroma.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.neo.kroma.viewmodel.GameMode
import com.neo.kroma.viewmodel.GameViewModel
import com.neo.kroma.viewmodel.Screen

/**
 * The entry screen of the application.
 * Allows the user to select their preferred [GameMode] before starting.
 *
 * @param viewModel The [GameViewModel] used to trigger navigation and mode selection.
 * @param modifier The modifier to be applied to the layout.
 */
@Composable
fun StartScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Kroma Dress Up",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 48.dp)
        )

        Button(
            onClick = {
                viewModel.setGameMode(GameMode.CLICK)
                viewModel.navigateTo(Screen.GAME)
            },
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .padding(8.dp)
        ) {
            Text("Play (Click Mode)")
        }

        Button(
            onClick = {
                viewModel.setGameMode(GameMode.DRAG)
                viewModel.navigateTo(Screen.GAME)
            },
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .padding(8.dp)
        ) {
            Text("Play (Drag & Drop Mode)")
        }
    }
}
