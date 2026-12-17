package com.enesduvan.settingsmodule

import kotlinx.coroutines.flow.Flow

interface SettingsDataSource {
    fun observeSettings(): Flow<List<Settings>>
    fun getSettingsByKey(key: String): Flow<Settings?>
    suspend fun getSettingByKeyOnce(key: String): Settings?
    suspend fun insertSetting(settings: Settings)
    suspend fun insertSettingIfAbsent(settings: Settings)
    suspend fun insertDefaultSettings(settings: List<Settings>)
    suspend fun updateSetting(settings: Settings)
    suspend fun deleteSetting(key: String)
    suspend fun insertAllSetting(settings: List<Settings>)
    suspend fun clearAllSettings()
}
