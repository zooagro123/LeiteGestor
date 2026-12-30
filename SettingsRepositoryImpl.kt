package com.leitegestor.data.repository.impl

import com.leitegestor.data.database.dao.AppSettingsDao
import com.leitegestor.data.database.entities.AppSettings
import com.leitegestor.data.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDao: AppSettingsDao
) : SettingsRepository {

    override suspend fun insert(setting: AppSettings) {
        settingsDao.insert(setting)
    }

    override suspend fun update(setting: AppSettings) {
        settingsDao.update(setting.copy(updatedAt = java.time.Instant.now()))
    }

    override suspend fun delete(key: String) {
        settingsDao.delete(key)
    }

    override suspend fun getByKey(key: String): AppSettings? {
        return settingsDao.getByKey(key)
    }

    override suspend fun getValue(key: String): String? {
        return settingsDao.getValue(key)
    }

    override fun getAll(): Flow<List<AppSettings>> {
        return settingsDao.getAll()
    }

    override suspend fun getActivePropertyId(): Long? {
        return settingsDao.getActivePropertyId()
    }

    override suspend fun setActivePropertyId(value: Long) {
        settingsDao.setActivePropertyId(value)
    }
}