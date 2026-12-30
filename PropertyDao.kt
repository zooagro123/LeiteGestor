package com.leitegestor.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.leitegestor.data.database.entities.Property

@Dao
interface PropertyDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(property: Property): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(properties: List<Property>): List<Long>

    @Update
    suspend fun update(property: Property): Int

    @Query("DELETE FROM properties WHERE id = :id")
    suspend fun delete(id: Long): Int

    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getById(id: Long): Property?

    @Query("SELECT * FROM properties WHERE name = :name")
    suspend fun getByName(name: String): Property?

    @Query("SELECT * FROM properties WHERE isArchived = 0 ORDER BY name ASC")
    fun getAllActive(): Flow<List<Property>>

    @Query("SELECT * FROM properties WHERE isArchived = 1 ORDER BY name ASC")
    fun getAllArchived(): Flow<List<Property>>

    @Query("SELECT * FROM properties ORDER BY name ASC")
    fun getAll(): Flow<List<Property>>

    @Query("SELECT COUNT(*) FROM properties WHERE isArchived = 0")
    suspend fun countActive(): Int

    @Query("UPDATE properties SET isArchived = :archived, updatedAt = CURRENT_TIMESTAMP WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean): Int
}