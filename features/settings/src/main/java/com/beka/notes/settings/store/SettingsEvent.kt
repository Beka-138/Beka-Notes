package com.beka.notes.settings.store

import com.beka.notes.domain.AppFont
import com.beka.notes.domain.AppLanguage
import com.beka.notes.domain.AppSettings
import com.beka.notes.domain.ThemeMode

internal sealed interface SettingsEvent {
    sealed interface Ui : SettingsEvent {
        data class Language(val language: AppLanguage) : Ui
        data class Theme(val theme: ThemeMode) : Ui
        data class Font(val font: AppFont) : Ui
        data object Close : Ui
    }

    sealed interface Internal : SettingsEvent {
        data class Loaded(val settings: AppSettings) : Internal
        data class Saved(val revision: Long) : Internal
    }
}

internal sealed interface SettingsEffect {
    data object Close : SettingsEffect
}
