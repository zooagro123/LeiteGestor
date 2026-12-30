package com.leitegestor.domain.calculator

import com.leitegestor.data.database.entities.Animal
import com.leitegestor.data.database.entities.ReproductionEvent
import com.leitegestor.data.database.entities.PregnancyResult
import com.leitegestor.data.database.entities.ReproductionEventType
import java.math.BigDecimal
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object ReproductiveCalculator {

    /** Taxa de prenhez: fêmeas prenhes / fêmeas submetidas × 100 */
    fun calculatePregnancyRate(
        pregnantCount: Int,
        evaluatedCount: Int
    ): BigDecimal {
        if (evaluatedCount > 0) {
            (BigDecimal(pregnantCount) / BigDecimal(evaluatedCount) * BigDecimal(100))
                .setScale(1, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO
    }

    /** Taxa de concepção: concepções / serviços × 100 */
    fun calculateConceptionRate(
        conceptions: Int,
        services: Int
    ): BigDecimal {
        if (services > 0) {
            (BigDecimal(conceptions) / BigDecimal(services) * BigDecimal(100))
                .setScale(1, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO
    }

    /** Intervalo entre partos (média em dias) */
    fun calculateCalvingInterval(calvings: List<LocalDate>): BigDecimal {
        if (calvings.size < 2) return BigDecimal.ZERO
        val intervals = calvings.windowed(2).map { it[1].until(it[0], ChronoUnit.DAYS) }
        if (intervals.isNotEmpty()) {
            intervals.average().mapNotNull { it.toBigDecimal() }.reduceBigDecimal { acc, it -> acc + it } / intervals.sizeToBigDecimal()
        } else BigDecimal.ZERO
    }

    /** Intervalo entre partos - retorna lista de intervalos */
    fun getCalvingIntervals(calvings: List<LocalDate>): List<BigDecimal> {
        calvings.windowed(2).map { pair ->
            pair[1].until(pair[0], ChronoUnit.DAYS).toBigDecimal()
        }
    }

    /** Período de serviço: dias entre parto e concepção seguinte */
    fun calculateServicePeriod(calvingDate: LocalDate, conceptionDate: LocalDate): Int {
        return calvingDate.until(conceptionDate, ChronoUnit.DAYS)
    }

    /** Idade ao primeiro parto */
    fun calculateAgeAtFirstCalving(birthDate: LocalDate, firstCalvingDate: LocalDate): Int {
        return birthDate.until(firstCalvingDate, ChronoUnit.DAYS) / 30
    }

    /** Alertas - vacas próximas da secagem */
    fun getAnimalsNearDryOff(
        animals: List<Animal>,
        lactations: List<LactationRecord>,
        daysAhead: Int
    ): List<String> {
        val result = mutableListOf<String>()
        for (animal in animals) {
            if (animal.category == com.leitegestor.data.database.entities.AnimalCategory.LACTATING_COW) {
                val lactation = lactations.sortedBy { it.startDate }.reversed().firstOrNull()
                if (lactation != null) {
                    val daysSinceStart = lactation.startDate.until(LocalDate.now(), ChronoUnit.DAYS)
                    val expectedDryOff = lactation.startDate.plusDays(305) // Approximate
                    if (expectedDryOff <= LocalDate.now().plusDays(daysAhead)) {
                        result.add("${animal.identificationNumber}: próxima secagem em ${expectedDryOff.until(LocalDate.now(), ChronoUnit.DAYS)} dias")
                    }
                }
            }
        }
        return result
    }

    /** Alertas - vacas com período de serviço elevado */
    fun getAnimalsWithLongServicePeriod(
        animals: List<Animal>,
        events: List<ReproductionEvent>,
        thresholdDays: Int
    ): List<String> {
        val result = mutableListOf<String>()
        for (animal in animals) {
            if (animal.category == com.leitegestor.data.database.entities.AnimalCategory.LACTATING_COW) {
                val lastService = events.filter {
                    it.animalId == animal.id &&
                        it.eventType == ReproductionEventType.ARTIFICIAL_INSEMINATION
                }.sortedBy { it.eventDate }.lastOrNull()
                if (lastService != null) {
                    val daysSinceService = lastService.eventDate.until(LocalDate.now(), ChronoUnit.DAYS)
                    if (daysSinceService > thresholdDays) {
                        result.add("${animal.identificationNumber}: ${daysSinceService} dias desde última IA (limite: $thresholdDays)")
                    }
                }
            }
        }
        return result
    }

    /** Alertas - diagnósticos pendentes */
    fun getPendingPregnancyDiagnosis(
        animals: List<Animal>,
        events: List<ReproductionEvent>,
        daysSinceService: Int
    ): List<String> {
        val result = mutableListOf<String>()
        for (animal in animals) {
            if (animal.category == com.leitegestor.data.database.entities.AnimalCategory.LACTATING_COW) {
                val recentServices = events.filter {
                    it.animalId == animal.id &&
                        it.eventType == ReproductionEventType.ARTIFICIAL_INSEMINATION &&
                            it.eventDate.until(LocalDate.now(), ChronoUnit.DAYS) <= daysSinceService
                }
                if (recentServices.isNotEmpty()) {
                    val lastService = recentServices.sortedBy { it.eventDate }.last()
                    if (lastService.result != PregnancyResult.POSITIVE && lastService.result != PregnancyResult.NEGATIVE) {
                        result.add("${animal.identificationNumber}: diagnóstico pendente há ${lastService.eventDate.until(LocalDate.now(), ChronoUnit.DAYS)} dias")
                    }
                }
            }
        }
        return result
    }

    /** Alertas - retorno ao cio */
    fun getReturnToEstrus(
        animals: List<Animal>,
        events: List<ReproductionEvent>,
        daysSinceLastService: Int
    ): List<String> {
        val result = mutableListOf<String>()
        for (animal in animals) {
            if (animal.category == com.leitegestor.data.database.entities.AnimalCategory.LACTATING_COW) {
                val recentServices = events.filter {
                    it.animalId == animal.id &&
                        it.eventType == ReproductionEventType.ARTIFICIAL_INSEMINATION
                }.sortedBy { it.eventDate }.takeLast(2)
                if (recentServices.size == 2) {
                    val firstServiceDate = recentServices[0].eventDate
                    val secondServiceDate = recentServices[1].eventDate
                    val daysBetween = firstServiceDate.until(secondServiceDate, ChronoUnit.DAYS)
                    if (daysBetween > 0 && daysBetween <= 60) {
                        result.add("${animal.identificationNumber}: retorno ao cio em $daysBetween dias")
                    }
                }
            }
        }
        return result
    }

    /** Alertas - partos previstos */
    fun getUpcomingCalvings(
        animals: List<Animal>,
        lactations: List<LactationRecord>,
        daysAhead: Int
    ): List<String> {
        val result = mutableListOf<String>()
        for (animal in animals) {
            if (animal.category == com.leitegestor.data.database.entities.AnimalCategory.LACTATING_COW) {
                val lactation = lactations.sortedBy { it.startDate }.reversed().firstOrNull()
                if (lactation != null && lactation.isCompleted) {
                    // Next calving approximation: last calving + average interval
                    val prevCalving = lactation.endDate
                    val intervals = getCalvingIntervals(
                        lactations.filter { it.animalId == animal.id && it.isCompleted }.map { it.endDate }
                    )
                    if (intervals.isNotEmpty()) {
                        val avgInterval = intervals.average().orElse(BigDecimal.ZERO).toInt()
                        val expectedNext = prevCalving.plusDays(avgInterval)
                        if (expectedNext <= LocalDate.now().plusDays(daysAhead) && expectedNext.isAfter(LocalDate.now())) {
                            result.add("${animal.identificationNumber}: parto esperado em ${expectedNext.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))}")
                        }
                    }
                }
            }
        }
        return result
    }
}