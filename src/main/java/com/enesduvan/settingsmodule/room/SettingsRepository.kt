package com.enesduvan.settingsmodule.room

import android.content.Context
import com.enesduvan.settingsmodule.Settings
import com.enesduvan.settingsmodule.SettingsDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(context: Context) : SettingsDataSource {
    private val appContext = context.applicationContext

    private val db: SettingsDatabase by lazy {
        SettingsDatabase.getInstance(appContext)
    }

    private val dao by lazy { db.settingsDao() }

    companion object {
        @Volatile
        private var instance: SettingsRepository? = null

        fun getInstance(context: Context): SettingsRepository =
            instance ?: synchronized(this) {
                instance ?: SettingsRepository(context.applicationContext).also { instance = it }
            }
    }

    private fun SettingsDb.toDomain(): Settings {
        return Settings(
            key = this.key,
            value = this.value,
            category = this.category
        )
    }

    private fun Settings.toDb(): SettingsDb {
        return SettingsDb(
            key = this.key,
            value = this.value,
            category = this.category,
            updatedAt = System.currentTimeMillis()
        )
    }

    override fun observeSettings(): Flow<List<Settings>> {
        return dao.observeAll().map { dbList ->
            dbList.map { it.toDomain() }
        }
    }

    override fun getSettingsByKey(key: String): Flow<Settings?> {
        return dao.observeByKey(key).map { it?.toDomain() }
    }

    override suspend fun getSettingByKeyOnce(key: String): Settings? {
        return dao.getByKeyOnce(key)?.toDomain()
    }

    override suspend fun insertSetting(settings: Settings) {
        dao.upsertByKey(settings.toDb())
    }

    override suspend fun insertSettingIfAbsent(settings: Settings) {
        dao.insertIfAbsent(settings.toDb())
    }

    override suspend fun insertDefaultSettings(settings: List<Settings>) {
        dao.insertDefaultsIfAbsent(settings.map { it.toDb() })
    }

    override suspend fun deleteSetting(key: String) {
        dao.deleteByKey(key)
    }

    override suspend fun updateSetting(settings: Settings) {
        dao.updateOrInsertByKey(settings.toDb())
    }

    override suspend fun insertAllSetting(settings: List<Settings>) {
        dao.upsertAllByKey(settings.map { it.toDb() })
    }

    override suspend fun clearAllSettings() {
        dao.deleteAll()
    }
}

