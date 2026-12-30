package com.leitegestor.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leitegestor.data.database.entities.EconomicClassification
import com.leitegestor.data.database.entities.FinancialCategory
import com.leitegestor.data.database.entities.TransactionType
import com.leitegestor.data.repository.FinancialRepository
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FinancialCategoryViewModel @Inject constructor(
    private val financialRepository: FinancialRepository
) : ViewModel() {

    var categories by mutableStateOf<List<FinancialCategory>>(emptyList())
        private set

    var filteredCategories by mutableStateOf<List<FinancialCategory>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedType by mutableStateOf<TransactionType?>(null)
        private set

    var selectedClassification by mutableStateOf<EconomicClassification?>(null)
        private set

    var showOnlyActive by mutableStateOf(true)
        private set

    var currentPropertyId by mutableStateOf<Long>(0)
        private set

    init {
        observeCategories()
    }

    fun setPropertyId(propertyId: Long) {
        currentPropertyId = propertyId
        observeCategories()
    }

    private fun observeCategories() {
        if (currentPropertyId == 0L) return
        isLoading = true
        viewModelScope.launch {
            financialRepository.getAllCategoriesByProperty(currentPropertyId).collect { list ->
                categories = list
                applyFilters()
                isLoading = false
            }
        }
    }

    private fun applyFilters() {
        var result = categories

        if (showOnlyActive) {
            result = result.filter { it.isActive }
        }

        if (searchQuery.isNotBlank()) {
            val query = searchQuery.lowercase()
            result = result.filter { cat ->
                cat.name.lowercase().contains(query)
            }
        }

        if (selectedType != null) {
            result = result.filter { it.type == selectedType }
        }

        if (selectedClassification != null) {
            result = result.filter { it.economicClassification == selectedClassification }
        }

        // Sort by type, then displayOrder, then name
        filteredCategories = result.sortedBy { it.type.ordinal }
            .thenBy { it.displayOrder }
            .thenBy { it.name }
    }

    fun setSearchQuery(query: String) {
        searchQuery = query
        applyFilters()
    }

    fun setTypeFilter(type: TransactionType?) {
        selectedType = type
        applyFilters()
    }

    fun setClassificationFilter(classification: EconomicClassification?) {
        selectedClassification = classification
        applyFilters()
    }

    fun setShowOnlyActive(show: Boolean) {
        showOnlyActive = show
        applyFilters()
    }

    fun clearFilters() {
        searchQuery = ""
        selectedType = null
        selectedClassification = null
        showOnlyActive = true
        applyFilters()
    }

    suspend fun createCategory(category: FinancialCategory): Long {
        isLoading = true
        errorMessage = null
        return try {
            val id = financialRepository.insertCategory(category)
            id
        } catch (e: Exception) {
            errorMessage = "Erro ao criar categoria: ${e.message}"
            throw e
        } finally {
            isLoading = false
        }
    }

    suspend fun updateCategory(category: FinancialCategory) {
        isLoading = true
        errorMessage = null
        try {
            financialRepository.updateCategory(category)
        } catch (e: Exception) {
            errorMessage = "Erro ao atualizar categoria: ${e.message}"
            throw e
        } finally {
            isLoading = false
        }
    }

    suspend fun deleteCategory(id: Long) {
        isLoading = true
        errorMessage = null
        try {
            financialRepository.deleteCategory(id)
        } catch (e: Exception) {
            errorMessage = "Erro ao excluir categoria: ${e.message}"
            throw e
        } finally {
            isLoading = false
        }
    }

    fun getCategoryById(id: Long): FinancialCategory? {
        return categories.find { it.id == id }
    }

    fun getCategoriesByType(type: TransactionType): List<FinancialCategory> {
        return categories.filter { it.type == type && it.isActive }
    }

    fun getCategoriesByClassification(classification: EconomicClassification): List<FinancialCategory> {
        return categories.filter { it.economicClassification == classification && it.isActive }
    }

    val revenueCategories: List<FinancialCategory>
        get() = categories.filter { it.type == TransactionType.REVENUE && it.isActive }

    val expenseCategories: List<FinancialCategory>
        get() = categories.filter { it.type == TransactionType.EXPENSE && it.isActive }

    val investmentCategories: List<FinancialCategory>
        get() = categories.filter { it.type == TransactionType.INVESTMENT && it.isActive }

    val coeCategories: List<FinancialCategory>
        get() = categories.filter { it.economicClassification == EconomicClassification.COE && it.isActive }

    val depreciationCategories: List<FinancialCategory>
        get() = categories.filter { it.economicClassification == EconomicClassification.DEPRECIATION && it.isActive }

    val familyLaborCategories: List<FinancialCategory>
        get() = categories.filter { it.economicClassification == EconomicClassification.FAMILY_LABOR && it.isActive }

    val opportunityCapitalCategories: List<FinancialCategory>
        get() = categories.filter { it.economicClassification == EconomicClassification.OPPORTUNITY_CAPITAL && it.isActive }

    val opportunityLandCategories: List<FinancialCategory>
        get() = categories.filter { it.economicClassification == EconomicClassification.OPPORTUNITY_LAND && it.isActive }
}