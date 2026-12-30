package com.leitegestor.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.leitegestor.data.database.entities.Animal
import com.leitegestor.data.database.entities.AnimalCategory
import com.leitegestor.data.database.entities.AnimalStatus
import com.leitegestor.data.database.entities.LactationRecord
import java.time.LocalDate

@Dao
interface AnimalDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(animal: Animal): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(animals: List<Animal>): List<Long>

    @Update
    suspend fun update(animal: Animal): Int

    @Query("DELETE FROM animals WHERE id = :id")
    suspend fun delete(id: Long): Int

    @Query("SELECT * FROM animals WHERE id = :id")
    suspend fun getById(id: Long): Animal?

    @Query("SELECT * FROM animals WHERE propertyId = :propertyId AND identificationNumber = :number")
    suspend fun getByIdentification(propertyId: Long, number: String): Animal?

    @Query("SELECT * FROM animals WHERE propertyId = :propertyId AND earTag = :earTag")
    suspend fun getByEarTag(propertyId: Long, earTag: String): Animal?

    @Query("SELECT * FROM animals WHERE propertyId = :propertyId AND currentStatus = :status ORDER BY identificationNumber ASC")
    fun getByStatus(propertyId: Long, status: AnimalStatus): Flow<List<Animal>>

    @Query("SELECT * FROM animals WHERE propertyId = :propertyId AND category = :category AND currentStatus = :status ORDER BY identificationNumber ASC")
    fun getByCategoryAndStatus(propertyId: Long, category: AnimalCategory, status: AnimalStatus): Flow<List<Animal>>

    @Query("SELECT * FROM animals WHERE propertyId = :propertyId AND currentStatus = :status ORDER BY identificationNumber ASC")
    fun getActiveByProperty(propertyId: Long, status: AnimalStatus = AnimalStatus.ACTIVE): Flow<List<Animal>>

    @Query("SELECT * FROM animals WHERE propertyId = :propertyId ORDER BY identificationNumber ASC")
    fun getAllByProperty(propertyId: Long): Flow<List<Animal>>

    @Query("SELECT COUNT(*) FROM animals WHERE propertyId = :propertyId AND currentStatus = :status")
    suspend fun countByStatus(propertyId: Long, status: AnimalStatus): Int

    @Query("SELECT COUNT(*) FROM animals WHERE propertyId = :propertyId AND category = :category AND currentStatus = :status")
    suspend fun countByCategoryAndStatus(propertyId: Long, category: AnimalCategory, status: AnimalStatus): Int

    @Query("SELECT * FROM animals WHERE propertyId = :propertyId AND currentStatus != :excludedStatus ORDER BY birthDate ASC")
    fun getForReproduction(propertyId: Long, excludedStatus: AnimalStatus = AnimalStatus.DECEASED): Flow<List<Animal>>

    @Query("SELECT * FROM animals WHERE propertyId = :propertyId AND sex = :sex AND currentStatus = :status ORDER BY birthDate ASC")
    fun getBySexAndStatus(propertyId: Long, sex: Sex, status: AnimalStatus = AnimalStatus.ACTIVE): Flow<List<Animal>>

    // Lactation Records
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLactation(lactation: LactationRecord): Long

    @Update
    suspend fun updateLactation(lactation: LactationRecord): Int

    @Query("SELECT * FROM lactation_records WHERE animalId = :animalId ORDER BY lactationNumber DESC")
    fun getLactationsByAnimal(animalId: Long): Flow<List<LactationRecord>>

    @Query("SELECT * FROM lactation_records WHERE animalId = :animalId AND lactationNumber = :number")
    suspend fun getLactation(animalId: Long, number: Int): LactationRecord?

    @Query("SELECT * FROM lactation_records WHERE animalId = :animalId AND isCompleted = 0 ORDER BY lactationNumber DESC LIMIT 1")
    suspend fun getCurrentLactation(animalId: Long): LactationRecord?

    @Query("SELECT * FROM lactation_records WHERE animalId = :animalId AND startDate <= :date AND (endDate IS NULL OR endDate >= :date) ORDER BY lactationNumber DESC LIMIT 1")
    suspend fun getLactationAtDate(animalId: Long, date: LocalDate): LactationRecord?
}