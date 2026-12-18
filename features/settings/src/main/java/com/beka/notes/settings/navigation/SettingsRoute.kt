package com.beka.notes.settings.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.beka.notes.settings.presentation.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable
data object SettingsRoute : NavKey

fun EntryProviderScope<NavKey>.settingsScreen(onBack: () -> Unit) {
    entry<SettingsRoute> { SettingsScreen(onBack) }
}
