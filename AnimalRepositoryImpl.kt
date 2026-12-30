package com.leitegestor.data.repository.impl

import com.leitegestor.data.database.dao.AnimalDao
import com.leitegestor.data.database.entities.Animal
import com.leitegestor.data.database.entities.AnimalCategory
import com.leitegestor.data.database.entities.AnimalStatus
import com.leitegestor.data.database.entities.LactationRecord
import com.leitegestor.data.database.entities.Sex
import com.leitegestor.data.repository.AnimalRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnimalRepositoryImpl @Inject constructor(
    private val animalDao: AnimalDao
) : AnimalRepository {

    override suspend fun insert(animal: Animal): Long {
        return animalDao.insert(animal)
    }

    override suspend fun update(animal: Animal) {
        animalDao.update(animal.copy(updatedAt = java.time.Instant.now()))
    }

    override suspend fun delete(id: Long) {
        animalDao.delete(id)
    }

    override suspend fun getById(id: Long): Animal? {
        return animalDao.getById(id)
    }

    override suspend fun getByIdentification(propertyId: Long, number: String): Animal? {
        return animalDao.getByIdentification(propertyId, number)
    }

    override suspend fun getByEarTag(propertyId: Long, earTag: String): Animal? {
        return animalDao.getByEarTag(propertyId, earTag)
    }

    override fun getByStatus(propertyId: Long, status: AnimalStatus): Flow<List<Animal>> {
        return animalDao.getByStatus(propertyId, status)
    }

    override fun getByCategoryAndStatus(propertyId: Long, category: AnimalCategory, status: AnimalStatus): Flow<List<Animal>> {
        return animalDao.getByCategoryAndStatus(propertyId, category, status)
    }

    override fun getActiveByProperty(propertyId: Long): Flow<List<Animal>> {
        return animalDao.getActiveByProperty(propertyId)
    }

    override fun getAllByProperty(propertyId: Long): Flow<List<Animal>> {
        return animalDao.getAllByProperty(propertyId)
    }

    override suspend fun countByStatus(propertyId: Long, status: AnimalStatus): Int {
        return animalDao.countByStatus(propertyId, status)
    }

    override suspend fun countByCategoryAndStatus(propertyId: Long, category: AnimalCategory, status: AnimalStatus): Int {
        return animalDao.countByCategoryAndStatus(propertyId, category, status)
    }

    override fun getForReproduction(propertyId: Long): Flow<List<Animal>> {
        return animalDao.getForReproduction(propertyId)
    }

    override fun getBySexAndStatus(propertyId: Long, sex: Sex): Flow<List<Animal>> {
        return animalDao.getBySexAndStatus(propertyId, sex)
    }

    // Lactation
    override suspend fun insertLactation(lactation: LactationRecord): Long {
        return animalDao.insertLactation(lactation)
    }

    override suspend fun updateLactation(lactation: LactationRecord) {
        animalDao.updateLactation(lactation.copy(updatedAt = java.time.Instant.now()))
    }

    override fun getLactationsByAnimal(animalId: Long): Flow<List<LactationRecord>> {
        return animalDao.getLactationsByAnimal(animalId)
    }

    override suspend fun getLactation(animalId: Long, number: Int): LactationRecord? {
        return animalDao.getLactation(animalId, number)
    }

    override suspend fun getCurrentLactation(animalId: Long): LactationRecord? {
        return animalDao.getCurrentLactation(animalId)
    }

    override suspend fun getLactationAtDate(animalId: Long, date: java.time.LocalDate): LactationRecord? {
        return animalDao.getLactationAtDate(animalId, date)
    }
}