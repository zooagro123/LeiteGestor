package com.leitegestor.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leitegestor.data.database.AppDatabase
import com.leitegestor.data.database.dao.*
import com.leitegestor.data.database.entities.*
import com.leitegestor.data.repository.*
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.util.*
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository,
    private val productionRepository: ProductionRepository,
    private val financialRepository: FinancialRepository,
    private val animalRepository: AnimalRepository,
    private val reproductionRepository: ReproductionRepository
) : ViewModel() {

    // State
    var activeProperty by mutableStateOf<Property?>(null)
        private set

    var todayProduction by mutableStateOf<BigDecimal>(BigDecimal.ZERO)
        private set

    var monthProduction by mutableStateOf<BigDecimal>(BigDecimal.ZERO)
        private set

    var averagePerCow by mutableStateOf<BigDecimal>(BigDecimal.ZERO)
        private set

    var lactatingCowsCount by mutableStateOf(0)
        private set

    var totalAnimals by mutableStateOf(0)
        private set

    var monthRevenue by mutableStateOf<BigDecimal>(BigDecimal.ZERO)
        private set

    var monthExpenses by mutableStateOf<BigDecimal>(BigDecimal.ZERO)
        private set

    var grossMargin by mutableStateOf<BigDecimal>(BigDecimal.ZERO)
        private set

    var costPerLiter by mutableStateOf<BigDecimal>(BigDecimal.ZERO)
        private set

    var economicResult by mutableStateOf<BigDecimal>(BigDecimal.ZERO)
        private set

    var pregnancyRate by mutableStateOf<BigDecimal>(BigDecimal.ZERO)
        private set

    var productionChartData by mutableStateOf<List<ChartDataPoint>>(emptyList())
        private set

    var revenueExpenseChartData by mutableStateOf<List<ChartDataPoint>>(emptyList())
        private set

    var costPerLiterChartData by mutableStateOf<List<ChartDataPoint>>(emptyList())
        private set

    var costCompositionData by mutableStateOf<List<CompositionData>>(emptyList())
        private set

    var herdEvolutionData by mutableStateOf<List<ChartDataPoint>>(emptyList())
        private set

    var avgPerCowChartData by mutableStateOf<List<ChartDataPoint>>(emptyList())
        private set

    var marginChartData by mutableStateOf<List<ChartDataPoint>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    data class ChartDataPoint(
        val label: String,
        val value: Double
    )

    data class CompositionData(
        val label: String,
        val value: Double,
        val color: Int
    )

    init {
        loadDashboard()
    }

    fun setActiveProperty(property: Property) {
        activeProperty = property
        loadDashboard()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            if (activeProperty == null) {
                propertyRepository.getAllActive().collect { properties ->
                    if (properties.isNotEmpty()) {
                        activeProperty = properties.first()
                    }
                    loadData()
                }
            } else {
                loadData()
            }
        }
    }

    private fun loadData() {
        activeProperty?.let { property ->
            val propertyId = property.id
            val today = LocalDate.now()
            val currentMonth = YearMonth.now()
            val startOfMonth = currentMonth.atDay(1)
            val endOfMonth = currentMonth.atEndOfMonth()

            // Production today
            productionRepository.getByDate(propertyId, today)?.let { record ->
                todayProduction = record.totalLiters
                if (record.cowsMilkedCount > 0) {
                    averagePerCow = record.averagePerCow
                }
                lactatingCowsCount = record.cowsMilkedCount
            }

            // Production this month
            productionRepository.getAggregatesByDateRange(propertyId, startOfMonth, endOfMonth)?.let { agg ->
                monthProduction = BigDecimal(agg.totalLiters ?: 0.0)
            }

            // Monthly aggregates for charts
            productionRepository.getMonthlyAggregates(propertyId)?.let { aggregates ->
                productionChartData = aggregates.map { ChartDataPoint(it.yearMonth, it.total) }
                avgPerCowChartData = aggregates.map { ChartDataPoint(it.yearMonth, it.avgDaily) }
            }

            // Animals
            animalRepository.countByStatus(propertyId, com.leitegestor.data.database.entities.AnimalStatus.ACTIVE)
                .also { totalAnimals = it }
            animalRepository.countByCategoryAndStatus(propertyId, com.leitegestor.data.database.entities.AnimalCategory.LACTATING_COW, com.leitegestor.data.database.entities.AnimalStatus.ACTIVE)
                .also { lactatingCowsCount = if (it > 0) it else lactatingCowsCount }

            // Financial - current month
            financialRepository.getSumByTypeAndDateRange(propertyId, com.leitegestor.data.database.entities.TransactionType.REVENUE, startOfMonth, endOfMonth)
                ?.let { monthRevenue = BigDecimal(it) }
            financialRepository.getSumByTypeAndDateRange(propertyId, com.leitegestor.data.database.entities.TransactionType.EXPENSE, startOfMonth, endOfMonth)
                ?.let { monthExpenses = BigDecimal(it) }

            // COE for gross margin
            financialRepository.getSumByClassificationAndDateRange(propertyId, com.leitegestor.data.database.entities.TransactionType.EXPENSE, com.leitegestor.data.database.entities.EconomicClassification.COE, startOfMonth, endOfMonth)
                ?.let { coe ->
                    grossMargin = monthRevenue - BigDecimal(coe)
                }

            // Expenses by category for composition
            financialRepository.getExpensesByCategory(propertyId, startOfMonth, endOfMonth)?.let { expenses ->
                costCompositionData = expenses.map { CompositionData(it.name, it.total, getCategoryColor(it.name)) }
            }

            // Financial charts (last 6 months)
            val sixMonthsAgo = currentMonth.minusMonths(5).atDay(1)
            financialRepository.getTransactionsByDateRange(propertyId, sixMonthsAgo, endOfMonth)?.let { transactions ->
                // Group by month for revenue/expense chart
                val byMonth = transactions.groupBy { YearMonth.from(it.transactionDate) }
                revenueExpenseChartData = (0..5).map { offset ->
                    val ym = currentMonth.minusMonths(offset)
                    val monthTransactions = byMonth[ym] ?: emptyList()
                    val revenue = monthTransactions.filter { it.type == com.leitegestor.data.database.entities.TransactionType.REVENUE }.sumOf { it.totalValue.toDouble() }
                    val expense = monthTransactions.filter { it.type == com.leitegestor.data.database.entities.TransactionType.EXPENSE }.sumOf { it.totalValue.toDouble() }
                    ChartDataPoint(ym.toString(), revenue - expense) // Net result
                }.reversed()
            }

            // Cost per Liter chart
            productionRepository.getMonthlyAggregates(propertyId)?.let { prodAggregates ->
                val prodByMonth = prodAggregates.associateBy { it.yearMonth }
                val financialByMonth = (0..5).map { offset ->
                    val ym = currentMonth.minusMonths(offset)
                    val start = ym.atDay(1)
                    val end = ym.atEndOfMonth()
                    val coe = financialRepository.getSumByClassificationAndDateRange(propertyId, com.leitegestor.data.database.entities.TransactionType.EXPENSE, com.leitegestor.data.database.entities.EconomicClassification.COE, start, end) ?: 0.0
                    val totalLiters = prodByMonth[ym.toString()]?.total ?: 0.0
                    val costPerL = if (totalLiters > 0) coe / totalLiters else 0.0
                    ChartDataPoint(ym.toString(), costPerL)
                }.reversed()
                costPerLiterChartData = financialByMonth
            }

            // Herd evolution - simplified
            herdEvolutionData = (0..5).map { offset ->
                val ym = currentMonth.minusMonths(offset)
                ChartDataPoint(ym.toString(), (totalAnimals * (1.0 + offset * 0.02)).toDouble()) // Placeholder
            }.reversed()

            // Margin chart
            marginChartData = (0..5).map { offset ->
                val ym = currentMonth.minusMonths(offset)
                val start = ym.atDay(1)
                val end = ym.atEndOfMonth()
                val rev = financialRepository.getSumByTypeAndDateRange(propertyId, com.leitegestor.data.database.entities.TransactionType.REVENUE, start, end) ?: 0.0
                val exp = financialRepository.getSumByTypeAndDateRange(propertyId, com.leitegestor.data.database.entities.TransactionType.EXPENSE, start, end) ?: 0.0
                ChartDataPoint(ym.toString(), rev - exp)
            }.reversed()

            // Reproductive indicators (last 12 months)
            val yearAgo = LocalDate.now().minusMonths(12)
            reproductionRepository.countServices(propertyId, com.leitegestor.data.database.entities.ReproductionEventType.ARTIFICIAL_INSEMINATION, yearAgo, LocalDate.now())
                .let { services ->
                    reproductionRepository.countConceptions(propertyId, com.leitegestor.data.database.entities.ReproductionEventType.ARTIFICIAL_INSEMINATION, com.leitegestor.data.database.entities.PregnancyResult.POSITIVE, yearAgo, LocalDate.now())
                        .let { conceptions ->
                            if (services > 0) {
                                pregnancyRate = (BigDecimal(conceptions) / BigDecimal(services) * BigDecimal(100)).setScale(1, BigDecimal.ROUND_HALF_UP)
                            }
                        }
                }

            // Cost per liter
            if (monthProduction > BigDecimal.ZERO) {
                val coe = financialRepository.getSumByClassificationAndDateRange(propertyId, com.leitegestor.data.database.entities.TransactionType.EXPENSE, com.leitegestor.data.database.entities.EconomicClassification.COE, startOfMonth, endOfMonth) ?: 0.0
                costPerLiter = (BigDecimal(coe) / monthProduction).setScale(2, BigDecimal.ROUND_HALF_UP)
            }

            // Economic result (simplified)
            economicResult = monthRevenue - monthExpenses

            isLoading = false
        } ?: run {
            isLoading = false
        }
    }

    private fun getCategoryColor(name: String): Int {
        return when {
            name.contains("Aliment", true) -> 0xFF1B5E20
            name.contains("Mão de obra", true) -> 0xFF2E7D32
            name.contains("Energia", true) -> 0xFFF57F17
            name.contains("Combust", true) -> 0xFFEF6C00
            name.contains("Medic", true) -> 0xFFC62828
            name.contains("Reprodu", true) -> 0xFF6A1B9A
            name.contains("Manuten", true) -> 0xFF37474F
            name.contains("Ordenha", true) -> 0xFF0D47A1
            name.contains("Impost", true) -> 0xFF4E342E
            name.contains("Arrenda", true) -> 0xFF5D4037
            name.contains("Assist", true) -> 0xFF1565C0
            name.contains("Admin", true) -> 0xFF455A64
            else -> 0xFF757575
        }
    }

    fun refresh() {
        loadDashboard()
    }
}