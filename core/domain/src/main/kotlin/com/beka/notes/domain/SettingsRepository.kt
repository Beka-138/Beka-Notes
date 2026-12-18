package com.beka.notes.domain

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun save(settings: AppSettings)
}
