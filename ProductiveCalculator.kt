package com.leitegestor.domain.calculator

import com.leitegestor.data.database.entities.ProductionRecord
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

object ProductiveCalculator {

    /** Produção total diária */
    fun calculateDailyProduction(records: List<ProductionRecord>): BigDecimal {
        return records.sumOf { it.totalLiters }
    }

    /** Produção mensal */
    fun calculateMonthlyProduction(records: List<ProductionRecord>, yearMonth: YearMonth): BigDecimal {
        return records
            .filter { it.recordDate.year == yearMonth.year && it.recordDate.month == yearMonth.month }
            .sumOf { it.totalLiters }
    }

    /** Produção anual */
    fun calculateAnnualProduction(records: List<ProductionRecord>, year: Int): BigDecimal {
        return records
            .filter { it.recordDate.year == year }
            .sumOf { it.totalLiters }
    }

    /** Produção média por vaca em lactação */
    fun calculateAveragePerCow(totalDailyProduction: BigDecimal, lactatingCows: Int): BigDecimal {
        if (lactatingCows > 0) {
            totalDailyProduction / BigDecimal(lactatingCows)
        } else BigDecimal.ZERO
    }

    /** Produção anual por vaca (baseado em média diária) */
    fun calculateAnnualPerCow(dailyAverage: BigDecimal): BigDecimal {
        dailyAverage * BigDecimal(365)
    }

    /** Percentual de descarte */
    fun calculateDiscardPercentage(discardedLiters: BigDecimal, totalLiters: BigDecimal): BigDecimal {
        if (totalLiters > BigDecimal.ZERO) {
            (discardedLiters / totalLiters * BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO
    }

    /** Taxa de comercialização */
    fun calculateCommercializationRate(commercializedLiters: BigDecimal, totalLiters: BigDecimal): BigDecimal {
        if (totalLiters > BigDecimal.ZERO) {
            (commercializedLiters / totalLiters * BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO
    }

    /** Variação produtiva mensal (%) */
    fun calculateMonthlyVariation(current: BigDecimal, previous: BigDecimal): BigDecimal {
        if (previous > BigDecimal.ZERO) {
            ((current - previous) / previous * BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP)
        } else if (current > BigDecimal.ZERO) {
            BigDecimal.ONE.setScale(2, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO
    }

    /** Produção total por propriedade em período */
    fun calculateProductionByPeriod(
        records: List<ProductionRecord>,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal {
        records
            .filter { it.recordDate >= startDate && it.recordDate <= endDate }
            .sumOf { it.totalLiters }
    }

    /** Média diária em período */
    fun calculateAverageDailyInPeriod(
        records: List<ProductionRecord>,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal {
        val periodRecords = calculateProductionByPeriod(records, startDate, endDate)
        val days = startDate.until(endDate).plusDays(1).toInt()
        if (days > 0 && periodRecords > BigDecimal.ZERO) {
            periodRecords / BigDecimal(days)
        } else BigDecimal.ZERO
    }
}