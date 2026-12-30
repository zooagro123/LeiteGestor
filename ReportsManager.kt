package com.leitegestor.presentation.reports

import androidx.core.content.ContextCompat
import com.leitegestor.data.database.AppDatabase
import com.leitegestor.data.database.dao.*
import com.leitegestor.data.database.entities.*
import com.leitegestor.presentation.ui.theme.Color
import com.leitegestor.presentation.viewmodel.DashboardViewModel.ChartDataPoint
import org.apache.poi.ss.usermodel.*
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import androidx.compose.ui.platform.LocalContext

class ReportsManager(private val context: android.content.Context) {

    private val db = AppDatabase.getInstance(context)
    private val decimalFormat = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale("pt", "BR")))

    // Set currency format
    decimalFormat.currency = java.util.Currency.getInstance("BRL")

    /** 1. Relatório Mensal de Produção */
    fun generateMonthlyProductionReport(propertyId: Long, yearMonth: YearMonth): File {
        val startDate = yearMonth.atDay(1)
        val endDate = yearMonth.atEndOfMonth()
        val property = db.propertyDao().getById(propertyId)!!

        val records = db.productionDao().getByDateRange(propertyId, startDate, endDate)!!
        val totalLiters = records.sumOf { it.totalLiters }
        val commercialized = records.sumOf { it.commercializedLiters }
        val internal = records.sumOf { it.internalUseLiters }
        val discarded = records.sumOf { it.discardedLiters }
        val avgCows = records.averageOf { it.cowsMilkedCount }
        val discardPct = if (totalLiters > 0) (discarded / totalLiters * 100).setScale(2) else BigDecimal.ZERO

        return createReportFile("Relatório_Producao_Mensal_${yearMonth}", {
            createMonthlyProductionSection(property, yearMonth, totalLiters, commercialized, internal, discarded, discardPct, avgCows, records)
        })
    }

    /** 2. Relatório Anual de Produção */
    fun generateAnnualProductionReport(propertyId: Long, year: Int): File {
        val startDate = LocalDate.of(year, 1, 1)
        val endDate = LocalDate.of(year, 12, 31)
        val property = db.propertyDao().getById(propertyId)!!

        val records = db.productionDao().getByDateRange(propertyId, startDate, endDate)!!
        val totalLiters = records.sumOf { it.totalLiters }
        val monthlyAvg = if (records.isNotEmpty()) (totalLiters / records.size) else BigDecimal.ZERO

        return createReportFile("Relatorio_Producao_Anual_$year", {
            createAnnualProductionSection(property, year, totalLiters, monthlyAvg, records)
        })
    }

    /** 3. Relatório de Rebanho */
    fun generateHerdReport(propertyId: Long): File {
        val property = db.propertyDao().getById(propertyId)!!
        val animals = db.animalDao().getAllByProperty(propertyId)!!

        val lactating = animals.count { it.category == AnimalCategory.LACTATING_COW && it.currentStatus == AnimalStatus.ACTIVE }
        val pregnant = animals.count { it.category in setOf(AnimalCategory.PREGNANT_HEIFER, AnimalCategory.PREGNANT_COW) && it.currentStatus == AnimalStatus.ACTIVE }
        val heifers = animals.count { it.category in setOf(AnimalCategory.HEIFER, AnimalCategory.PREGNANT_HEIFER) && it.currentStatus == AnimalStatus.ACTIVE }
        val calves = animals.count { it.category == AnimalCategory.CALF && it.currentStatus == AnimalStatus.ACTIVE }
        val total = animals.size

        val allLactations = db.lactationRecordDao().getLactationsByAnimal(animals.firstOrNull()?.id ?: 0L)!!

        return createReportFile("Relatorio_Rebanho_${property.name}", {
            createHerdSection(property, animals, lactating, pregnant, heifers, calves, total, allLactations)
        })
    }

    /** 4. Relatório Individual de Animais */
    fun generateAnimalReport(propertyId: Long, animalId: Long): File {
        val property = db.propertyDao().getById(propertyId)!!
        val animal = db.animalDao().getById(animalId)!!
        val lactations = db.lactationRecordDao().getLactationsByAnimal(animalId)!!
        val weights = db.healthDao().getWeightHistory(animalId)!!

        return createReportFile("Relatorio_Animal_${animal.identificationNumber}", {
            createAnimalSection(property, animal, lactations, weights)
        })
    }

    /** 5. Relatório Reprodutivo */
    fun generateReproductionReport(propertyId: Long, year: Int): File {
        val startDate = LocalDate.of(year, 1, 1)
        val endDate = LocalDate.of(year, 12, 31)
        val property = db.propertyDao().getById(propertyId)!!

        val events = db.reproductionDao().getByDateRange(propertyId, startDate, endDate)!!
        val totalServices = events.count { it.eventType == ReproductionEventType.ARTIFICIAL_INSEMINATION }
        val totalConceptions = events.count { it.eventType == ReproductionEventType.ARTIFICIAL_INSEMINATION && it.result == PregnancyResult.POSITIVE }
        val pregnancyRate = if (totalServices > 0) (totalConceptions.toDouble() / totalServices * 100).toInt() else 0
        calvingEvents = events.count { it.eventType == ReproductionEventType.CALVING }

        return createReportFile("Relatorio_Reprodutivo_$year", {
            createReproductionSection(property, events, totalServices, totalConceptions, pregnancyRate, calvingEvents)
        })
    }

    /** 6. Relatório Sanitário */
    fun generateHealthReport(propertyId: Long, year: Int): File {
        val startDate = LocalDate.of(year, 1, 1)
        val endDate = LocalDate.of(year, 12, 31)
        val property = db.propertyDao().getById(propertyId)!!

        val events = db.healthDao().getByDateRange(propertyId, startDate, endDate)!!
        val vaccinations = events.count { it.eventType == HealthEventType.VACCINATION }
        val dewormings = events.count { it.eventType == HealthEventType.DEWORMING }
        val treatments = events.count { it.eventType == HealthEventType.TREATMENT }

        return createReportFile("Relatorio_Sanitario_$year", {
            createHealthSection(property, events, vaccinations, dewormings, treatments)
        })
    }

    /** 7. Relatório de Alimentação */
    fun generateFeedingReport(propertyId: Long, year: Int): File {
        val startDate = LocalDate.of(year, 1, 1)
        val endDate = LocalDate.of(year, 12, 31)
        val property = db.propertyDao().getById(propertyId)!!

        val feeds = db.feedDao().getActiveByProperty(propertyId)!!
        val records = db.feedingRecordDao().getFeedingRecordsByDateRange(propertyId, startDate, endDate)!!

        val totalCost = records.sumOf { it.totalCost }
        val totalConsumed = records.sumOf { it.quantitySupplied - it.quantityLeftovers }

        return createReportFile("Relatorio_Alimentacao_$year", {
            createFeedingSection(property, feeds, records, totalCost, totalConsumed)
        })
    }

    /** 8. Relatório Financeiro */
    fun generateFinancialReport(propertyId: Long, year: Int): File {
        val startDate = LocalDate.of(year, 1, 1)
        val endDate = LocalDate.of(year, 12, 31)
        val property = db.propertyDao().getById(propertyId)!!

        val revenues = db.financialDao().getRevenuesByCategory(propertyId, startDate, endDate)!!
        val expenses = db.financialDao().getExpensesByCategory(propertyId, startDate, endDate)!!
        val investments = db.investmentDao().getActiveInvestments(propertyId)!!

        val totalRevenue = revenues.sumOf { it.total }
        val totalExpense = expenses.sumOf { it.total }
        val totalInvestment = investments.sumOf { it.acquisitionValue }

        return createReportFile("Relatorio_Financeiro_$year", {
            createFinancialSection(property, revenues, expenses, investments, totalRevenue, totalExpense, totalInvestment)
        })
    }

    /** 9. Demonstrativo COE, COT e CT */
    fun generateCOECTReport(propertyId: Long, year: Int): File {
        val startDate = LocalDate.of(year, 1, 1)
        val endDate = LocalDate.of(year, 12, 31)
        val property = db.propertyDao().getById(propertyId)!!

        val transactions = db.financialDao().getAllTransactions(propertyId)!!
        val investments = db.investmentDao().getActiveInvestments(propertyId)!!

        val coe = EconomicCalculator.calculateCOE(transactions, startDate, endDate)
        val cot = EconomicCalculator.calculateCOT(transactions, investments, BigDecimal.ZERO, startDate, endDate)
        val ct = EconomicCalculator.calculateCT(cot, BigDecimal("2000.00"), BigDecimal("500.00")) // opportunity costs

        return createReportFile("Demonstrativo_COE_COT_CT_$year", {
            createCOECTSection(property, coe, cot, ct, startDate, endDate)
        })
    }

    /** 10. Indicadores Econômicos */
    fun generateEconomicIndicatorsReport(propertyId: Long, year: Int): File {
        val startDate = LocalDate.of(year, 1, 1)
        val endDate = LocalDate.of(year, 12, 31)
        val property = db.propertyDao().getById(propertyId)!!

        val transactions = db.financialDao().getAllTransactions(propertyId)!!
        val productionRecords = db.productionDao().getByDateRange(propertyId, startDate, endDate)!!

        val revenue = productionRecords.sumOf { it.totalLiters * BigDecimal(3.50) } // assuming R$3.50/liter
        val coe = EconomicCalculator.calculateCOE(transactions, startDate, endDate)
        val cot = EconomicCalculator.calculateCOT(transactions, db.investmentDao().getActiveInvestments(propertyId), BigDecimal.ZERO, startDate, endDate)
        val ct = EconomicCalculator.calculateCT(cot, BigDecimal("2000.00"), BigDecimal("500.00"))

        val grossMargin = EconomicCalculator.calculateGrossMargin(revenue, coe)
        val operatingMargin = EconomicCalculator.calculateOperatingMargin(revenue, cot)
        val economicResult = EconomicCalculator.calculateEconomicResult(revenue, ct)
        val profitability = EconomicCalculator.calculateProfitability(economicResult, revenue)
        val costPerLiter = EconomicCalculator.calculateCostPerLiter(ct, productionRecords.sumOf { it.totalLiters })

        return createReportFile("Indicadores_Economicos_$year", {
            createEconomicIndicatorsSection(property, revenue, coe, ct, grossMargin, operatingMargin, economicResult, profitability, costPerLiter)
        })
    }

    /** 11. Indicadores Zootécnicos */
    fun generateZootechnicalIndicatorsReport(propertyId: Long, year: Int): File {
        val startDate = LocalDate.of(year, 1, 1)
        val endDate = LocalDate.of(year, 12, 31)
        val property = db.propertyDao().getById(propertyId)!!

        val productionRecords = db.productionDao().getByDateRange(propertyId, startDate, endDate)!!
        val animals = db.animalDao().getActiveByProperty(propertyId)!!
        val reproductionEvents = db.reproductionDao().getByDateRange(propertyId, startDate, endDate)!!

        val totalProduction = productionRecords.sumOf { it.totalLiters }
        val avgPerCow = if (animals.count { it.category == AnimalCategory.LACTATING_COW }) {
            totalProduction / animals.count { it.category == AnimalCategory.LACTATING_COW }
        } else BigDecimal.ZERO
        val discardPct = if (totalProduction > 0) (productionRecords.sumOf { it.discardedLiters } / totalProduction * 100).setScale(2) else BigDecimal.ZERO
        val conceptionRate = if (reproductionEvents.count { it.eventType == ReproductionEventType.ARTIFICIAL_INSEMINATION && it.result == PregnancyResult.POSITIVE }) {
            (reproductionEvents.count { it.eventType == ReproductionEventType.ARTIFICIAL_INSEMINATION && it.result == PregnancyResult.POSITIVE }.toDouble / reproductionEvents.count { it.eventType == ReproductionEventType.ARTIFICIAL_INSEMINATION } * 100).toInt()
        } else 0

        return createReportFile("Indicadores_Zootecnicos_$year", {
            createZootechnicalSection(property, totalProduction, avgPerCow, discardPct, conceptionRate, animals.size)
        })
    }

    /** 12. Relatório Gerencial Consolidado */
    fun generateConsolidatedReport(propertyId: Long, year: Int): File {
        val startDate = LocalDate.of(year, 1, 1)
        val endDate = LocalDate.of(year, 12, 31)
        val property = db.propertyDao().getById(propertyId)!!

        val productionRecords = db.productionDao().getByDateRange(propertyId, startDate, endDate)!!
        val transactions = db.financialDao().getAllTransactions(propertyId)!!
        val animals = db.animalDao().getActiveByProperty(propertyId)!!
        val reproductionEvents = db.reproductionDao().getByDateRange(propertyId, startDate, endDate)!!

        val totalLiters = productionRecords.sumOf { it.totalLiters }
        val totalRevenue = productionRecords.sumOf { it.totalLiters * BigDecimal("3.50") }
        val coe = EconomicCalculator.calculateCOE(transactions, startDate, endDate)
        val cot = EconomicCalculator.calculateCOT(transactions, db.investmentDao().getActiveInvestments(propertyId), BigDecimal.ZERO, startDate, endDate)
        val ct = EconomicCalculator.calculateCT(cot, BigDecimal("2000.00"), BigDecimal("500.00"))
        val grossMargin = EconomicCalculator.calculateGrossMargin(totalRevenue, coe)
        val operatingMargin = EconomicCalculator.calculateOperatingMargin(totalRevenue, cot)
        val economicResult = EconomicCalculator.calculateEconomicResult(totalRevenue, ct)
        val profitability = EconomicCalculator.calculateProfitability(economicResult, totalRevenue)
        val pregnancyRate = if (reproductionEvents.count { it.eventType == ReproductionEventType.ARTIFICIAL_INSEMINATION }) {
            (reproductionEvents.count { it.eventType == ReproductionEventType.ARTIFICIAL_INSEMINATION && it.result == PregnancyResult.POSITIVE }.toDouble / reproductionEvents.count { it.eventType == ReproductionEventType.ARTIFICIAL_INSEMINATION } * 100).toInt()
        } else 0
        val avgLitersPerCow = if (animals.count { it.category == AnimalCategory.LACTATING_COW }) totalProduction / animals.count { it.category == AnimalCategory.LACTATING_COW } else BigDecimal.ZERO

        return createReportFile("Relatorio_Gerencial_$year", {
            createConsolidatedSection(property, totalLiters, totalRevenue, coe, ct, grossMargin, operatingMargin, economicResult, profitability, avgLitersPerCow, animals.size, pregnancyRate)
        })
    }

    // Helper methods for creating report sections (simplified - would include tables/charts in real implementation)

    private fun createReportFile(filename: String, content: () -> Unit): File {
        val file = File(context.getExternalFilesDir(null), "$filename.xlsx")
        file.parentFile?.mkdirs()

        try {
            workbook = XSSFWorkbook()
            content()
            val fos = FileOutputStream(file)
            workbook.write(fos)
            fos.close()
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            return File(context.cacheDir, "$filename.txt")
        }
    }

    private lateinit var workbook: XSSFWorkbook

    // Section creation methods would be implemented with proper table/chart generation
    // These are placeholders for the full implementation

    private fun createMonthlyProductionSection(property: Property, yearMonth: YearMonth, totalLiters: BigDecimal, commercialized: BigDecimal, internal: BigDecimal, discarded: BigDecimal, discardPct: BigDecimal, avgCows: Double, records: List<ProductionRecord>) {
        // Table with monthly production data
    }

    private fun createAnnualProductionSection(property: Property, year: Int, totalLiters: BigDecimal, monthlyAvg: BigDecimal, records: List<ProductionRecord>) {
        // Annual production summary
    }

    private fun createHerdSection(property: Property, animals: List<Animal>, lactating: Int, pregnant: Int, heifers: Int, calves: Int, total: Int, allLactations: List<LactationRecord>) {
        // Herd summary with counts
    }

    private fun createAnimalSection(property: Property, animal: Animal, lactations: List<LactationRecord>, weights: List<AnimalWeightRecord>) {
        // Individual animal details
    }

    private fun createReproductionSection(property: Property, events: List<ReproductionEvent>, totalServices: Int, totalConceptions: Int, pregnancyRate: Int, calvingEvents: Int) {
        // Reproductive summary
    }

    private fun createHealthSection(property: Property, events: List<HealthEvent>, vaccinations: Int, dewormings: Int, treatments: Int) {
        // Health events summary
    }

    private fun createFeedingSection(property: Property, feeds: List<Feed>, records: List<FeedingRecord>, totalCost: BigDecimal, totalConsumed: BigDecimal) {
        // Feeding summary
    }

    private fun createFinancialSection(property: Property, revenues: List<CategorySum>, expenses: List<CategorySum>, investments: List<Investment>, totalRevenue: BigDecimal, totalExpense: BigDecimal, totalInvestment: BigDecimal) {
        // Financial summary
    }

    private fun createCOECTSection(property: Property, coe: BigDecimal, cot: BigDecimal, ct: BigDecimal, startDate: LocalDate, endDate: LocalDate) {
        // COE/COT/CT statement
    }

    private fun createEconomicIndicatorsSection(property: Property, revenue: BigDecimal, coe: BigDecimal, ct: BigDecimal, grossMargin: BigDecimal, operatingMargin: BigDecimal, economicResult: BigDecimal, profitability: BigDecimal, costPerLiter: BigDecimal) {
        // Economic indicators summary
    }

    private fun createZootechnicalSection(property: Property, totalProduction: BigDecimal, avgPerCow: BigDecimal, discardPct: BigDecimal, conceptionRate: Int, totalAnimals: Int) {
        // Zootechnical indicators summary
    }

    private fun createConsolidatedSection(property: Property, totalLiters: BigDecimal, totalRevenue: BigDecimal, coe: BigDecimal, ct: BigDecimal, grossMargin: BigDecimal, operatingMargin: BigDecimal, economicResult: BigDecimal, profitability: BigDecimal, avgLitersPerCow: BigDecimal, totalAnimals: Int, pregnancyRate: Int) {
        // Complete managerial report
    }
}