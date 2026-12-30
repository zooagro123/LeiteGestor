package com.leitegestor.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leitegestor.data.database.entities.Animal
import com.leitegestor.data.database.entities.AnimalCategory
import com.leitegestor.data.database.entities.AnimalStatus
import com.leitegestor.data.database.entities.LactationRecord
import com.leitegestor.data.repository.AnimalRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class AnimalViewModel @Inject constructor(
    private val animalRepository: AnimalRepository
) : ViewModel() {

    // State
    var animals by mutableStateOf<List<Animal>>(emptyList())
        private set

    var filteredAnimals by mutableStateOf<List<Animal>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedCategory by mutableStateOf<AnimalCategory?>(null)
        private set

    var selectedStatus by mutableStateOf<AnimalStatus?>(null)
        private set

    var currentPropertyId by mutableStateOf<Long>(0)
        private set

    // Lactation state
    var lactations by mutableStateOf<List<LactationRecord>>(emptyList())
        private set

    init {
        // Observe animals reactively
        observeAnimals()
    }

    fun setPropertyId(propertyId: Long) {
        currentPropertyId = propertyId
        // The flow will automatically update
    }

    private fun observeAnimals() {
        viewModelScope.launch {
            if (currentPropertyId > 0) {
                animalRepository.getAllByProperty(currentPropertyId).collect { list ->
                    animals = list
                    applyFilters()
                }
            }
        }
    }

    private fun applyFilters() {
        var result = animals

        if (searchQuery.isNotBlank()) {
            val query = searchQuery.lowercase()
            result = result.filter { animal ->
                animal.identificationNumber.lowercase().contains(query) ||
                animal.name?.lowercase().contains(query) == true ||
                animal.earTag?.lowercase().contains(query) == true ||
                animal.registrationNumber?.lowercase().contains(query) == true
            }
        }

        if (selectedCategory != null) {
            result = result.filter { it.category == selectedCategory }
        }

        if (selectedStatus != null) {
            result = result.filter { it.currentStatus == selectedStatus }
        }

        filteredAnimals = result.sortedBy { it.identificationNumber }
    }

    fun setSearchQuery(query: String) {
        searchQuery = query
        applyFilters()
    }

    fun setCategoryFilter(category: AnimalCategory?) {
        selectedCategory = category
        applyFilters()
    }

    fun setStatusFilter(status: AnimalStatus?) {
        selectedStatus = status
        applyFilters()
    }

    fun clearFilters() {
        searchQuery = ""
        selectedCategory = null
        selectedStatus = null
        applyFilters()
    }

    suspend fun createAnimal(animal: Animal): Long {
        isLoading = true
        errorMessage = null
        return try {
            val id = animalRepository.insert(animal)
            id
        } catch (e: Exception) {
            errorMessage = "Erro ao criar animal: ${e.message}"
            throw e
        } finally {
            isLoading = false
        }
    }

    suspend fun updateAnimal(animal: Animal) {
        isLoading = true
        errorMessage = null
        try {
            animalRepository.update(animal)
        } catch (e: Exception) {
            errorMessage = "Erro ao atualizar animal: ${e.message}"
            throw e
        } finally {
            isLoading = false
        }
    }

    suspend fun deleteAnimal(id: Long) {
        isLoading = true
        errorMessage = null
        try {
            animalRepository.delete(id)
        } catch (e: Exception) {
            errorMessage = "Erro ao excluir animal: ${e.message}"
            throw e
        } finally {
            isLoading = false
        }
    }

    suspend fun changeCategory(id: Long, newCategory: AnimalCategory) {
        animalRepository.getById(id)?.let { animal ->
            val updated = animal.copy(category = newCategory, updatedAt = java.time.Instant.now())
            animalRepository.update(updated)
        }
    }

    suspend fun changeStatus(id: Long, newStatus: AnimalStatus) {
        animalRepository.getById(id)?.let { animal ->
            val updated = animal.copy(currentStatus = newStatus, updatedAt = java.time.Instant.now())
            animalRepository.update(updated)
        }
    }

    fun getAnimalById(id: Long): Animal? {
        return animals.find { it.id == id }
    }

    // Lactation methods
    suspend fun loadLactations(animalId: Long) {
        animalRepository.getLactationsByAnimal(animalId).collect { lactations = it }
    }

    suspend fun createLactation(lactation: LactationRecord): Long {
        return animalRepository.insertLactation(lactation)
    }

    suspend fun updateLactation(lactation: LactationRecord) {
        animalRepository.updateLactation(lactation)
    }

    suspend fun endLactation(animalId: Long, endDate: LocalDate, totalLiters: java.math.BigDecimal) {
        animalRepository.getCurrentLactation(animalId)?.let { lactation ->
            val updated = lactation.copy(
                endDate = endDate,
                totalLiters = totalLiters,
                isCompleted = true,
                daysInMilk = lactation.startDate.until(endDate).days,
                averageDailyLiters = if (lactation.startDate.until(endDate).days > 0) {
                    (totalLiters / java.math.BigDecimal(lactation.startDate.until(endDate).days)).setScale(2, java.math.RoundingMode.HALF_UP)
                } else java.math.BigDecimal.ZERO,
                updatedAt = java.time.Instant.now()
            )
            animalRepository.updateLactation(updated)
        }
    }

    suspend fun getCurrentLactation(animalId: Long): LactationRecord? {
        return animalRepository.getCurrentLactation(animalId)
    }

    val activeAnimals: List<Animal>
        get() = animals.filter { it.currentStatus == AnimalStatus.ACTIVE }

    val lactatingCows: List<Animal>
        get() = animals.filter { it.category == AnimalCategory.LACTATING_COW && it.currentStatus == AnimalStatus.ACTIVE }

    val pregnantAnimals: List<Animal>
        get() = animals.filter { it.category in setOf(AnimalCategory.PREGNANT_HEIFER, AnimalCategory.PREGNANT_COW) && it.currentStatus == AnimalStatus.ACTIVE }

    val heifers: List<Animal>
        get() = animals.filter { it.category in setOf(AnimalCategory.HEIFER, AnimalCategory.PREGNANT_HEIFER) && it.currentStatus == AnimalStatus.ACTIVE }

    val calves: List<Animal>
        get() = animals.filter { it.category == AnimalCategory.CALF && it.currentStatus == AnimalStatus.ACTIVE }
}