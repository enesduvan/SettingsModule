package com.enesduvan.settingsmodule

data class Settings(
    val key: String,
    val value: String,
    val category: String = "general"
)