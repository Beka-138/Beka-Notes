package com.beka.notes.settings.store

import com.beka.notes.domain.AppSettings

internal data class SettingsState(
    val settings: AppSettings? = null,
    val revision: Long = 0,
    val saving: Boolean = false,
    val closing: Boolean = false,
)
