package com.leitegestor.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.leitegestor.data.database.entities.AnimalWeightRecord
import com.leitegestor.data.database.entities.HealthEvent
import com.leitegestor.data.database.entities.HealthEventType
import java.time.LocalDate

@Dao
interface HealthDao {

    // Health Events
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: HealthEvent): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<HealthEvent>): List<Long>

    @Update
    suspend fun update(event: HealthEvent): Int

    @Query("DELETE FROM health_events WHERE id = :id")
    suspend fun delete(id: Long): Int

    @Query("SELECT * FROM health_events WHERE id = :id")
    suspend fun getById(id: Long): HealthEvent?

    @Query("SELECT * FROM health_events WHERE propertyId = :propertyId ORDER BY eventDate DESC, createdAt DESC")
    fun getAllByProperty(propertyId: Long): Flow<List<HealthEvent>>

    @Query("SELECT * FROM health_events WHERE propertyId = :propertyId AND eventDate BETWEEN :startDate AND :endDate ORDER BY eventDate DESC")
    fun getByDateRange(propertyId: Long, startDate: LocalDate, endDate: LocalDate): Flow<List<HealthEvent>>

    @Query("SELECT * FROM health_events WHERE animalId = :animalId ORDER BY eventDate DESC")
    fun getByAnimal(animalId: Long): Flow<List<HealthEvent>>

    @Query("SELECT * FROM health_events WHERE propertyId = :propertyId AND lotIdentifier = :lot ORDER BY eventDate DESC")
    fun getByLot(propertyId: Long, lot: String): Flow<List<HealthEvent>>

    @Query("SELECT * FROM health_events WHERE propertyId = :propertyId AND eventType = :type ORDER BY eventDate DESC")
    fun getByType(propertyId: Long, type: HealthEventType): Flow<List<HealthEvent>>

    @Query("SELECT * FROM health_events WHERE propertyId = :propertyId AND strftime('%Y-%m', eventDate) = :yearMonth ORDER BY eventDate ASC")
    fun getByMonth(propertyId: Long, yearMonth: String): Flow<List<HealthEvent>>

    // Alerts: withdrawal periods
    @Query("SELECT * FROM health_events WHERE propertyId = :propertyId AND withdrawalEndDate IS NOT NULL AND withdrawalEndDate >= :today ORDER BY withdrawalEndDate ASC")
    fun getActiveWithdrawals(propertyId: Long, today: LocalDate): Flow<List<HealthEvent>>

    @Query("SELECT * FROM health_events WHERE propertyId = :propertyId AND withdrawalEndDate IS NOT NULL AND withdrawalEndDate BETWEEN :today AND :futureDate ORDER BY withdrawalEndDate ASC")
    suspend fun getUpcomingWithdrawals(propertyId: Long, today: LocalDate, futureDate: LocalDate): List<HealthEvent>

    @Query("SELECT * FROM health_events WHERE propertyId = :propertyId AND eventType IN (:types) AND eventDate >= :startDate AND eventDate <= :endDate ORDER BY eventDate ASC")
    suspend fun getUpcomingInterventions(propertyId: Long, types: List<HealthEventType>, startDate: LocalDate, endDate: LocalDate): List<HealthEvent>

    // Animal Weight Records
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightRecord(record: AnimalWeightRecord): Long

    @Update
    suspend fun updateWeightRecord(record: AnimalWeightRecord): Int

    @Query("DELETE FROM animal_weight_records WHERE id = :id")
    suspend fun deleteWeightRecord(id: Long): Int

    @Query("SELECT * FROM animal_weight_records WHERE animalId = :animalId ORDER BY weightDate DESC")
    fun getWeightHistory(animalId: Long): Flow<List<AnimalWeightRecord>>

    @Query("SELECT * FROM animal_weight_records WHERE animalId = :animalId ORDER BY weightDate ASC")
    suspend fun getWeightHistoryAsc(animalId: Long): List<AnimalWeightRecord>

    @Query("SELECT * FROM animal_weight_records WHERE animalId = :animalId ORDER BY weightDate DESC LIMIT 1")
    suspend fun getLatestWeight(animalId: Long): AnimalWeightRecord?
}