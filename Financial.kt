package com.leitegestor.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "financial_categories",
    indices = [
        Index("propertyId"),
        Index("type"),
        Index("economicClassification"),
        Index("parentCategoryId"),
        Index(value = ["propertyId", "name"], unique = true)
    ],
    foreignKeys = [
        ForeignKey(
            entity = Property::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FinancialCategory::class,
            parentColumns = ["id"],
            childColumns = ["parentCategoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class FinancialCategory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val name: String,
    val type: TransactionType = TransactionType.EXPENSE,
    val economicClassification: EconomicClassification = EconomicClassification.COE,
    val parentCategoryId: Long? = null,
    val isSystem: Boolean = false,
    val isActive: Boolean = true,
    val displayOrder: Int = 0,
    val createdAt: Instant = Instant.now()
)

@Entity(
    tableName = "financial_transactions",
    indices = [
        Index("propertyId"),
        Index("transactionDate"),
        Index("categoryId"),
        Index("type"),
        Index("status"),
        Index(value = ["propertyId", "transactionDate", "type"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = Property::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FinancialCategory::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class FinancialTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val transactionDate: LocalDate,
    val type: TransactionType = TransactionType.EXPENSE,
    val categoryId: Long,
    val description: String,
    val quantity: BigDecimal = BigDecimal.ONE,
    val unit: TransactionUnit = TransactionUnit.UNIT,
    val unitValue: BigDecimal = BigDecimal.ZERO,
    val totalValue: BigDecimal = BigDecimal.ZERO,
    val counterpart: String? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val status: TransactionStatus = TransactionStatus.PENDING,
    val notes: String? = null,
    val isOpportunityCost: Boolean = false,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

@Entity(
    tableName = "investments",
    indices = [
        Index("propertyId"),
        Index("acquisitionDate"),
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
data class Investment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val name: String,
    val category: InvestmentCategory = InvestmentCategory.OTHER,
    val acquisitionDate: LocalDate = LocalDate.now(),
    val acquisitionValue: BigDecimal = BigDecimal.ZERO,
    val usefulLifeYears: Int = 10,
    val residualValue: BigDecimal = BigDecimal.ZERO,
    val depreciationMethod: DepreciationMethod = DepreciationMethod.STRAIGHT_LINE,
    val currentBookValue: BigDecimal = BigDecimal.ZERO,
    val accumulatedDepreciation: BigDecimal = BigDecimal.ZERO,
    val lastDepreciationDate: LocalDate? = null,
    val isActive: Boolean = true,
    val notes: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    @Ignore
    val annualDepreciation: BigDecimal
        get() = when (depreciationMethod) {
            DepreciationMethod.STRAIGHT_LINE -> {
                if (usefulLifeYears > 0) {
                    ((acquisitionValue - residualValue) / BigDecimal(usefulLifeYears)).setScale(2, BigDecimal.ROUND_HALF_UP)
                } else BigDecimal.ZERO
            }
            DepreciationMethod.DECLINING_BALANCE -> {
                // Simplified: double declining balance
                if (usefulLifeYears > 0) {
                    (currentBookValue * (BigDecimal(2) / BigDecimal(usefulLifeYears))).setScale(2, BigDecimal.ROUND_HALF_UP)
                } else BigDecimal.ZERO
            }
            else -> BigDecimal.ZERO // UNITS_OF_PRODUCTION needs production data
        }

    @Ignore
    val monthlyDepreciation: BigDecimal
        get() = (annualDepreciation / BigDecimal(12)).setScale(2, BigDecimal.ROUND_HALF_UP)
}