package com.beka.notes.domain

enum class AppLanguage(val tag: String) {
    Russian("ru"),
    English("en"),
}

enum class ThemeMode { System, Light, Dark }

enum class AppFont { System, Manrope, NotoSerif, RobotoMono }

data class AppSettings(
    val language: AppLanguage = AppLanguage.Russian,
    val theme: ThemeMode = ThemeMode.System,
    val font: AppFont = AppFont.Manrope,
)
