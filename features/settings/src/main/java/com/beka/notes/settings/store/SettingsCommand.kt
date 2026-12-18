package com.beka.notes.settings.store

import com.beka.notes.domain.AppSettings

internal sealed interface SettingsCommand {
    data object Load : SettingsCommand
    data class Save(val revision: Long, val settings: AppSettings) : SettingsCommand
}
