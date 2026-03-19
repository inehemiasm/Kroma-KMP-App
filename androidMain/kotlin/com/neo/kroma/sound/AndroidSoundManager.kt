package com.neo.kroma.sound

import android.content.Context
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

actual class SoundManager(private val context: Context) {
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(10)
        .build()

    private var popSoundId: Int = 0
    private var successSoundId: Int = 0

    init {
        // Load sounds - in a real app, you would load actual sound files
        // For now, we'll just initialize the sound pool
    }

    actual fun playPopSound() {
        // Play pop sound using SoundPool
        // In a real implementation, you would play the actual sound file
        if (popSoundId != 0) {
            soundPool.play(popSoundId, 1f, 1f, 0, 0, 1f)
        }
    }

    actual fun playSuccessSound() {
        // Play success sound using SoundPool
        // In a real implementation, you would play the actual sound file
        if (successSoundId != 0) {
            soundPool.play(successSoundId, 1f, 1f, 0, 0, 1f)
        }
    }
}

@Composable
actual fun rememberSoundManager(): SoundManager {
    val context = LocalContext.current
    val soundManager = remember { SoundManager(context) }

    DisposableEffect(soundManager) {
        onDispose {
            // Cleanup sound resources
        }
    }

    return soundManager
}
