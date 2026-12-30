package com.leitegestor.data.repository.impl

import com.leitegestor.data.database.dao.FeedDao
import com.leitegestor.data.database.entities.Feed
import com.leitegestor.data.database.entities.FeedCategory
import com.leitegestor.data.database.entities.FeedingRecord
import com.leitegestor.data.repository.FeedRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedRepositoryImpl @Inject constructor(
    private val feedDao: FeedDao
) : FeedRepository {

    override suspend fun insert(feed: Feed): Long {
        return feedDao.insert(feed)
    }

    override suspend fun update(feed: Feed) {
        feedDao.update(feed.copy(updatedAt = java.time.Instant.now()))
    }

    override suspend fun delete(id: Long) {
        feedDao.delete(id)
    }

    override suspend fun getById(id: Long): Feed? {
        return feedDao.getById(id)
    }

    override fun getActiveByProperty(propertyId: Long): Flow<List<Feed>> {
        return feedDao.getActiveByProperty(propertyId)
    }

    override fun getAllByProperty(propertyId: Long): Flow<List<Feed>> {
        return feedDao.getAllByProperty(propertyId)
    }

    override fun getByCategory(propertyId: Long, category: FeedCategory): Flow<List<Feed>> {
        return feedDao.getByCategory(propertyId, category)
    }

    // Feeding Records
    override suspend fun insertFeedingRecord(record: FeedingRecord): Long {
        return feedDao.insertFeedingRecord(record)
    }

    override suspend fun updateFeedingRecord(record: FeedingRecord) {
        feedDao.updateFeedingRecord(record.copy(updatedAt = java.time.Instant.now()))
    }

    override suspend fun deleteFeedingRecord(id: Long) {
        feedDao.deleteFeedingRecord(id)
    }

    override suspend fun getFeedingRecordById(id: Long): FeedingRecord? {
        return feedDao.getFeedingRecordById(id)
    }

    override fun getAllFeedingRecords(propertyId: Long): Flow<List<FeedingRecord>> {
        return feedDao.getAllFeedingRecords(propertyId)
    }

    override fun getFeedingRecordsByDateRange(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Flow<List<FeedingRecord>> {
        return feedDao.getFeedingRecordsByDateRange(propertyId, startDate, endDate)
    }

    override fun getFeedingRecordsByFeed(propertyId: Long, feedId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Flow<List<FeedingRecord>> {
        return feedDao.getFeedingRecordsByFeed(propertyId, feedId, startDate, endDate)
    }

    override fun getFeedingRecordsByMonth(propertyId: Long, yearMonth: String): Flow<List<FeedingRecord>> {
        return feedDao.getFeedingRecordsByMonth(propertyId, yearMonth)
    }

    override suspend fun getTotalFeedCost(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Double? {
        return feedDao.getTotalFeedCost(propertyId, startDate, endDate)
    }

    override suspend fun getFeedingRecordsWithFeedDetails(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): List<FeedDao.FeedingRecordWithFeed> {
        return feedDao.getFeedingRecordsWithFeedDetails(propertyId, startDate, endDate)
    }
}