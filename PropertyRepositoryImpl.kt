package com.leitegestor.data.repository.impl

import com.leitegestor.data.database.dao.PropertyDao
import com.leitegestor.data.database.entities.Property
import com.leitegestor.data.repository.PropertyRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PropertyRepositoryImpl @Inject constructor(
    private val propertyDao: PropertyDao
) : PropertyRepository {

    override suspend fun insert(property: Property): Long {
        return propertyDao.insert(property)
    }

    override suspend fun update(property: Property) {
        propertyDao.update(property.copy(updatedAt = java.time.Instant.now()))
    }

    override suspend fun delete(id: Long) {
        propertyDao.delete(id)
    }

    override suspend fun getById(id: Long): Property? {
        return propertyDao.getById(id)
    }

    override suspend fun getByName(name: String): Property? {
        return propertyDao.getByName(name)
    }

    override fun getAllActive(): Flow<List<Property>> {
        return propertyDao.getAllActive()
    }

    override fun getAllArchived(): Flow<List<Property>> {
        return propertyDao.getAllArchived()
    }

    override fun getAll(): Flow<List<Property>> {
        return propertyDao.getAll()
    }

    override suspend fun countActive(): Int {
        return propertyDao.countActive()
    }

    override suspend fun setArchived(id: Long, archived: Boolean) {
        propertyDao.setArchived(id, archived)
    }
}