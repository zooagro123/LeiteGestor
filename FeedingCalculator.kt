package com.leitegestor.domain.calculator

import com.leitegestor.data.database.entities.AnimalCategory
import com.leitegestor.data.database.entities.Feed
import com.leitegestor.data.database.entities.FeedCategory
import com.leitegestor.data.database.entities.FeedingRecord
import java.math.BigDecimal
import java.time.LocalDate

object FeedingCalculator {

    /** Consumo total de matéria seca em kg */
    fun calculateDryMatterIntake(records: List<FeedingRecord>, feeds: Map<Long, Feed>): BigDecimal {
        var totalDM = BigDecimal.ZERO
        for (record in records) {
            val feed = feeds[record.feedId]
            if (feed != null) {
                val supplied = record.quantitySupplied
                val consumed = supplied - record.quantityLeftovers
                val dmPercent = feed.dryMatterPercent
                totalDM = totalDM + (consumed * dmPercent / BigDecimal(100))
            }
        }
        return totalDM.setScale(2, BigDecimal.ROUND_HALF_UP)
    }

    /** Consumo total de matéria natural */
    fun calculateNaturalMatterIntake(records: List<FeedingRecord>, feeds: Map<Long, Feed>): BigDecimal {
        var totalNM = BigDecimal.ZERO
        for (record in records) {
            val feed = feeds[record.feedId]
            if (feed != null) {
                val supplied = record.quantitySupplied
                val consumed = supplied - record.quantityLeftovers
                totalNM = totalNM + consumed
            }
        }
        return totalNM.setScale(2, BigDecimal.ROUND_HALF_UP)
    }

    /** Custo alimentar diário */
    fun calculateDailyFeedCost(records: List<FeedingRecord>): BigDecimal {
        return records.sumOf { record ->
            (record.quantitySupplied - record.quantityLeftovers) * record.pricePerUnitOrDefault
        }
    }

    /** Custo alimentar mensal */
    fun calculateMonthlyFeedCost(records: List<FeedingRecord>, yearMonth: java.time.YearMonth): BigDecimal {
        return records
            .filter { record -> record.recordDate.year == yearMonth.year && record.recordDate.month == yearMonth.month }
            .sumOf { record ->
                (record.quantitySupplied - record.quantityLeftovers) * record.pricePerUnitOrDefault
            }
    }

    /** Custo alimentar por litro de leite */
    fun calculateFeedCostPerLiter(feedCost: BigDecimal, milkLiters: BigDecimal): BigDecimal {
        if (milkLiters > BigDecimal.ZERO) {
            feedCost / milkLiters
        } else BigDecimal.ZERO
    }

    /** Consumo médio por animal */
    fun calculateAverageIntakePerAnimal(totalDM: BigDecimal, animalCount: Int): BigDecimal {
        if (animalCount > 0) {
            totalDM / BigDecimal(animalCount)
        } else BigDecimal.ZERO
    }

    /** Participação da alimentação no COE */
    fun calculateFeedParticipationInCOE(feedCost: BigDecimal, coe: BigDecimal): BigDecimal {
        if (coe > BigDecimal.ZERO) {
            (feedCost / coe * BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO
    }

    /** Composição da dieta */
    data class DietComposition(
        val roughageKg: BigDecimal,
        val concentrateKg: BigDecimal,
        val silageKg: BigDecimal,
        val hayKg: BigDecimal,
        val pastureKg: BigDecimal,
        val mineralKg: BigDecimal,
        val nucleusKg: BigDecimal,
        val otherKg: BigDecimal
    )

    fun getDietComposition(records: List<FeedingRecord>, feeds: List<Feed>): DietComposition {
        var roughage = BigDecimal.ZERO
        var concentrate = BigDecimal.ZERO
        var silage = BigDecimal.ZERO
        var hay = BigDecimal.ZERO
        var pasture = BigDecimal.ZERO
        var mineral = BigDecimal.ZERO
        var nucleus = BigDecimal.ZERO
        var other = BigDecimal.ZERO

        for (record in records) {
            val feed = feeds.find { it.id == record.feedId }
            val consumed = record.quantitySupplied - record.quantityLeftovers
            when (feed?.category) {
                FeedCategory.ROUGHAGE -> roughage = roughage + consumed
                FeedCategory.CONCENTRATE -> concentrate = concentrate + consumed
                FeedCategory.SILAGE -> silage = silage + consumed
                FeedCategory.HAY -> hay = hay + consumed
                FeedCategory.PASTURE -> pasture = pasture + consumed
                FeedCategory.MINERAL_SUPPLEMENT -> mineral = mineral + consumed
                FeedCategory.NUCLEUS -> nucleus = nucleus + consumed
                else -> other = other + consumed
            }
        }

        return DietComposition(
            roughageKg = roughage.setScale(2, BigDecimal.ROUND_HALF_UP),
            concentrateKg = concentrate.setScale(2, BigDecimal.ROUND_HALF_UP),
            silageKg = silage.setScale(2, BigDecimal.ROUND_HALF_UP),
            hayKg = hay.setScale(2, BigDecimal.ROUND_HALF_UP),
            pastureKg = pasture.setScale(2, BigDecimal.ROUND_HALF_UP),
            mineralKg = mineral.setScale(2, BigDecimal.ROUND_HALF_UP),
            nucleusKg = nucleus.setScale(2, BigDecimal.ROUND_HALF_UP),
            otherKg = other.setScale(2, BigDecimal.ROUND_HALF_UP)
        )
    }

    /** Price per unit getter for feeding records */
    private val FeedingRecord.pricePerUnitOrDefault: BigDecimal
        get() = when {
            quantitySupplied > BigDecimal.ZERO && totalCost > BigDecimal.ZERO -> totalCost / quantitySupplied
            else BigDecimal.ZERO
        }
}