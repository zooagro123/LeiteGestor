package com.leitegestor.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.leitegestor.data.database.entities.AppSettings

@Dao
interface AppSettingsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(setting: AppSettings): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(settings: List<AppSettings>): List<Long>

    @Update
    suspend fun update(setting: AppSettings): Int

    @Query("DELETE FROM app_settings WHERE key = :key")
    suspend fun delete(key: String): Int

    @Query("SELECT * FROM app_settings WHERE key = :key")
    suspend fun getByKey(key: String): AppSettings?

    @Query("SELECT * FROM app_settings")
    fun getAll(): Flow<List<AppSettings>>

    @Query("SELECT value FROM app_settings WHERE key = :key")
    suspend fun getValue(key: String): String?

    // Convenience methods for common settings
    @Query("SELECT value FROM app_settings WHERE key = 'active_property_id'")
    suspend fun getActivePropertyId(): Long?

    @Query("UPDATE app_settings SET value = :value, updatedAt = CURRENT_TIMESTAMP WHERE key = 'active_property_id'")
    suspend fun setActivePropertyId(value: Long): Int
}