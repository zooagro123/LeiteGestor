package com.leitegestor.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "reproduction_events",
    indices = [
        Index("propertyId"),
        Index("animalId"),
        Index("eventDate"),
        Index("eventType"),
        Index(value = ["animalId", "eventDate", "eventType"])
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
data class ReproductionEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val animalId: Long,
    val eventDate: LocalDate,
    val eventType: ReproductionEventType = ReproductionEventType.ESTRUS_OBSERVED,
    val sireIdentifier: String? = null,
    val sireRegistration: String? = null,
    val protocol: String? = null,
    val result: PregnancyResult? = null,
    val responsible: String? = null,
    val notes: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)