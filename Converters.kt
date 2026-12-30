package com.leitegestor.data.database.converters

import androidx.room.TypeConverter
import com.leitegestor.data.database.entities.*
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class Converters {

    @TypeConverter
    fun fromBigDecimal(value: String?): BigDecimal? {
        return value?.let { BigDecimal(it) }
    }

    @TypeConverter
    fun toBigDecimal(value: BigDecimal?): String? {
        return value?.toPlainString()
    }

    @TypeConverter
    fun fromInstant(value: Long?): Instant? {
        return value?.let { Instant.ofEpochMilli(it) }
    }

    @TypeConverter
    fun toInstant(value: Instant?): Long? {
        return value?.toEpochMilli()
    }

    @TypeConverter
    fun fromLocalDate(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it, DateTimeFormatter.ISO_LOCAL_DATE) }
    }

    @TypeConverter
    fun toLocalDate(value: LocalDate?): String? {
        return value?.format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    @TypeConverter
    fun fromLocalDateTime(value: String?): LocalDateTime? {
        return value?.let { LocalDateTime.parse(it, DateTimeFormatter.ISO_LOCAL_DATE_TIME) }
    }

    @TypeConverter
    fun toLocalDateTime(value: LocalDateTime?): String? {
        return value?.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
    }

    // Enum converters
    @TypeConverter
    fun fromProductionSystem(value: String?): ProductionSystem? {
        return value?.let { ProductionSystem.valueOf(it) }
    }

    @TypeConverter
    fun toProductionSystem(value: ProductionSystem?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromMilkingType(value: String?): MilkingType? {
        return value?.let { MilkingType.valueOf(it) }
    }

    @TypeConverter
    fun toMilkingType(value: MilkingType?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromSex(value: String?): Sex? {
        return value?.let { Sex.valueOf(it) }
    }

    @TypeConverter
    fun toSex(value: Sex?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromOrigin(value: String?): Origin? {
        return value?.let { Origin.valueOf(it) }
    }

    @TypeConverter
    fun toOrigin(value: Origin?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromAnimalCategory(value: String?): AnimalCategory? {
        return value?.let { AnimalCategory.valueOf(it) }
    }

    @TypeConverter
    fun toAnimalCategory(value: AnimalCategory?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromAnimalStatus(value: String?): AnimalStatus? {
        return value?.let { AnimalStatus.valueOf(it) }
    }

    @TypeConverter
    fun toAnimalStatus(value: AnimalStatus?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromBreed(value: String?): Breed? {
        return value?.let { Breed.valueOf(it) }
    }

    @TypeConverter
    fun toBreed(value: Breed?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromFeedCategory(value: String?): FeedCategory? {
        return value?.let { FeedCategory.valueOf(it) }
    }

    @TypeConverter
    fun toFeedCategory(value: FeedCategory?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromFeedUnit(value: String?): FeedUnit? {
        return value?.let { FeedUnit.valueOf(it) }
    }

    @TypeConverter
    fun toFeedUnit(value: FeedUnit?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromTransactionType(value: String?): TransactionType? {
        return value?.let { TransactionType.valueOf(it) }
    }

    @TypeConverter
    fun toTransactionType(value: TransactionType?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromTransactionUnit(value: String?): TransactionUnit? {
        return value?.let { TransactionUnit.valueOf(it) }
    }

    @TypeConverter
    fun toTransactionUnit(value: TransactionUnit?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromPaymentMethod(value: String?): PaymentMethod? {
        return value?.let { PaymentMethod.valueOf(it) }
    }

    @TypeConverter
    fun toPaymentMethod(value: PaymentMethod?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromTransactionStatus(value: String?): TransactionStatus? {
        return value?.let { TransactionStatus.valueOf(it) }
    }

    @TypeConverter
    fun toTransactionStatus(value: TransactionStatus?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromEconomicClassification(value: String?): EconomicClassification? {
        return value?.let { EconomicClassification.valueOf(it) }
    }

    @TypeConverter
    fun toEconomicClassification(value: EconomicClassification?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromReproductionEventType(value: String?): ReproductionEventType? {
        return value?.let { ReproductionEventType.valueOf(it) }
    }

    @TypeConverter
    fun toReproductionEventType(value: ReproductionEventType?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromPregnancyResult(value: String?): PregnancyResult? {
        return value?.let { PregnancyResult.valueOf(it) }
    }

    @TypeConverter
    fun toPregnancyResult(value: PregnancyResult?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromHealthEventType(value: String?): HealthEventType? {
        return value?.let { HealthEventType.valueOf(it) }
    }

    @TypeConverter
    fun toHealthEventType(value: HealthEventType?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromWeightMethod(value: String?): WeightMethod? {
        return value?.let { WeightMethod.valueOf(it) }
    }

    @TypeConverter
    fun toWeightMethod(value: WeightMethod?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromInvestmentCategory(value: String?): InvestmentCategory? {
        return value?.let { InvestmentCategory.valueOf(it) }
    }

    @TypeConverter
    fun toInvestmentCategory(value: InvestmentCategory?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromDepreciationMethod(value: String?): DepreciationMethod? {
        return value?.let { DepreciationMethod.valueOf(it) }
    }

    @TypeConverter
    fun toDepreciationMethod(value: DepreciationMethod?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromThemeMode(value: String?): ThemeMode? {
        return value?.let { ThemeMode.valueOf(it) }
    }

    @TypeConverter
    fun toThemeMode(value: ThemeMode?): String? {
        return value?.name
    }
}