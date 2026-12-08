package com.mpaitier.parcoeur.core.haptics

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private const val ERROR_VIBRATION_MS = 150L

// Short vibration of the phone that signals a mistake. Does nothing when the
// user turned the vibrations off in the settings.
@Composable
fun rememberErrorVibration(enabled: Boolean): () -> Unit {
    val context = LocalContext.current
    return remember(context, enabled) {
        { if (enabled) vibrate(context) }
    }
}

private fun vibrate(context: Context) {
    val vibrator = context.getSystemService(Vibrator::class.java) ?: return
    if (!vibrator.hasVibrator()) return
    vibrator.vibrate(VibrationEffect.createOneShot(ERROR_VIBRATION_MS, VibrationEffect.DEFAULT_AMPLITUDE))
}
