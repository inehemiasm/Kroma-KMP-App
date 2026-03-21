package com.neo.kroma

import androidx.compose.ui.window.ComposeUIViewController
import com.neo.kroma.ui.KromaApp
import com.neo.kroma.viewmodel.GameViewModel
import platform.UIKit.UIViewController

fun MainViewController(viewModel: GameViewModel): UIViewController = ComposeUIViewController(
    configure = {
        enforceStrictPlistSanityCheck = false
    }
) {
    KromaApp(viewModel)
}
