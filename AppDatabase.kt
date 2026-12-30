package com.leitegestor.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.leitegestor.data.database.converters.Converters
import com.leitegestor.data.database.dao.*
import com.leitegestor.data.database.entities.*

@Database(
    entities = [
        Property::class,
        Animal::class,
        LactationRecord::class,
        ProductionRecord::class,
        Feed::class,
        FeedingRecord::class,
        FinancialCategory::class,
        FinancialTransaction::class,
        Investment::class,
        ReproductionEvent::class,
        HealthEvent::class,
        AnimalWeightRecord::class,
        AppSettings::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun propertyDao(): PropertyDao
    abstract fun animalDao(): AnimalDao
    abstract fun productionDao(): ProductionDao
    abstract fun feedDao(): FeedDao
    abstract fun financialDao(): FinancialDao
    abstract fun reproductionDao(): ReproductionDao
    abstract fun healthDao(): HealthDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "leite_gestor.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        // Migration example for future schema changes
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Example: Add new column
                // database.execSQL("ALTER TABLE properties ADD COLUMN new_column TEXT DEFAULT ''")
            }
        }
    }
}