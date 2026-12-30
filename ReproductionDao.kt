package com.leitegestor.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.leitegestor.data.database.entities.ReproductionEvent
import com.leitegestor.data.database.entities.ReproductionEventType
import com.leitegestor.data.database.entities.PregnancyResult
import java.time.LocalDate

@Dao
interface ReproductionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: ReproductionEvent): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<ReproductionEvent>): List<Long>

    @Update
    suspend fun update(event: ReproductionEvent): Int

    @Query("DELETE FROM reproduction_events WHERE id = :id")
    suspend fun delete(id: Long): Int

    @Query("SELECT * FROM reproduction_events WHERE id = :id")
    suspend fun getById(id: Long): ReproductionEvent?

    @Query("SELECT * FROM reproduction_events WHERE propertyId = :propertyId ORDER BY eventDate DESC, createdAt DESC")
    fun getAllByProperty(propertyId: Long): Flow<List<ReproductionEvent>>

    @Query("SELECT * FROM reproduction_events WHERE propertyId = :propertyId AND eventDate BETWEEN :startDate AND :endDate ORDER BY eventDate DESC")
    fun getByDateRange(propertyId: Long, startDate: LocalDate, endDate: LocalDate): Flow<List<ReproductionEvent>>

    @Query("SELECT * FROM reproduction_events WHERE animalId = :animalId ORDER BY eventDate DESC")
    fun getByAnimal(animalId: Long): Flow<List<ReproductionEvent>>

    @Query("SELECT * FROM reproduction_events WHERE animalId = :animalId AND eventType = :type ORDER BY eventDate DESC")
    fun getByAnimalAndType(animalId: Long, type: ReproductionEventType): Flow<List<ReproductionEvent>>

    @Query("SELECT * FROM reproduction_events WHERE propertyId = :propertyId AND eventType = :type ORDER BY eventDate DESC")
    fun getByType(propertyId: Long, type: ReproductionEventType): Flow<List<ReproductionEvent>>

    @Query("SELECT * FROM reproduction_events WHERE propertyId = :propertyId AND eventType = :type AND result = :result ORDER BY eventDate DESC")
    fun getByTypeAndResult(propertyId: Long, type: ReproductionEventType, result: PregnancyResult): Flow<List<ReproductionEvent>>

    @Query("SELECT * FROM reproduction_events WHERE propertyId = :propertyId AND strftime('%Y-%m', eventDate) = :yearMonth ORDER BY eventDate ASC")
    fun getByMonth(propertyId: Long, yearMonth: String): Flow<List<ReproductionEvent>>

    // Queries for reproductive indicators
    @Query("SELECT COUNT(DISTINCT animalId) FROM reproduction_events WHERE propertyId = :propertyId AND eventType = :type AND eventDate BETWEEN :startDate AND :endDate")
    suspend fun countServices(propertyId: Long, type: ReproductionEventType, startDate: LocalDate, endDate: LocalDate): Int

    @Query("SELECT COUNT(DISTINCT animalId) FROM reproduction_events WHERE propertyId = :propertyId AND eventType = :type AND result = :result AND eventDate BETWEEN :startDate AND :endDate")
    suspend fun countConceptions(propertyId: Long, type: ReproductionEventType, result: PregnancyResult, startDate: LocalDate, endDate: LocalDate): Int

    @Query("SELECT COUNT(DISTINCT animalId) FROM reproduction_events WHERE propertyId = :propertyId AND eventType = :type AND result = :result AND eventDate BETWEEN :startDate AND :endDate")
    suspend fun countPregnancyDiagnoses(propertyId: Long, result: PregnancyResult, startDate: LocalDate, endDate: LocalDate): Int

    @Query("SELECT * FROM reproduction_events WHERE propertyId = :propertyId AND eventType = :type AND eventDate BETWEEN :startDate AND :endDate ORDER BY eventDate ASC")
    suspend fun getServicesInPeriod(propertyId: Long, type: ReproductionEventType, startDate: LocalDate, endDate: LocalDate): List<ReproductionEvent>

    @Query("SELECT * FROM reproduction_events WHERE propertyId = :propertyId AND eventType = :type AND result = :result ORDER BY eventDate ASC")
    suspend fun getPositiveDiagnoses(propertyId: Long, result: PregnancyResult): List<ReproductionEvent>

    // For calving interval calculation
    @Query("SELECT * FROM reproduction_events WHERE animalId = :animalId AND eventType = :type ORDER BY eventDate ASC")
    suspend fun getCalvingsByAnimal(animalId: Long, type: ReproductionEventType): List<ReproductionEvent>

    // For alerts
    @Query("SELECT * FROM reproduction_events WHERE propertyId = :propertyId AND eventType = :type AND result IS NULL AND eventDate <= :date ORDER BY eventDate ASC")
    suspend fun getPendingDiagnoses(propertyId: Long, type: ReproductionEventType, date: LocalDate): List<ReproductionEvent>

    @Query("SELECT * FROM reproduction_events WHERE propertyId = :propertyId AND eventType IN (:types) AND eventDate >= :startDate AND eventDate <= :endDate ORDER BY eventDate ASC")
    suspend fun getUpcomingCalvings(propertyId: Long, types: List<ReproductionEventType>, startDate: LocalDate, endDate: LocalDate): List<ReproductionEvent>
}