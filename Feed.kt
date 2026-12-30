package com.leitegestor.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "feeds",
    indices = [
        Index("propertyId"),
        Index("name"),
        Index("category"),
        Index("isActive")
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
data class Feed(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val name: String,
    val category: FeedCategory = FeedCategory.ROUGHAGE,
    val unit: FeedUnit = FeedUnit.KG,
    val dryMatterPercent: BigDecimal = BigDecimal.ZERO,
    val crudeProteinPercent: BigDecimal = BigDecimal.ZERO,
    val ndtPercent: BigDecimal = BigDecimal.ZERO,
    val ndfPercent: BigDecimal = BigDecimal.ZERO,
    val pricePerUnit: BigDecimal = BigDecimal.ZERO,
    val priceUpdateDate: LocalDate = LocalDate.now(),
    val notes: String? = null,
    val isActive: Boolean = true,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    // Calculated properties - not persisted
    @Ignore
    val pricePerKg: BigDecimal
        get() = when (unit) {
            FeedUnit.KG -> pricePerUnit
            FeedUnit.TON -> pricePerUnit / BigDecimal(1000)
        }

    @Ignore
    val dryMatterPricePerKg: BigDecimal
        get() = if (dryMatterPercent > BigDecimal.ZERO) {
            (pricePerKg / (dryMatterPercent / BigDecimal(100))).setScale(4, BigDecimal.ROUND_HALF_UP)
        } else BigDecimal.ZERO
}