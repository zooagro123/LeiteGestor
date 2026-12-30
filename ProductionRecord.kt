package com.leitegestor.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "production_records",
    indices = [
        Index("propertyId"),
        Index("recordDate"),
        Index(value = ["propertyId", "recordDate"], unique = true)
    ],
    foreignKeys = [
        ForeignKey(
            entity = Property::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ProductionRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val recordDate: LocalDate,
    val morningMilkingLiters: BigDecimal = BigDecimal.ZERO,
    val afternoonMilkingLiters: BigDecimal = BigDecimal.ZERO,
    val otherMilkingsLiters: BigDecimal = BigDecimal.ZERO,
    val totalLiters: BigDecimal = BigDecimal.ZERO,
    val commercializedLiters: BigDecimal = BigDecimal.ZERO,
    val internalUseLiters: BigDecimal = BigDecimal.ZERO,
    val discardedLiters: BigDecimal = BigDecimal.ZERO,
    val cowsMilkedCount: Int = 0,
    val notes: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    // Calculated property - not persisted
    @Ignore
    val discardPercentage: BigDecimal
        get() = if (totalLiters > BigDecimal.ZERO) {
            (discardedLiters / totalLiters * BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO

    @Ignore
    val commercializationRate: BigDecimal
        get() = if (totalLiters > BigDecimal.ZERO) {
            (commercializedLiters / totalLiters * BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO

    @Ignore
    val averagePerCow: BigDecimal
        get() = if (cowsMilkedCount > 0) {
            (totalLiters / BigDecimal(cowsMilkedCount)).setScale(2, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO
}