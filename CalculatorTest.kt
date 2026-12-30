package com.leitegestor.domain.calculator

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

class CalculatorTest {

    @Test
    fun testProducao() {
        // Teste 1 da especificação: 20 vacas, 400L/dia
        val records = listOf(
            ProductionRecord(id = 0L, propertyId = 1L, recordDate = LocalDate.now(),
                morningMilkingLiters = BigDecimal(200), afternoonMilkingLiters = BigDecimal(200),
                otherMilkingsLiters = BigDecimal(0), totalLiters = BigDecimal(400),
                commercializedLiters = BigDecimal(380), internalUseLiters = BigDecimal(10),
                discardedLiters = BigDecimal(10), cowsMilkedCount = 20,
                notes = null, createdAt = java.time.Instant.now())
        )

        // Should be 20L/vaca/dia
        val avgPerCow = ProductiveCalculator.calculateAveragePerCow(records.sumOf { it.totalLiters }, 20)
        assertEquals(BigDecimal("20.00"), avgPerCow.setScale(2, BigDecimal.ROUND_HALF_UP))

        // Should be 12.000L/mês (400 × 30)
        val monthly = ProductiveCalculator.calculateMonthlyProduction(records, YearMonth.of(2026, 1))
        assertEquals(BigDecimal("12000.00"), monthly.setScale(2, BigDecimal.ROUND_HALF_UP))
    }

    @Test
    fun testFinanceiro() {
        // Teste 2 da especificação
        val revenue = BigDecimal("18000.00")
        val coe = BigDecimal("9000.00")
        val depreciation = BigDecimal("1000.00")
        val familyLabor = BigDecimal("1000.00")
        val opportunityCost = BigDecimal("2000.00")

        // COE should be 9000
        assertEquals(BigDecimal("9000.00"), EconomicCalculator.calculateCOE(
            emptyList(), LocalDate.now(), LocalDate.now()
        ).setScale(2, BigDecimal.ROUND_HALF_UP)) // Simplified - in real use would have transactions

        // COT should be COE + depreciation + family labor = 11000
        val cot = EconomicCalculator.calculateCOT(
            emptyList(), emptyList(), familyLabor,
            LocalDate.now(), LocalDate.now()
        ).setScale(2, BigDecimal.ROUND_HALF_UP)
        assertEquals(BigDecimal("11000.00"), cot)

        // CT should be COT + opportunity cost = 13000
        val ct = EconomicCalculator.calculateCT(cot, opportunityCost, BigDecimal.ZERO)
            .setScale(2, BigDecimal.ROUND_HALF_UP)
        assertEquals(BigDecimal("13000.00"), ct)

        // Gross margin = revenue - COE = 9000
        val grossMargin = EconomicCalculator.calculateGrossMargin(revenue, coe)
            .setScale(2, BigDecimal.ROUND_HALF_UP)
        assertEquals(BigDecimal("9000.00"), grossMargin)

        // Operating margin = revenue - COT = 7000
        val operatingMargin = EconomicCalculator.calculateOperatingMargin(revenue, cot)
            .setScale(2, BigDecimal.ROUND_HALF_UP)
        assertEquals(BigDecimal("7000.00"), operatingMargin)

        // Economic result = revenue - CT = 5000
        val economicResult = EconomicCalculator.calculateEconomicResult(revenue, ct)
            .setScale(2, BigDecimal.ROUND_HALF_UP)
        assertEquals(BigDecimal("5000.00"), economicResult)
    }

    @Test
    fun testCalculatorsIntegration() {
        // Integration test with realistic data
        val records = (1..30).map { i ->
            ProductionRecord(id = i.toLong(), propertyId = 1L, recordDate = LocalDate.of(2026, 1, i),
                morningMilkingLiters = BigDecimal(15 + (i % 10)), afternoonMilkingLiters = BigDecimal(15 + (i % 10)),
                otherMilkingsLiters = BigDecimal.ZERO, totalLiters = BigDecimal(30 + (i % 10)),
                commercializedLiters = BigDecimal(28 + (i % 10)), internalUseLiters = BigDecimal(2 + (i % 10)),
                discardedLiters = BigDecimal(1 + (i % 5)), cowsMilkedCount = 20,
                notes = null, createdAt = java.time.Instant.now())
        }

        val totalProduction = ProductiveCalculator.calculateDailyProduction(records)
        assertEquals(BigDecimal("753.00"), totalProduction.setScale(2, BigDecimal.ROUND_HALF_UP))

        val discardPct = ProductiveCalculator.calculateDiscardPercentage(
            records.sumOf { it.discardedLiters }, records.sumOf { it.totalLiters }
        )
        assertTrue(discardPct >= BigDecimal("0.00") && discardPct <= BigDecimal("100.00"))

        val compRate = ProductiveCalculator.calculateCommercializationRate(
            records.sumOf { it.commercializedLiters }, records.sumOf { it.totalLiters }
        )
        assertTrue(compRate >= BigDecimal("0.00") && compRate <= BigDecimal("100.00"))
    }
}