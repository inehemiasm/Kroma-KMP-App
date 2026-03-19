package com.neo.kroma.sound

import androidx.compose.runtime.Composable

expect class SoundManager {
    fun playPopSound()
    fun playSuccessSound()
}

@Composable
expect fun rememberSoundManager(): SoundManager
