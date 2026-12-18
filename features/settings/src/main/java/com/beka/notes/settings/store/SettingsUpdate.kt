package com.beka.notes.settings.store

import com.beka.notes.domain.AppSettings
import com.beka.notes.settings.store.SettingsEvent.Internal
import com.beka.notes.settings.store.SettingsEvent.Ui
import com.beka.notes.tea.core.dsl.DslUpdate

internal class SettingsUpdate : DslUpdate<SettingsState, SettingsEvent, SettingsCommand, SettingsEffect>() {
    override fun NextBuilder.update(event: SettingsEvent) {
        when (event) {
            is Internal.Loaded -> state { copy(settings = event.settings) }
            is Internal.Saved -> if (state.revision == event.revision) {
                state { copy(saving = false) }
                if (state.closing) effects(SettingsEffect.Close)
            }
            Ui.Close -> if (state.saving) state { copy(closing = true) } else effects(SettingsEffect.Close)
            is Ui.Language -> change { copy(language = event.language) }
            is Ui.Theme -> change { copy(theme = event.theme) }
            is Ui.Font -> change { copy(font = event.font) }
        }
    }

    private fun NextBuilder.change(transform: AppSettings.() -> AppSettings) {
        val current = state.settings ?: return
        val next = current.transform()
        if (state.closing || next == current) return
        state { copy(settings = next, revision = revision + 1, saving = true) }
        commands(SettingsCommand.Save(state.revision, next))
    }
}
