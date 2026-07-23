package com.fpt.healthtracker.feature.settings.domain.model

enum class AppLanguage(val languageTag: String) {
    VIETNAMESE("vi"),
    ENGLISH("en");

    companion object {
        fun fromLanguageTag(languageTag: String?): AppLanguage =
            entries.firstOrNull { it.languageTag == languageTag }
                ?: VIETNAMESE
    }
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class ColorPalette {
    GREEN,
    BLUE,
    PURPLE,
    ORANGE
}

data class AppPreferences(
    val language: AppLanguage = AppLanguage.VIETNAMESE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorPalette: ColorPalette = ColorPalette.GREEN,
    val remindersEnabled: Boolean = false
)
