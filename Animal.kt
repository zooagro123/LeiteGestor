package com.leitegestor.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "animals",
    indices = [
        Index("propertyId"),
        Index(value = ["propertyId", "identificationNumber"], unique = true),
        Index("earTag"),
        Index("category"),
        Index("status")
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
            childColumns = ["sireId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = Animal::class,
            parentColumns = ["id"],
            childColumns = ["damId"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class Animal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val identificationNumber: String,
    val name: String? = null,
    val registrationNumber: String? = null,
    val earTag: String? = null,
    val breed: Breed = Breed.CRUZAMENTO,
    val bloodGrade: String? = null,
    val birthDate: LocalDate = LocalDate.now(),
    val sex: Sex = Sex.FEMALE,
    val sireId: Long? = null,
    val damId: Long? = null,
    val origin: Origin = Origin.OWN_BORN,
    val category: AnimalCategory = AnimalCategory.CALF,
    val currentStatus: AnimalStatus = AnimalStatus.ACTIVE,
    val notes: String? = null,
    val photoPath: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    // Helper properties (not persisted)
    @Ignore
    var lactationNumber: Int = 0

    @Ignore
    var currentLactationStartDate: LocalDate? = null

    @Ignore
    var daysInMilk: Int = 0
}

@Entity(
    tableName = "lactation_records",
    indices = [
        Index("animalId"),
        Index("lactationNumber"),
        Index("startDate"),
        Index(value = ["animalId", "lactationNumber"], unique = true)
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
data class LactationRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val animalId: Long,
    val lactationNumber: Int,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val totalLiters: BigDecimal = BigDecimal.ZERO,
    val averageDailyLiters: BigDecimal = BigDecimal.ZERO,
    val peakLiters: BigDecimal = BigDecimal.ZERO,
    val peakDay: Int = 0,
    val daysInMilk: Int = 0,
    val isCompleted: Boolean = false,
    val notes: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)