package com.leitegestor.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "properties",
    indices = [Index("name", unique = true)]
)
data class Property(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val producerName: String,
    val cpfCnpj: String? = null,
    val municipality: String,
    val state: String,
    val totalAreaHectares: BigDecimal = BigDecimal.ZERO,
    val dairyAreaHectares: BigDecimal = BigDecimal.ZERO,
    val productionSystem: ProductionSystem = ProductionSystem.PASTURE,
    val milkingType: MilkingType = MilkingType.MECHANICAL_PIPELINE,
    val dailyMilkingCount: Int = 2,
    val trackingStartDate: LocalDate = LocalDate.now(),
    val notes: String? = null,
    val isArchived: Boolean = false,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

enum class ProductionSystem {
    PASTURE,          // A pasto
    SEMI_CONFINED,    // Semi-confinado
    CONFINED,         // Confinado
    COMPOST_BARN,     // Compost Barn
    FREE_STALL        // Free Stall
}

enum class MilkingType {
    MANUAL,                   // Manual
    MECHANICAL_BUCKET,        // Mecânica - Balde
    MECHANICAL_PIPELINE,      // Mecânica - Tubulação
    ROBOTIC                   // Robotizada
}