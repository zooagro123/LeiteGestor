package com.leitegestor.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "health_events",
    indices = [
        Index("propertyId"),
        Index("animalId"),
        Index("eventDate"),
        Index("eventType"),
        Index("withdrawalEndDate"),
        Index(value = ["propertyId", "eventDate", "eventType"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = Property::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Animal::class,
            parentColumns = ["id"],
            childColumns = ["animalId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class HealthEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val animalId: Long? = null,
    val lotIdentifier: String? = null,
    val eventDate: LocalDate = LocalDate.now(),
    val eventType: HealthEventType = HealthEventType.VACCINATION,
    val productUsed: String? = null,
    val quantity: BigDecimal? = null,
    val unit: String? = null,
    val cost: BigDecimal = BigDecimal.ZERO,
    val responsible: String? = null,
    val withdrawalDays: Int = 0,
    val withdrawalEndDate: LocalDate? = null,
    val notes: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    @Ignore
    val isWithdrawalActive: Boolean
        get() = withdrawalEndDate != null && withdrawalEndDate!! >= LocalDate.now()

    @Ignore
    val daysUntilWithdrawalEnd: Int
        get() = withdrawalEndDate?.let { LocalDate.now().until(it).days } ?: 0
}

@Entity(
    tableName = "animal_weight_records",
    indices = [
        Index("animalId"),
        Index("weightDate"),
        Index(value = ["animalId", "weightDate"], unique = true)
    ],
    foreignKeys = [
        ForeignKey(
            entity = Animal::class,
            parentColumns = ["id"],
            childColumns = ["animalId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class AnimalWeightRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val animalId: Long,
    val weightDate: LocalDate,
    val weightKg: BigDecimal = BigDecimal.ZERO,
    val measurementMethod: WeightMethod = WeightMethod.SCALE,
    val notes: String? = null,
    val createdAt: Instant = Instant.now()
)