package com.fpt.healthtracker.feature.settings.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AppPreferencesTest {

    @Test
    fun defaultPreferences_useSystemThemeAndDisableReminders() {
        val preferences = AppPreferences()

        assertEquals(ThemeMode.SYSTEM, preferences.themeMode)
        assertEquals(ColorPalette.GREEN, preferences.colorPalette)
        assertFalse(preferences.remindersEnabled)
    }
}
