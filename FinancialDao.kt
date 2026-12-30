package com.leitegestor.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.leitegestor.data.database.entities.FinancialCategory
import com.leitegestor.data.database.entities.FinancialTransaction
import com.leitegestor.data.database.entities.Investment
import com.leitegestor.data.database.entities.TransactionType
import com.leitegestor.data.database.entities.EconomicClassification
import java.time.LocalDate

@Dao
interface FinancialDao {

    // Financial Categories
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: FinancialCategory): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllCategories(categories: List<FinancialCategory>): List<Long>

    @Update
    suspend fun updateCategory(category: FinancialCategory): Int

    @Query("DELETE FROM financial_categories WHERE id = :id")
    suspend fun deleteCategory(id: Long): Int

    @Query("SELECT * FROM financial_categories WHERE id = :id")
    suspend fun getCategoryById(id: Long): FinancialCategory?

    @Query("SELECT * FROM financial_categories WHERE propertyId = :propertyId AND isActive = 1 ORDER BY type, displayOrder, name ASC")
    fun getActiveCategoriesByProperty(propertyId: Long): Flow<List<FinancialCategory>>

    @Query("SELECT * FROM financial_categories WHERE propertyId = :propertyId ORDER BY type, displayOrder, name ASC")
    fun getAllCategoriesByProperty(propertyId: Long): Flow<List<FinancialCategory>>

    @Query("SELECT * FROM financial_categories WHERE propertyId = :propertyId AND type = :type AND isActive = 1 ORDER BY displayOrder, name ASC")
    fun getCategoriesByType(propertyId: Long, type: TransactionType): Flow<List<FinancialCategory>>

    @Query("SELECT * FROM financial_categories WHERE propertyId = :propertyId AND economicClassification = :classification AND isActive = 1")
    suspend fun getCategoriesByClassification(propertyId: Long, classification: EconomicClassification): List<FinancialCategory>

    // Financial Transactions
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: FinancialTransaction): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTransactions(transactions: List<FinancialTransaction>): List<Long>

    @Update
    suspend fun updateTransaction(transaction: FinancialTransaction): Int

    @Query("DELETE FROM financial_transactions WHERE id = :id")
    suspend fun deleteTransaction(id: Long): Int

    @Query("SELECT * FROM financial_transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): FinancialTransaction?

    @Query("SELECT * FROM financial_transactions WHERE propertyId = :propertyId ORDER BY transactionDate DESC, createdAt DESC")
    fun getAllTransactions(propertyId: Long): Flow<List<FinancialTransaction>>

    @Query("SELECT * FROM financial_transactions WHERE propertyId = :propertyId AND transactionDate BETWEEN :startDate AND :endDate ORDER BY transactionDate DESC")
    fun getTransactionsByDateRange(propertyId: Long, startDate: LocalDate, endDate: LocalDate): Flow<List<FinancialTransaction>>

    @Query("SELECT * FROM financial_transactions WHERE propertyId = :propertyId AND type = :type ORDER BY transactionDate DESC")
    fun getTransactionsByType(propertyId: Long, type: TransactionType): Flow<List<FinancialTransaction>>

    @Query("SELECT * FROM financial_transactions WHERE propertyId = :propertyId AND categoryId = :categoryId ORDER BY transactionDate DESC")
    fun getTransactionsByCategory(propertyId: Long, categoryId: Long): Flow<List<FinancialTransaction>>

    @Query("SELECT * FROM financial_transactions WHERE propertyId = :propertyId AND strftime('%Y-%m', transactionDate) = :yearMonth ORDER BY transactionDate ASC")
    fun getTransactionsByMonth(propertyId: Long, yearMonth: String): Flow<List<FinancialTransaction>>

    @Query("SELECT SUM(totalValue) FROM financial_transactions WHERE propertyId = :propertyId AND type = :type AND transactionDate BETWEEN :startDate AND :endDate")
    suspend fun getSumByTypeAndDateRange(propertyId: Long, type: TransactionType, startDate: LocalDate, endDate: LocalDate): Double?

    @Query("SELECT SUM(totalValue) FROM financial_transactions WHERE propertyId = :propertyId AND type = :type AND economicClassification = :classification AND transactionDate BETWEEN :startDate AND :endDate")
    suspend fun getSumByClassificationAndDateRange(propertyId: Long, type: TransactionType, classification: EconomicClassification, startDate: LocalDate, endDate: LocalDate): Double?

    @Query("SELECT fc.name, fc.economicClassification, SUM(ft.totalValue) as total FROM financial_transactions ft JOIN financial_categories fc ON ft.categoryId = fc.id WHERE ft.propertyId = :propertyId AND ft.type = :type AND ft.transactionDate BETWEEN :startDate AND :endDate GROUP BY fc.id, fc.name, fc.economicClassification ORDER BY total DESC")
    suspend fun getExpensesByCategory(propertyId: Long, startDate: LocalDate, endDate: LocalDate): List<CategorySum>

    @Query("SELECT fc.name, SUM(ft.totalValue) as total FROM financial_transactions ft JOIN financial_categories fc ON ft.categoryId = fc.id WHERE ft.propertyId = :propertyId AND ft.type = :type AND ft.transactionDate BETWEEN :startDate AND :endDate GROUP BY fc.id, fc.name ORDER BY total DESC")
    suspend fun getRevenuesByCategory(propertyId: Long, startDate: LocalDate, endDate: LocalDate): List<CategorySum>

    @Query("SELECT * FROM financial_transactions WHERE propertyId = :propertyId AND status = :status ORDER BY transactionDate ASC")
    fun getPendingTransactions(propertyId: Long, status: com.leitegestor.data.database.entities.TransactionStatus): Flow<List<FinancialTransaction>>

    // Investments
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertInvestment(investment: Investment): Long

    @Update
    suspend fun updateInvestment(investment: Investment): Int

    @Query("DELETE FROM investments WHERE id = :id")
    suspend fun deleteInvestment(id: Long): Int

    @Query("SELECT * FROM investments WHERE id = :id")
    suspend fun getInvestmentById(id: Long): Investment?

    @Query("SELECT * FROM investments WHERE propertyId = :propertyId AND isActive = 1 ORDER BY acquisitionDate DESC")
    fun getActiveInvestments(propertyId: Long): Flow<List<Investment>>

    @Query("SELECT * FROM investments WHERE propertyId = :propertyId ORDER BY acquisitionDate DESC")
    fun getAllInvestments(propertyId: Long): Flow<List<Investment>>

    @Query("SELECT SUM(acquisitionValue) FROM investments WHERE propertyId = :propertyId AND isActive = 1")
    suspend fun getTotalInvestedCapital(propertyId: Long): Double?

    data class CategorySum(
        val name: String,
        val economicClassification: EconomicClassification?,
        val total: Double
    ) {
        constructor(name: String, total: Double) : this(name, null, total)
    }
}