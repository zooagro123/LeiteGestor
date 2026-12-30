package com.leitegestor.di

import com.leitegestor.data.database.dao.*
import com.leitegestor.data.repository.*
import com.leitegestor.data.repository.impl.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun providePropertyRepository(dao: PropertyDao): PropertyRepository {
        return PropertyRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideAnimalRepository(dao: AnimalDao): AnimalRepository {
        return AnimalRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideProductionRepository(dao: ProductionDao): ProductionRepository {
        return ProductionRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideFeedRepository(feedDao: FeedDao): FeedRepository {
        return FeedRepositoryImpl(feedDao)
    }

    @Provides
    @Singleton
    fun provideFinancialRepository(dao: FinancialDao): FinancialRepository {
        return FinancialRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideReproductionRepository(dao: ReproductionDao): ReproductionRepository {
        return ReproductionRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideHealthRepository(dao: HealthDao): HealthRepository {
        return HealthRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(dao: AppSettingsDao): SettingsRepository {
        return SettingsRepositoryImpl(dao)
    }
}