package com.enesduvan.settingsmodule

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsModelTest {

    @Test
    fun defaultCategoryIsGeneral() {
        val setting = Settings(key = "theme_mode", value = "DARK")
        assertEquals("theme_mode", setting.key)
        assertEquals("DARK", setting.value)
        assertEquals("general", setting.category)
    }

    @Test
    fun customCategoryIsPreserved() {
        val setting = Settings(key = "app_language", value = "TR", category = "appearance")
        assertEquals("appearance", setting.category)
    }
}
