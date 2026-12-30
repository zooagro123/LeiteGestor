package com.leitegestor.data.repository.impl

import com.leitegestor.data.database.dao.FinancialDao
import com.leitegestor.data.database.entities.EconomicClassification
import com.leitegestor.data.database.entities.FinancialCategory
import com.leitegestor.data.database.entities.FinancialTransaction
import com.leitegestor.data.database.entities.Investment
import com.leitegestor.data.database.entities.TransactionStatus
import com.leitegestor.data.database.entities.TransactionType
import com.leitegestor.data.repository.FinancialRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FinancialRepositoryImpl @Inject constructor(
    private val financialDao: FinancialDao
) : FinancialRepository {

    // Categories
    override suspend fun insertCategory(category: FinancialCategory): Long {
        return financialDao.insertCategory(category)
    }

    override suspend fun updateCategory(category: FinancialCategory) {
        financialDao.updateCategory(category)
    }

    override suspend fun deleteCategory(id: Long) {
        financialDao.deleteCategory(id)
    }

    override suspend fun getCategoryById(id: Long): FinancialCategory? {
        return financialDao.getCategoryById(id)
    }

    override fun getActiveCategoriesByProperty(propertyId: Long): Flow<List<FinancialCategory>> {
        return financialDao.getActiveCategoriesByProperty(propertyId)
    }

    override fun getAllCategoriesByProperty(propertyId: Long): Flow<List<FinancialCategory>> {
        return financialDao.getAllCategoriesByProperty(propertyId)
    }

    override fun getCategoriesByType(propertyId: Long, type: TransactionType): Flow<List<FinancialCategory>> {
        return financialDao.getCategoriesByType(propertyId, type)
    }

    override suspend fun getCategoriesByClassification(propertyId: Long, classification: EconomicClassification): List<FinancialCategory> {
        return financialDao.getCategoriesByClassification(propertyId, classification)
    }

    // Transactions
    override suspend fun insertTransaction(transaction: FinancialTransaction): Long {
        return financialDao.insertTransaction(transaction)
    }

    override suspend fun updateTransaction(transaction: FinancialTransaction) {
        financialDao.updateTransaction(transaction.copy(updatedAt = java.time.Instant.now()))
    }

    override suspend fun deleteTransaction(id: Long) {
        financialDao.deleteTransaction(id)
    }

    override suspend fun getTransactionById(id: Long): FinancialTransaction? {
        return financialDao.getTransactionById(id)
    }

    override fun getAllTransactions(propertyId: Long): Flow<List<FinancialTransaction>> {
        return financialDao.getAllTransactions(propertyId)
    }

    override fun getTransactionsByDateRange(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Flow<List<FinancialTransaction>> {
        return financialDao.getTransactionsByDateRange(propertyId, startDate, endDate)
    }

    override fun getTransactionsByType(propertyId: Long, type: TransactionType): Flow<List<FinancialTransaction>> {
        return financialDao.getTransactionsByType(propertyId, type)
    }

    override fun getTransactionsByCategory(propertyId: Long, categoryId: Long): Flow<List<FinancialTransaction>> {
        return financialDao.getTransactionsByCategory(propertyId, categoryId)
    }

    override fun getTransactionsByMonth(propertyId: Long, yearMonth: String): Flow<List<FinancialTransaction>> {
        return financialDao.getTransactionsByMonth(propertyId, yearMonth)
    }

    override suspend fun getSumByTypeAndDateRange(propertyId: Long, type: TransactionType, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Double? {
        return financialDao.getSumByTypeAndDateRange(propertyId, type, startDate, endDate)
    }

    override suspend fun getSumByClassificationAndDateRange(propertyId: Long, type: TransactionType, classification: EconomicClassification, startDate: java.time.LocalDate, endDate: java.time.LocalDate): Double? {
        return financialDao.getSumByClassificationAndDateRange(propertyId, type, classification, startDate, endDate)
    }

    override suspend fun getExpensesByCategory(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): List<FinancialDao.CategorySum> {
        return financialDao.getExpensesByCategory(propertyId, startDate, endDate)
    }

    override suspend fun getRevenuesByCategory(propertyId: Long, startDate: java.time.LocalDate, endDate: java.time.LocalDate): List<FinancialDao.CategorySum> {
        return financialDao.getRevenuesByCategory(propertyId, startDate, endDate)
    }

    override fun getPendingTransactions(propertyId: Long, status: TransactionStatus): Flow<List<FinancialTransaction>> {
        return financialDao.getPendingTransactions(propertyId, status)
    }

    // Investments
    override suspend fun insertInvestment(investment: Investment): Long {
        return financialDao.insertInvestment(investment)
    }

    override suspend fun updateInvestment(investment: Investment) {
        financialDao.updateInvestment(investment.copy(updatedAt = java.time.Instant.now()))
    }

    override suspend fun deleteInvestment(id: Long) {
        financialDao.deleteInvestment(id)
    }

    override suspend fun getInvestmentById(id: Long): Investment? {
        return financialDao.getInvestmentById(id)
    }

    override fun getActiveInvestments(propertyId: Long): Flow<List<Investment>> {
        return financialDao.getActiveInvestments(propertyId)
    }

    override fun getAllInvestments(propertyId: Long): Flow<List<Investment>> {
        return financialDao.getAllInvestments(propertyId)
    }

    override suspend fun getTotalInvestedCapital(propertyId: Long): Double? {
        return financialDao.getTotalInvestedCapital(propertyId)
    }
}