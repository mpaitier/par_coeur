package com.mpaitier.parcoeur

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.settings.domain.entities.AppSettings
import com.mpaitier.parcoeur.features.settings.domain.entities.ThemeMode
import com.mpaitier.parcoeur.features.settings.domain.usecases.GetSettingsUseCase
import com.mpaitier.parcoeur.features.update.presentation.components.AppUpdateGate
import com.mpaitier.parcoeur.navigation.AppNavHost

// Scrims of the navigation bar when it is drawn over the app (3-button navigation)
private val LIGHT_SCRIM = Color.argb(0xE6, 0xFF, 0xFF, 0xFF)
private val DARK_SCRIM = Color.argb(0x80, 0x1B, 0x1B, 0x1B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsFlow = remember { GetSettingsUseCase(AppContainer.settingsRepository)() }
            val settings by settingsFlow.collectAsStateWithLifecycle(initialValue = AppSettings())
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // System bar icons follow the theme chosen in the app, not only the phone setting
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { darkTheme }
                )
                onDispose { }
            }

            ParCoeurTheme(darkTheme = darkTheme) {
                // A version too old for the data online cannot open the app
                AppUpdateGate {
                    AppNavHost()
                }
            }
        }
    }
}
