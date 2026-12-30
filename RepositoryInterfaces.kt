package com.leitegestor.data.repository

import com.leitegestor.data.database.entities.*
import kotlinx.coroutines.flow.Flow

interface PropertyRepository {
    suspend fun insert(property: Property): Long
    suspend fun update(property: Property)
    suspend fun delete(id: Long)
    suspend fun getById(id: Long): Property?
    suspend fun getByName(name: String): Property?
    fun getAllActive(): Flow<List<Property>>
    fun getAllArchived(): Flow<List<Property>>
    fun getAll(): Flow<List<Property>>
    suspend fun countActive(): Int
    suspend fun setArchived(id: Long, archived: Boolean)
}

interface AnimalRepository {
    suspend fun insert(animal: Animal): Long
    suspend fun update(animal: Animal)
    suspend fun delete(id: Long)
    suspend fun getById(id: Long): Animal?
    suspend fun getByIdentification(propertyId: Long, number: String): Animal?
    suspend fun getByEarTag(propertyId: Long, earTag: String): Animal?
    fun getByStatus(propertyId: Long, status: AnimalStatus): Flow<List<Animal>>
    fun getByCategoryAndStatus(propertyId: Long, category: AnimalCategory, status: AnimalStatus): Flow<List<Animal>>
    fun getActiveByProperty(propertyId: Long): Flow<List<Animal>>
    fun getAllByProperty(propertyId: Long): Flow<List<Animal>>
    suspend fun countByStatus(propertyId: Long, status: AnimalStatus): Int
    suspend fun countByCategoryAndStatus(propertyId: Long, category: AnimalCategory, status: AnimalStatus): Int
    fun getForReproduction(propertyId: Long): Flow<List<Animal>>
    fun getBySexAndStatus(propertyId: Long, sex: Sex): Flow<List<Animal>>

    // Lactation
    suspend fun insertLactation(lactation: LactationRecord): Long
    suspend fun updateLactation(lactation: LactationRecord)
    fun getLactationsByAnimal(animalId: Long): Flow<List<LactationRecord>>
    suspend fun getLactation(animalId: Long, number: Int): LactationRecord?
    suspend fun getCurrentLactation(animalId: Long): LactationRecord?
    suspend fun getLactationAtDate(animalId: Long, date: java.time.LocalDate): LactationRecord?
}

interface ProductionRepository {
    suspend fun insert(record: ProductionRecord): Long
    suspend fun update(record: ProductionRecord)
    suspend fun delete(id: Long)
    suspend fun getById(id: Long): ProductionRecord?
    suspend fun getByDate(propertyId: Long, date: java.time.LocalDate): ProductionRecord?
    fun getAllByProperty(propertyId: Long): Flow<List<ProductionRecord>>
    fun getByDateRange(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Flow<List<ProductionRecord>>
    fun getByMonth(propertyId: Long, yearMonth: String): Flow<List<ProductionRecord>>
    fun getByYear(propertyId: Long, year: String): Flow<List<ProductionRecord>>
    suspend fun getTotalByDate(propertyId: Long, date: java.time.LocalDate): Double?
    suspend fun getAggregatesByDateRange(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): ProductionDao.AggregatesResult?
    suspend fun getMonthlyAggregates(propertyId: Long): List<ProductionDao.MonthlyAggregate>
    suspend fun getYearlyAggregates(propertyId: Long): List<ProductionDao.YearlyAggregate>
}

interface FeedRepository {
    suspend fun insert(feed: Feed): Long
    suspend fun update(feed: Feed)
    suspend fun delete(id: Long)
    suspend fun getById(id: Long): Feed?
    fun getActiveByProperty(propertyId: Long): Flow<List<Feed>>
    fun getAllByProperty(propertyId: Long): Flow<List<Feed>>
    fun getByCategory(propertyId: Long, category: FeedCategory): Flow<List<Feed>>

    // Feeding Records
    suspend fun insertFeedingRecord(record: FeedingRecord): Long
    suspend fun updateFeedingRecord(record: FeedingRecord)
    suspend fun deleteFeedingRecord(id: Long)
    suspend fun getFeedingRecordById(id: Long): FeedingRecord?
    fun getAllFeedingRecords(propertyId: Long): Flow<List<FeedingRecord>>
    fun getFeedingRecordsByDateRange(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Flow<List<FeedingRecord>>
    fun getFeedingRecordsByFeed(propertyId: Long, feedId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Flow<List<FeedingRecord>>
    fun getFeedingRecordsByMonth(propertyId: Long, yearMonth: String): Flow<List<FeedingRecord>>
    suspend fun getTotalFeedCost(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Double?
    suspend fun getFeedingRecordsWithFeedDetails(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): List<FeedDao.FeedingRecordWithFeed>
}

interface FinancialRepository {
    // Categories
    suspend fun insertCategory(category: FinancialCategory): Long
    suspend fun updateCategory(category: FinancialCategory)
    suspend fun deleteCategory(id: Long)
    suspend fun getCategoryById(id: Long): FinancialCategory?
    fun getActiveCategoriesByProperty(propertyId: Long): Flow<List<FinancialCategory>>
    fun getAllCategoriesByProperty(propertyId: Long): Flow<List<FinancialCategory>>
    fun getCategoriesByType(propertyId: Long, type: TransactionType): Flow<List<FinancialCategory>>
    suspend fun getCategoriesByClassification(propertyId: Long, classification: EconomicClassification): List<FinancialCategory>

    // Transactions
    suspend fun insertTransaction(transaction: FinancialTransaction): Long
    suspend fun updateTransaction(transaction: FinancialTransaction)
    suspend fun deleteTransaction(id: Long)
    suspend fun getTransactionById(id: Long): FinancialTransaction?
    fun getAllTransactions(propertyId: Long): Flow<List<FinancialTransaction>>
    fun getTransactionsByDateRange(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Flow<List<FinancialTransaction>>
    fun getTransactionsByType(propertyId: Long, type: TransactionType): Flow<List<FinancialTransaction>>
    fun getTransactionsByCategory(propertyId: Long, categoryId: Long): Flow<List<FinancialTransaction>>
    fun getTransactionsByMonth(propertyId: Long, yearMonth: String): Flow<List<FinancialTransaction>>
    suspend fun getSumByTypeAndDateRange(propertyId: Long, type: TransactionType, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Double?
    suspend fun getSumByClassificationAndDateRange(propertyId: Long, type: TransactionType, classification: EconomicClassification, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Double?
    suspend fun getExpensesByCategory(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): List<FinancialDao.CategorySum>
    suspend fun getRevenuesByCategory(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): List<FinancialDao.CategorySum>
    fun getPendingTransactions(propertyId: Long, status: TransactionStatus): Flow<List<FinancialTransaction>>

    // Investments
    suspend fun insertInvestment(investment: Investment): Long
    suspend fun updateInvestment(investment: Investment)
    suspend fun deleteInvestment(id: Long)
    suspend fun getInvestmentById(id: Long): Investment?
    fun getActiveInvestments(propertyId: Long): Flow<List<Investment>>
    fun getAllInvestments(propertyId: Long): Flow<List<Investment>>
    suspend fun getTotalInvestedCapital(propertyId: Long): Double?
}

interface ReproductionRepository {
    suspend fun insert(event: ReproductionEvent): Long
    suspend fun update(event: ReproductionEvent)
    suspend fun delete(id: Long)
    suspend fun getById(id: Long): ReproductionEvent?
    fun getAllByProperty(propertyId: Long): Flow<List<ReproductionEvent>>
    fun getByDateRange(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Flow<List<ReproductionEvent>>
    fun getByAnimal(animalId: Long): Flow<List<ReproductionEvent>>
    fun getByAnimalAndType(animalId: Long, type: ReproductionEventType): Flow<List<ReproductionEvent>>
    fun getByType(propertyId: Long, type: ReproductionEventType): Flow<List<ReproductionEvent>>
    fun getByTypeAndResult(propertyId: Long, type: ReproductionEventType, result: PregnancyResult): Flow<List<ReproductionEvent>>
    fun getByMonth(propertyId: Long, yearMonth: String): Flow<List<ReproductionEvent>>
    suspend fun countServices(propertyId: Long, type: ReproductionEventType, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Int
    suspend fun countConceptions(propertyId: Long, type: ReproductionEventType, result: PregnancyResult, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Int
    suspend fun countPregnancyDiagnoses(propertyId: Long, result: PregnancyResult, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Int
    suspend fun getServicesInPeriod(propertyId: Long, type: ReproductionEventType, startDate: java.time.LocalDate, endDate: java.time.LocalDate): List<ReproductionEvent>
    suspend fun getPositiveDiagnoses(propertyId: Long, result: PregnancyResult): List<ReproductionEvent>
    suspend fun getCalvingsByAnimal(animalId: Long, type: ReproductionEventType): List<ReproductionEvent>
    suspend fun getPendingDiagnoses(propertyId: Long, type: ReproductionEventType, date: java.time.LocalDate): List<ReproductionEvent>
    suspend fun getUpcomingCalvings(propertyId: Long, types: List<ReproductionEventType>, startDate: java.time.LocalDate, endDate: java.time.LocalDate): List<ReproductionEvent>
}

interface HealthRepository {
    suspend fun insert(event: HealthEvent): Long
    suspend fun update(event: HealthEvent)
    suspend fun delete(id: Long)
    suspend fun getById(id: Long): HealthEvent?
    fun getAllByProperty(propertyId: Long): Flow<List<HealthEvent>>
    fun getByDateRange(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Flow<List<HealthEvent>>
    fun getByAnimal(animalId: Long): Flow<List<HealthEvent>>
    fun getByLot(propertyId: Long, lot: String): Flow<List<HealthEvent>>
    fun getByType(propertyId: Long, type: HealthEventType): Flow<List<HealthEvent>>
    fun getByMonth(propertyId: Long, yearMonth: String): Flow<List<HealthEvent>>
    fun getActiveWithdrawals(propertyId: Long, today: java.time.LocalDate): Flow<List<HealthEvent>>
    suspend fun getUpcomingWithdrawals(propertyId: Long, today: java.time.LocalDate, futureDate: java.time.LocalDate): List<HealthEvent>
    suspend fun getUpcomingInterventions(propertyId: Long, types: List<HealthEventType>, startDate: java.time.LocalDate, endDate: java.time.LocalDate): List<HealthEvent>

    // Weight Records
    suspend fun insertWeightRecord(record: AnimalWeightRecord): Long
    suspend fun updateWeightRecord(record: AnimalWeightRecord)
    suspend fun deleteWeightRecord(id: Long)
    fun getWeightHistory(animalId: Long): Flow<List<AnimalWeightRecord>>
    suspend fun getWeightHistoryAsc(animalId: Long): List<AnimalWeightRecord>
    suspend fun getLatestWeight(animalId: Long): AnimalWeightRecord?
}

interface SettingsRepository {
    suspend fun insert(setting: AppSettings)
    suspend fun update(setting: AppSettings)
    suspend fun delete(key: String)
    suspend fun getByKey(key: String): AppSettings?
    suspend fun getValue(key: String): String?
    fun getAll(): Flow<List<AppSettings>>
    suspend fun getActivePropertyId(): Long?
    suspend fun setActivePropertyId(value: Long)
}