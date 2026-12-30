package com.leitegestor.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leitegestor.data.database.entities.Feed
import com.leitegestor.data.database.entities.FeedCategory
import com.leitegestor.data.database.entities.FeedingRecord
import com.leitegestor.data.repository.FeedRepository
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val feedRepository: FeedRepository
) : ViewModel() {

    // Feeds State
    var feeds by mutableStateOf<List<Feed>>(emptyList())
        private set

    var filteredFeeds by mutableStateOf<List<Feed>>(emptyList())
        private set

    var feedsLoading by mutableStateOf(false)
        private set

    var feedsError by mutableStateOf<String?>(null)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedCategory by mutableStateOf<FeedCategory?>(null)
        private set

    var showOnlyActive by mutableStateOf(true)
        private set

    var currentPropertyId by mutableStateOf<Long>(0)
        private set

    // Feeding Records State
    var feedingRecords by mutableStateOf<List<FeedingRecord>>(emptyList())
        private set

    var feedingRecordsLoading by mutableStateOf(false)
        private set

    var feedingRecordsError by mutableStateOf<String?>(null)
        private set

    var selectedDateRange by mutableStateOf<DateRange>(DateRange.thisMonth())
        private set

    init {
        observeFeeds()
    }

    fun setPropertyId(propertyId: Long) {
        currentPropertyId = propertyId
        observeFeeds()
        observeFeedingRecords()
    }

    private fun observeFeeds() {
        if (currentPropertyId == 0L) return
        feedsLoading = true
        viewModelScope.launch {
            feedRepository.getAllByProperty(currentPropertyId).collect { list ->
                feeds = list
                applyFeedFilters()
                feedsLoading = false
            }
        }
    }

    private fun observeFeedingRecords() {
        if (currentPropertyId == 0L) return
        feedingRecordsLoading = true
        viewModelScope.launch {
            val startDate = selectedDateRange.startDate
            val endDate = selectedDateRange.endDate
            feedRepository.getFeedingRecordsByDateRange(currentPropertyId, startDate, endDate).collect { list ->
                feedingRecords = list
                feedingRecordsLoading = false
            }
        }
    }

    private fun applyFeedFilters() {
        var result = feeds

        if (showOnlyActive) {
            result = result.filter { it.isActive }
        }

        if (searchQuery.isNotBlank()) {
            val query = searchQuery.lowercase()
            result = result.filter { feed ->
                feed.name.lowercase().contains(query)
            }
        }

        if (selectedCategory != null) {
            result = result.filter { it.category == selectedCategory }
        }

        filteredFeeds = result.sortedBy { it.category.ordinal }.thenBy { it.name }
    }

    fun setSearchQuery(query: String) {
        searchQuery = query
        applyFeedFilters()
    }

    fun setCategoryFilter(category: FeedCategory?) {
        selectedCategory = category
        applyFeedFilters()
    }

    fun setShowOnlyActive(show: Boolean) {
        showOnlyActive = show
        applyFeedFilters()
    }

    fun clearFeedFilters() {
        searchQuery = ""
        selectedCategory = null
        showOnlyActive = true
        applyFeedFilters()
    }

    fun setDateRange(range: DateRange) {
        selectedDateRange = range
        observeFeedingRecords()
    }

    // Feed CRUD
    suspend fun createFeed(feed: Feed): Long {
        feedsLoading = true
        feedsError = null
        return try {
            val id = feedRepository.insert(feed)
            id
        } catch (e: Exception) {
            feedsError = "Erro ao criar alimento: ${e.message}"
            throw e
        } finally {
            feedsLoading = false
        }
    }

    suspend fun updateFeed(feed: Feed) {
        feedsLoading = true
        feedsError = null
        try {
            feedRepository.updateFeed(feed.copy(updatedAt = java.time.Instant.now()))
        } catch (e: Exception) {
            feedsError = "Erro ao atualizar alimento: ${e.message}"
            throw e
        } finally {
            feedsLoading = false
        }
    }

    suspend fun deleteFeed(id: Long) {
        feedsLoading = true
        feedsError = null
        try {
            feedRepository.delete(id)
        } catch (e: Exception) {
            feedsError = "Erro ao excluir alimento: ${e.message}"
            throw e
        } finally {
            feedsLoading = false
        }
    }

    fun getFeedById(id: Long): Feed? {
        return feeds.find { it.id == id }
    }

    // Feeding Records CRUD
    suspend fun createFeedingRecord(record: FeedingRecord): Long {
        feedingRecordsLoading = true
        feedingRecordsError = null
        return try {
            val id = feedRepository.insertFeedingRecord(record)
            id
        } catch (e: Exception) {
            feedingRecordsError = "Erro ao registrar consumo: ${e.message}"
            throw e
        } finally {
            feedingRecordsLoading = false
        }
    }

    suspend fun updateFeedingRecord(record: FeedingRecord) {
        feedingRecordsLoading = true
        feedingRecordsError = null
        try {
            feedRepository.updateFeedingRecord(record.copy(updatedAt = java.time.Instant.now()))
        } catch (e: Exception) {
            feedingRecordsError = "Erro ao atualizar consumo: ${e.message}"
            throw e
        } finally {
            feedingRecordsLoading = false
        }
    }

    suspend fun deleteFeedingRecord(id: Long) {
        feedingRecordsLoading = true
        feedingRecordsError = null
        try {
            feedRepository.deleteFeedingRecord(id)
        } catch (e: Exception) {
            feedingRecordsError = "Erro ao excluir consumo: ${e.message}"
            throw e
        } finally {
            feedingRecordsLoading = false
        }
    }

    fun getFeedingRecordById(id: Long): FeedingRecord? {
        return feedingRecords.find { it.id == id }
    }

    // Indicators
    suspend fun getTotalFeedCost(startDate: LocalDate, endDate: LocalDate): BigDecimal {
        val cost = feedRepository.getTotalFeedCost(currentPropertyId, startDate, endDate)
        return java.math.BigDecimal(cost ?: 0.0)
    }

    suspend fun getFeedingRecordsWithDetails(startDate: LocalDate, endDate: LocalDate): List<FeedRepository.FeedRecordWithFeed> {
        return feedRepository.getFeedingRecordsWithFeedDetails(currentPropertyId, startDate, endDate)
    }

    data class DateRange(
        val startDate: LocalDate,
        val endDate: LocalDate,
        val label: String
    ) {
        companion object {
            fun today(): DateRange {
                val today = LocalDate.now()
                return DateRange(today, today, "Hoje")
            }

            fun thisMonth(): DateRange {
                val now = LocalDate.now()
                return DateRange(now.withDayOfMonth(1), now.withDayOfMonth(now.lengthOfMonth()), "Mês Atual")
            }

            fun lastMonth(): DateRange {
                val lastMonth = LocalDate.now().minusMonths(1)
                return DateRange(lastMonth.withDayOfMonth(1), lastMonth.withDayOfMonth(lastMonth.lengthOfMonth()), "Mês Anterior")
            }

            fun thisYear(): DateRange {
                val now = LocalDate.now()
                return DateRange(now.withDayOfYear(1), now.withDayOfYear(now.lengthOfYear()), "Ano Atual")
            }

            fun custom(start: LocalDate, end: LocalDate): DateRange {
                return DateRange(start, end, "Personalizado")
            }
        }
    }
}