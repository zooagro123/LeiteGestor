package com.leitegestor.data.repository.impl

import com.leitegestor.data.database.dao.ReproductionDao
import com.leitegestor.data.database.entities.PregnancyResult
import com.leitegestor.data.database.entities.ReproductionEvent
import com.leitegestor.data.database.entities.ReproductionEventType
import com.leitegestor.data.repository.ReproductionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReproductionRepositoryImpl @Inject constructor(
    private val reproductionDao: ReproductionDao
) : ReproductionRepository {

    override suspend fun insert(event: ReproductionEvent): Long {
        return reproductionDao.insert(event)
    }

    override suspend fun update(event: ReproductionEvent) {
        reproductionDao.update(event.copy(updatedAt = java.time.Instant.now()))
    }

    override suspend fun delete(id: Long) {
        reproductionDao.delete(id)
    }

    override suspend fun getById(id: Long): ReproductionEvent? {
        return reproductionDao.getById(id)
    }

    override fun getAllByProperty(propertyId: Long): Flow<List<ReproductionEvent>> {
        return reproductionDao.getAllByProperty(propertyId)
    }

    override fun getByDateRange(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Flow<List<ReproductionEvent>> {
        return reproductionDao.getByDateRange(propertyId, startDate, endDate)
    }

    override fun getByAnimal(animalId: Long): Flow<List<ReproductionEvent>> {
        return reproductionDao.getByAnimal(animalId)
    }

    override fun getByAnimalAndType(animalId: Long, type: ReproductionEventType): Flow<List<ReproductionEvent>> {
        return reproductionDao.getByAnimalAndType(animalId, type)
    }

    override fun getByType(propertyId: Long, type: ReproductionEventType): Flow<List<ReproductionEvent>> {
        return reproductionDao.getByType(propertyId, type)
    }

    override fun getByTypeAndResult(propertyId: Long, type: ReproductionEventType, result: PregnancyResult): Flow<List<ReproductionEvent>> {
        return reproductionDao.getByTypeAndResult(propertyId, type, result)
    }

    override fun getByMonth(propertyId: Long, yearMonth: String): Flow<List<ReproductionEvent>> {
        return reproductionDao.getByMonth(propertyId, yearMonth)
    }

    override suspend fun countServices(propertyId: Long, type: ReproductionEventType, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Int {
        return reproductionDao.countServices(propertyId, type, startDate, endDate)
    }

    override suspend fun countConceptions(propertyId: Long, type: ReproductionEventType, result: PregnancyResult, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Int {
        return reproductionDao.countConceptions(propertyId, type, result, startDate, endDate)
    }

    override suspend fun countPregnancyDiagnoses(propertyId: Long, result: PregnancyResult, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Int {
        return reproductionDao.countPregnancyDiagnoses(propertyId, result, startDate, endDate)
    }

    override suspend fun getServicesInPeriod(propertyId: Long, type: ReproductionEventType, startDate: java.time.LocalDate, endDate: java.time.LocalDate): List<ReproductionEvent> {
        return reproductionDao.getServicesInPeriod(propertyId, type, startDate, endDate)
    }

    override suspend fun getPositiveDiagnoses(propertyId: Long, result: PregnancyResult): List<ReproductionEvent> {
        return reproductionDao.getPositiveDiagnoses(propertyId, result)
    }

    override suspend fun getCalvingsByAnimal(animalId: Long, type: ReproductionEventType): List<ReproductionEvent> {
        return reproductionDao.getCalvingsByAnimal(animalId, type)
    }

    override suspend fun getPendingDiagnoses(propertyId: Long, type: ReproductionEventType, date: java.time.LocalDate): List<ReproductionEvent> {
        return reproductionDao.getPendingDiagnoses(propertyId, type, date)
    }

    override suspend fun getUpcomingCalvings(propertyId: Long, types: List<ReproductionEventType>, startDate: java.time.LocalDate, endDate: java.time.LocalDate): List<ReproductionEvent> {
        return reproductionDao.getUpcomingCalvings(propertyId, types, startDate, endDate)
    }
}