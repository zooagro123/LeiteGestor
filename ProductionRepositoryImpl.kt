package com.leitegestor.data.repository.impl

import com.leitegestor.data.database.dao.ProductionDao
import com.leitegestor.data.database.entities.ProductionRecord
import com.leitegestor.data.repository.ProductionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductionRepositoryImpl @Inject constructor(
    private val productionDao: ProductionDao
) : ProductionRepository {

    override suspend fun insert(record: ProductionRecord): Long {
        return productionDao.insert(record)
    }

    override suspend fun update(record: ProductionRecord) {
        productionDao.update(record.copy(updatedAt = java.time.Instant.now()))
    }

    override suspend fun delete(id: Long) {
        productionDao.delete(id)
    }

    override suspend fun getById(id: Long): ProductionRecord? {
        return productionDao.getById(id)
    }

    override suspend fun getByDate(propertyId: Long, date: java.time.LocalDate): ProductionRecord? {
        return productionDao.getByDate(propertyId, date)
    }

    override fun getAllByProperty(propertyId: Long): Flow<List<ProductionRecord>> {
        return productionDao.getAllByProperty(propertyId)
    }

    override fun getByDateRange(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Flow<List<ProductionRecord>> {
        return productionDao.getByDateRange(propertyId, startDate, endDate)
    }

    override fun getByMonth(propertyId: Long, yearMonth: String): Flow<List<ProductionRecord>> {
        return productionDao.getByMonth(propertyId, yearMonth)
    }

    override fun getByYear(propertyId: Long, year: String): Flow<List<ProductionRecord>> {
        return productionDao.getByYear(propertyId, year)
    }

    override suspend fun getTotalByDate(propertyId: Long, date: java.time.LocalDate): Double? {
        return productionDao.getTotalByDate(propertyId, date)
    }

    override suspend fun getAggregatesByDateRange(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): ProductionDao.AggregatesResult? {
        return productionDao.getAggregatesByDateRange(propertyId, startDate, endDate)
    }

    override suspend fun getMonthlyAggregates(propertyId: Long): List<ProductionDao.MonthlyAggregate> {
        return productionDao.getMonthlyAggregates(propertyId)
    }

    override suspend fun getYearlyAggregates(propertyId: Long): List<ProductionDao.YearlyAggregate> {
        return productionDao.getYearlyAggregates(propertyId)
    }
}