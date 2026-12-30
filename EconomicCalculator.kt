package com.leitegestor.domain.calculator

import com.leitegestor.data.database.entities.EconomicClassification
import com.leitegestor.data.database.entities.FinancialCategory
import com.leitegestor.data.database.entities.FinancialTransaction
import com.leitegestor.data.database.entities.TransactionType
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

object EconomicCalculator {

    /** COE - Custo Operacional Efetivo: soma dos desembolsos operacionais */
    fun calculateCOE(
        transactions: List<FinancialTransaction>,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal {
        val expenses = transactions.filter {
            it.type == TransactionType.EXPENSE &&
                it.transactionDate >= startDate &&
                it.transactionDate <= endDate &&
                it.economicClassification == EconomicClassification.COE &&
                !it.isOpportunityCost
        }
        return expenses.sumOf { it.totalValue }
    }

    /** COT - Custo Operacional Total: COE + depreciações + remuneração mão de obra familiar */
    fun calculateCOT(
        transactions: List<FinancialTransaction>,
        investments: List<com.leitegestor.data.database.entities.Investment>,
        familyLaborValue: BigDecimal,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal {
        val coe = calculateCOE(transactions, startDate, endDate)
        val depreciations = calculateDepreciations(investments, startDate, endDate)
        val familyLabor = calculateFamilyLabor(transactions, startDate, endDate)
        return coe + depreciations + familyLabor
    }

    /** CT - Custo Total: COT + custos de oportunidade */
    fun calculateCT(
        cot: BigDecimal,
        opportunityCapital: BigDecimal,
        opportunityLand: BigDecimal
    ): BigDecimal {
        cot + opportunityCapital + opportunityLand
    }

    /** Depreciação anual total */
    fun calculateDepreciations(
        investments: List<com.leitegestor.data.database.entities.Investment>,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal {
        investments
            .filter { it.isActive }
            .map { calculateAnnualDepreciation(it) }
            .reduce(BigDecimal.ZERO) { acc, it -> acc + it }
    }

    /** Depreciação anual de um investimento (Straight Line por padrão) */
    fun calculateAnnualDepreciation(investment: com.leitegestor.data.database.entities.Investment): BigDecimal {
        val acquisitionValue = investment.acquisitionValue
        val residualValue = investment.residualValue
        val usefulLife = investment.usefulLifeYears
        val method = investment.depreciationMethod

        return when (method) {
            DepreciationMethod.STRAIGHT_LINE -> if (usefulLife > 0) {
                ((acquisitionValue - residualValue) / BigDecimal(usefulLife)).setScale(2, BigDecimal.ROUND_HALF_UP)
            } else BigDecimal.ZERO

            DepreciationMethod.DECLINING_BALANCE -> if (usefulLife > 0) {
                // Simplified: double declining balance first year
                (acquisitionValue * (BigDecimal(2) / BigDecimal(usefulLife))).setScale(2, BigDecimal.ROUND_HALF_UP)
            } else BigDecimal.ZERO

            DepreciationMethod.UNITS_OF_PRODUCTION -> BigDecimal.ZERO // Needs production data

            else -> BigDecimal.ZERO
        }
    }

    /** Mão de obra familiar nos lançamentos */
    fun calculateFamilyLabor(
        transactions: List<FinancialTransaction>,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal {
        val laborTransactions = transactions.filter {
            it.economicClassification == EconomicClassification.FAMILY_LABOR &&
                it.transactionDate >= startDate &&
                it.transactionDate <= endDate
        }
        return laborTransactions.sumOf { it.totalValue }
    }

    /** Margem Bruta: Receita Bruta - COE */
    fun calculateGrossMargin(
        grossRevenue: BigDecimal,
        coe: BigDecimal
    ): BigDecimal {
        grossRevenue - coe
    }

    /** Margem Líquida Operacional: Receita Bruta - COT */
    fun calculateOperatingMargin(
        grossRevenue: BigDecimal,
        cot: BigDecimal
    ): BigDecimal {
        grossRevenue - cot
    }

    /** Resultado Econômico: Receita Bruta - CT */
    fun calculateEconomicResult(
        grossRevenue: BigDecimal,
        ct: BigDecimal
    ): BigDecimal {
        grossRevenue - ct
    }

    /** Rentabilidade: (Resultado Econômico / Receita Bruta) × 100 */
    fun calculateProfitability(
        economicResult: BigDecimal,
        grossRevenue: BigDecimal
    ): BigDecimal {
        if (grossRevenue > BigDecimal.ZERO) {
            (economicResult / grossRevenue * BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO
    }

    /** Rentabilidade sobre o Capital Investido */
    fun calculateROI(
        economicResult: BigDecimal,
        investedCapital: BigDecimal
    ): BigDecimal {
        if (investedCapital > BigDecimal.ZERO) {
            (economicResult / investedCapital * BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO
    }

    /** Ponto de Equilíbrio em litros: Custos fixos / (Preço venda - Custo variável) */
    fun calculateBreakEvenPoint(
        fixedCosts: BigDecimal,
        pricePerLiter: BigDecimal,
        variableCostPerLiter: BigDecimal
    ): BigDecimal {
        if (pricePerLiter > variableCostPerLiter) {
            fixedCosts / (pricePerLiter - variableCostPerLiter)
        } else BigDecimal.ZERO
    }

    /** Preço médio recebido: Receita com venda de leite / litros comercializados */
    fun calculateAverageMilkPrice(
        milkRevenue: BigDecimal,
        commercializedLiters: BigDecimal
    ): BigDecimal {
        if (commercializedLiters > BigDecimal.ZERO) {
            milkRevenue / commercializedLiters
        } else BigDecimal.ZERO
    }

    /** Custo operacional por litro */
    fun calculateCostPerLiter(
        totalCost: BigDecimal,
        totalLiters: BigDecimal
    ): BigDecimal {
        if (totalLiters > BigDecimal.ZERO) {
            totalCost / totalLiters
        } else BigDecimal.ZERO
    }

    /** Custo total por litro */
    fun calculateTotalCostPerLiter(
        ct: BigDecimal,
        totalLiters: BigDecimal
    ): BigDecimal {
        if (totalLiters > BigDecimal.ZERO) {
            ct / totalLiters
        } else BigDecimal.ZERO
    }

    /** Margem por litro */
    fun calculateMarginPerLiter(
        grossRevenue: BigDecimal,
        totalCost: BigDecimal,
        totalLiters: BigDecimal
    ): BigDecimal {
        if (totalLiters > BigDecimal.ZERO) {
            (grossRevenue / totalLiters - totalCost / totalLiters).setScale(2, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO
    }

    /** Receita por hectare */
    fun calculateRevenuePerHectare(
        grossRevenue: BigDecimal,
        dairyHectares: BigDecimal
    ): BigDecimal {
        if (dairyHectares > BigDecimal.ZERO) {
            grossRevenue / dairyHectares
        } else BigDecimal.ZERO
    }

    /** Resultado por hectare */
    fun calculateResultPerHectare(
        economicResult: BigDecimal,
        dairyHectares: BigDecimal
    ): BigDecimal {
        if (dairyHectares > BigDecimal.ZERO) {
            economicResult / dairyHectares
        } else BigDecimal.ZERO
    }

    /** Participação percentual de categoria de despesa */
    fun calculateExpenseParticipation(
        categoryTotal: BigDecimal,
        totalExpenses: BigDecimal
    ): BigDecimal {
        if (totalExpenses > BigDecimal.ZERO) {
            (categoryTotal / totalExpenses * BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO
    }

    /** Custo alimentar por litro */
    fun calculateFeedCostPerLiter(
        feedCost: BigDecimal,
        totalLiters: BigDecimal
    ): BigDecimal {
        if (totalLiters > BigDecimal.ZERO) {
            feedCost / totalLiters
        } else BigDecimal.ZERO
    }
}