package com.leitegestor.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "feeding_records",
    indices = [
        Index("propertyId"),
        Index("feedId"),
        Index("recordDate"),
        Index("animalCategory"),
        Index(value = ["propertyId", "recordDate", "feedId"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = Property::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Feed::class,
            parentColumns = ["id"],
            childColumns = ["feedId"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class FeedingRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val feedId: Long,
    val recordDate: LocalDate,
    val quantitySupplied: BigDecimal = BigDecimal.ZERO,
    val quantityLeftovers: BigDecimal = BigDecimal.ZERO,
    val animalsCount: Int = 0,
    val animalCategory: AnimalCategory = AnimalCategory.LACTATING_COW,
    val totalCost: BigDecimal = BigDecimal.ZERO,
    val notes: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    @Ignore
    val quantityConsumed: BigDecimal
        get() = quantitySupplied - quantityLeftovers

    @Ignore
    val dryMatterConsumed: BigDecimal
        get() = BigDecimal.ZERO // Will be calculated with Feed reference

    @Ignore
    val costPerAnimal: BigDecimal
        get() = if (animalsCount > 0) {
            (totalCost / BigDecimal(animalsCount)).setScale(2, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO
}