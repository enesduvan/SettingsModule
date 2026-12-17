package com.enesduvan.settingsmodule.room

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal interface SettingsDao {

    @Query(
        """
        SELECT * FROM settings
        WHERE id IN (SELECT MAX(id) FROM settings GROUP BY setting_key)
        ORDER BY setting_key ASC
        """
    )
    fun observeAll(): Flow<List<SettingsDb>>

    @Query("SELECT * FROM settings WHERE setting_key = :key ORDER BY id DESC LIMIT 1")
    fun observeByKey(key: String): Flow<SettingsDb?>

    @Query("SELECT * FROM settings WHERE setting_key = :key ORDER BY id DESC LIMIT 1")
    suspend fun getByKeyOnce(key: String): SettingsDb?

    @Query("SELECT COUNT(*) FROM settings WHERE setting_key = :key")
    suspend fun countByKey(key: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(setting: SettingsDb)

    @Transaction
    suspend fun insertIfAbsent(setting: SettingsDb) {
        if (countByKey(setting.key) == 0) {
            insert(setting)
        }
    }

    @Transaction
    suspend fun insertDefaultsIfAbsent(settings: List<SettingsDb>) {
        settings.forEach { setting ->
            if (countByKey(setting.key) == 0) {
                insert(setting)
            }
        }
    }

    @Transaction
    suspend fun upsertByKey(setting: SettingsDb) {
        deleteByKey(setting.key)
        insert(setting)
    }

    @Transaction
    suspend fun upsertAllByKey(settings: List<SettingsDb>) {
        settings.forEach { setting ->
            deleteByKey(setting.key)
            insert(setting)
        }
    }

    @Query(
        """
        UPDATE settings
        SET setting_value = :value, category = :category, updated_at = :updatedAt
        WHERE setting_key = :key
        """
    )
    suspend fun updateByKey(key: String, value: String, category: String, updatedAt: Long): Int

    @Transaction
    suspend fun updateOrInsertByKey(setting: SettingsDb) {
        val updatedRows = updateByKey(
            key = setting.key,
            value = setting.value,
            category = setting.category,
            updatedAt = setting.updatedAt
        )
        if (updatedRows == 0) {
            insert(setting)
        }
    }

    @Query("DELETE FROM settings WHERE setting_key = :key")
    suspend fun deleteByKey(key: String)

    @Query("DELETE FROM settings")
    suspend fun deleteAll()
}
