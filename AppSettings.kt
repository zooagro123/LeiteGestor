package com.leitegestor.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey val key: String,
    val value: String,
    val updatedAt: Instant = Instant.now()
)

object SettingsKeys {
    const val DEFAULT_MILK_PRICE_PER_LITER = "default_milk_price_per_liter"
    const val OPPORTUNITY_CAPITAL_RATE = "opportunity_capital_rate"
    const val OPPORTUNITY_LAND_RATE_PER_HECTARE = "opportunity_land_rate_per_hectare"
    const val FAMILY_LABOR_MONTHLY_VALUE = "family_labor_monthly_value"
    const val DEFAULT_DEPRECIATION_RATES = "default_depreciation_rates"
    const val PRODUCTIVE_TARGETS = "productive_targets"
    const val ECONOMIC_TARGETS = "economic_targets"
    const val REPRODUCTIVE_TARGETS = "reproductive_targets"
    const val THEME_MODE = "theme_mode"
    const val BACKUP_AUTO_ENABLED = "backup_auto_enabled"
    const val BACKUP_AUTO_FREQUENCY = "backup_auto_frequency"
    const val ACTIVE_PROPERTY_ID = "active_property_id"
    const val FIRST_LAUNCH_COMPLETED = "first_launch_completed"
}

data class ProductiveTargets(
    val targetDailyProductionPerCow: Double = 20.0,
    val targetMonthlyProduction: Double = 6000.0,
    val targetAnnualProductionPerCow: Double = 7300.0,
    val maxDiscardPercentage: Double = 3.0,
    val targetCommercializationRate: Double = 95.0
)

data class EconomicTargets(
    val targetCostPerLiter: Double = 1.80,
    val targetFeedCostPerLiter: Double = 0.90,
    val targetGrossMargin: Double = 0.50,      // 50%
    val targetNetMargin: Double = 0.20,        // 20%
    val targetROI: Double = 0.15               // 15%
)

data class ReproductiveTargets(
    val targetPregnancyRate: Double = 45.0,
    val targetConceptionRate: Double = 40.0,
    val targetCalvingIntervalDays: Int = 380,
    val targetServicePeriodDays: Int = 120,
    val targetAgeAtFirstCalvingMonths: Int = 30
)

enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}