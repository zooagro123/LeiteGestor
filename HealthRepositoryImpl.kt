package com.leitegestor.data.repository.impl

import com.leitegestor.data.database.dao.HealthDao
import com.leitegestor.data.database.entities.AnimalWeightRecord
import com.leitegestor.data.database.entities.HealthEvent
import com.leitegestor.data.database.entities.HealthEventType
import com.leitegestor.data.repository.HealthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HealthRepositoryImpl @Inject constructor(
    private val healthDao: HealthDao
) : HealthRepository {

    override suspend fun insert(event: HealthEvent): Long {
        return healthDao.insert(event)
    }

    override suspend fun update(event: HealthEvent) {
        healthDao.update(event.copy(updatedAt = java.time.Instant.now()))
    }

    override suspend fun delete(id: Long) {
        healthDao.delete(id)
    }

    override suspend fun getById(id: Long): HealthEvent? {
        return healthDao.getById(id)
    }

    override fun getAllByProperty(propertyId: Long): Flow<List<HealthEvent>> {
        return healthDao.getAllByProperty(propertyId)
    }

    override fun getByDateRange(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Flow<List<HealthEvent>> {
        return healthDao.getByDateRange(propertyId, startDate, endDate)
    }

    override fun getByAnimal(animalId: Long): Flow<List<HealthEvent>> {
        return healthDao.getByAnimal(animalId)
    }

    override fun getByLot(propertyId: Long, lot: String): Flow<List<HealthEvent>> {
        return healthDao.getByLot(propertyId, lot)
    }

    override fun getByType(propertyId: Long, type: HealthEventType): Flow<List<HealthEvent>> {
        return healthDao.getByType(propertyId, type)
    }

    override fun getByMonth(propertyId: Long, yearMonth: String): Flow<List<HealthEvent>> {
        return healthDao.getByMonth(propertyId, yearMonth)
    }

    override fun getActiveWithdrawals(propertyId: Long, today: java.time.LocalDate): Flow<List<HealthEvent>> {
        return healthDao.getActiveWithdrawals(propertyId, today)
    }

    override suspend fun getUpcomingWithdrawals(propertyId: Long, today: java.time.LocalDate, futureDate: java.time.LocalDate): List<HealthEvent> {
        return healthDao.getUpcomingWithdrawals(propertyId, today, futureDate)
    }

    override suspend fun getUpcomingInterventions(propertyId: Long, types: List<HealthEventType>, startDate: java.time.LocalDate, endDate: java.time.LocalDate): List<HealthEvent> {
        return healthDao.getUpcomingInterventions(propertyId, types, startDate, endDate)
    }

    // Weight Records
    override suspend fun insertWeightRecord(record: AnimalWeightRecord): Long {
        return healthDao.insertWeightRecord(record)
    }

    override suspend fun updateWeightRecord(record: AnimalWeightRecord) {
        healthDao.updateWeightRecord(record)
    }

    override suspend fun deleteWeightRecord(id: Long) {
        healthDao.deleteWeightRecord(id)
    }

    override fun getWeightHistory(animalId: Long): Flow<List<AnimalWeightRecord>> {
        return healthDao.getWeightHistory(animalId)
    }

    override suspend fun getWeightHistoryAsc(animalId: Long): List<AnimalWeightRecord> {
        return healthDao.getWeightHistoryAsc(animalId)
    }

    override suspend fun getLatestWeight(animalId: Long): AnimalWeightRecord? {
        return healthDao.getLatestWeight(animalId)
    }
}