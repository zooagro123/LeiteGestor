package com.leitegestor.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.leitegestor.data.database.entities.ProductionRecord
import java.time.LocalDate
import java.time.YearMonth

@Dao
interface ProductionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ProductionRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<ProductionRecord>): List<Long>

    @Update
    suspend fun update(record: ProductionRecord): Int

    @Query("DELETE FROM production_records WHERE id = :id")
    suspend fun delete(id: Long): Int

    @Query("SELECT * FROM production_records WHERE id = :id")
    suspend fun getById(id: Long): ProductionRecord?

    @Query("SELECT * FROM production_records WHERE propertyId = :propertyId AND recordDate = :date")
    suspend fun getByDate(propertyId: Long, date: LocalDate): ProductionRecord?

    @Query("SELECT * FROM production_records WHERE propertyId = :propertyId ORDER BY recordDate DESC")
    fun getAllByProperty(propertyId: Long): Flow<List<ProductionRecord>>

    @Query("SELECT * FROM production_records WHERE propertyId = :propertyId AND recordDate BETWEEN :startDate AND :endDate ORDER BY recordDate DESC")
    fun getByDateRange(propertyId: Long, startDate: LocalDate, endDate: LocalDate): Flow<List<ProductionRecord>>

    @Query("SELECT * FROM production_records WHERE propertyId = :propertyId AND strftime('%Y-%m', recordDate) = :yearMonth ORDER BY recordDate ASC")
    fun getByMonth(propertyId: Long, yearMonth: String): Flow<List<ProductionRecord>>

    @Query("SELECT * FROM production_records WHERE propertyId = :propertyId AND strftime('%Y', recordDate) = :year ORDER BY recordDate ASC")
    fun getByYear(propertyId: Long, year: String): Flow<List<ProductionRecord>>

    @Query("SELECT SUM(totalLiters) FROM production_records WHERE propertyId = :propertyId AND recordDate = :date")
    suspend fun getTotalByDate(propertyId: Long, date: LocalDate): Double?

    @Query("SELECT SUM(totalLiters), SUM(commercializedLiters), SUM(internalUseLiters), SUM(discardedLiters), AVG(cowsMilkedCount) FROM production_records WHERE propertyId = :propertyId AND recordDate BETWEEN :startDate AND :endDate")
    suspend fun getAggregatesByDateRange(propertyId: Long, startDate: LocalDate, endDate: LocalDate): AggregatesResult?

    @Query("SELECT strftime('%Y-%m', recordDate) as yearMonth, SUM(totalLiters) as total, AVG(totalLiters) as avgDaily, SUM(cowsMilkedCount) as totalCows FROM production_records WHERE propertyId = :propertyId GROUP BY strftime('%Y-%m', recordDate) ORDER BY yearMonth DESC LIMIT 24")
    suspend fun getMonthlyAggregates(propertyId: Long): List<MonthlyAggregate>

    @Query("SELECT strftime('%Y', recordDate) as year, SUM(totalLiters) as total, AVG(totalLiters) as avgDaily FROM production_records WHERE propertyId = :propertyId GROUP BY strftime('%Y', recordDate) ORDER BY year DESC LIMIT 10")
    suspend fun getYearlyAggregates(propertyId: Long): List<YearlyAggregate>

    data class AggregatesResult(
        val totalLiters: Double?,
        val commercializedLiters: Double?,
        val internalUseLiters: Double?,
        val discardedLiters: Double?,
        val avgCowsMilked: Double?
    )

    data class MonthlyAggregate(
        val yearMonth: String,
        val total: Double,
        val avgDaily: Double,
        val totalCows: Long
    )

    data class YearlyAggregate(
        val year: String,
        val total: Double,
        val avgDaily: Double
    )
}