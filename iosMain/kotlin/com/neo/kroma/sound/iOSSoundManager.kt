package com.neo.kroma.sound

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

actual class SoundManager {
    actual fun playPopSound() {
        // iOS implementation for playing pop sound
        // This would use AVAudioPlayer or similar iOS audio APIs
    }

    actual fun playSuccessSound() {
        // iOS implementation for playing success sound
        // This would use AVAudioPlayer or similar iOS audio APIs
    }
}

@Composable
actual fun rememberSoundManager(): SoundManager {
    val soundManager = remember { SoundManager() }
    return soundManager
}
