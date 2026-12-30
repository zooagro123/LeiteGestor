package com.leitegestor.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.leitegestor.data.database.entities.Feed
import com.leitegestor.data.database.entities.FeedCategory
import com.leitegestor.data.database.entities.FeedingRecord
import java.time.LocalDate

@Dao
interface FeedDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(feed: Feed): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(feeds: List<Feed>): List<Long>

    @Update
    suspend fun update(feed: Feed): Int

    @Query("DELETE FROM feeds WHERE id = :id")
    suspend fun delete(id: Long): Int

    @Query("SELECT * FROM feeds WHERE id = :id")
    suspend fun getById(id: Long): Feed?

    @Query("SELECT * FROM feeds WHERE propertyId = :propertyId AND isActive = 1 ORDER BY category, name ASC")
    fun getActiveByProperty(propertyId: Long): Flow<List<Feed>>

    @Query("SELECT * FROM feeds WHERE propertyId = :propertyId ORDER BY category, name ASC")
    fun getAllByProperty(propertyId: Long): Flow<List<Feed>>

    @Query("SELECT * FROM feeds WHERE propertyId = :propertyId AND category = :category AND isActive = 1 ORDER BY name ASC")
    fun getByCategory(propertyId: Long, category: FeedCategory): Flow<List<Feed>>

    // Feeding Records
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedingRecord(record: FeedingRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllFeedingRecords(records: List<FeedingRecord>): List<Long>

    @Update
    suspend fun updateFeedingRecord(record: FeedingRecord): Int

    @Query("DELETE FROM feeding_records WHERE id = :id")
    suspend fun deleteFeedingRecord(id: Long): Int

    @Query("SELECT * FROM feeding_records WHERE id = :id")
    suspend fun getFeedingRecordById(id: Long): FeedingRecord?

    @Query("SELECT * FROM feeding_records WHERE propertyId = :propertyId ORDER BY recordDate DESC")
    fun getAllFeedingRecords(propertyId: Long): Flow<List<FeedingRecord>>

    @Query("SELECT * FROM feeding_records WHERE propertyId = :propertyId AND recordDate BETWEEN :startDate AND :endDate ORDER BY recordDate DESC")
    fun getFeedingRecordsByDateRange(propertyId: Long, startDate: LocalDate, endDate: LocalDate): Flow<List<FeedingRecord>>

    @Query("SELECT * FROM feeding_records WHERE propertyId = :propertyId AND feedId = :feedId AND recordDate BETWEEN :startDate AND :endDate ORDER BY recordDate ASC")
    fun getFeedingRecordsByFeed(propertyId: Long, feedId: Long, startDate: LocalDate, endDate: LocalDate): Flow<List<FeedingRecord>>

    @Query("SELECT * FROM feeding_records WHERE propertyId = :propertyId AND strftime('%Y-%m', recordDate) = :yearMonth ORDER BY recordDate ASC")
    fun getFeedingRecordsByMonth(propertyId: Long, yearMonth: String): Flow<List<FeedingRecord>>

    @Query("SELECT SUM(totalCost) FROM feeding_records WHERE propertyId = :propertyId AND recordDate BETWEEN :startDate AND :endDate")
    suspend fun getTotalFeedCost(propertyId: Long, startDate: LocalDate, endDate: LocalDate): Double?

    @Query("SELECT fr.*, f.name as feedName, f.category as feedCategory, f.unit as feedUnit, f.dryMatterPercent, f.pricePerUnit FROM feeding_records fr JOIN feeds f ON fr.feedId = f.id WHERE fr.propertyId = :propertyId AND fr.recordDate BETWEEN :startDate AND :endDate ORDER BY fr.recordDate ASC")
    suspend fun getFeedingRecordsWithFeedDetails(propertyId: Long, startDate: LocalDate, endDate: LocalDate): List<FeedingRecordWithFeed>

    data class FeedingRecordWithFeed(
        @Embedded val feedingRecord: FeedingRecord,
        val feedName: String,
        val feedCategory: FeedCategory,
        val feedUnit: FeedUnit,
        val dryMatterPercent: BigDecimal,
        val pricePerUnit: BigDecimal
    )
}