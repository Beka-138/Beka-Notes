package com.beka.notes

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.domain.AppSettings
import com.beka.notes.domain.SettingsRepository
import com.beka.notes.domain.ThemeMode
import com.beka.notes.navigation.AppNavigation
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)
            settings?.let { NotesApp(it) }
        }
    }

    @Composable
    private fun NotesApp(settings: AppSettings) {
        val dark = when (settings.theme) {
            ThemeMode.System -> isSystemInDarkTheme()
            ThemeMode.Light -> false
            ThemeMode.Dark -> true
        }
        LaunchedEffect(dark) {
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
        val configuration = LocalConfiguration.current
        val localized = remember(configuration, settings.language) {
            createConfigurationContext(Configuration(configuration).apply {
                setLocale(Locale.forLanguageTag(settings.language.tag))
            })
        }
        CompositionLocalProvider(
            LocalResources provides localized.resources,
            LocalConfiguration provides localized.resources.configuration,
        ) {
            BekaNotesTheme(darkTheme = dark, font = settings.font) {
                AppNavigation()
            }
        }
    }
}
