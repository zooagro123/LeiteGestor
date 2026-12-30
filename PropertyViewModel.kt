package com.leitegestor.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leitegestor.data.database.entities.Property
import com.leitegestor.data.repository.PropertyRepository
import dagger.hilt.android.scopes.ActivityRetainedScoped
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PropertyViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository
) : ViewModel() {

    // State
    var properties by mutableStateOf<List<Property>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadProperties()
    }

    fun loadProperties() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                propertyRepository.getAll().collect { props ->
                    properties = props
                    isLoading = false
                }
            } catch (e: Exception) {
                errorMessage = "Erro ao carregar propriedades: ${e.message}"
                isLoading = false
            }
        }
    }

    suspend fun createProperty(property: Property): Long {
        isLoading = true
        errorMessage = null
        return try {
            val id = propertyRepository.insert(property)
            loadProperties()
            id
        } catch (e: Exception) {
            errorMessage = "Erro ao criar propriedade: ${e.message}"
            throw e
        } finally {
            isLoading = false
        }
    }

    suspend fun updateProperty(property: Property) {
        isLoading = true
        errorMessage = null
        try {
            propertyRepository.update(property)
            loadProperties()
        } catch (e: Exception) {
            errorMessage = "Erro ao atualizar propriedade: ${e.message}"
            throw e
        } finally {
            isLoading = false
        }
    }

    suspend fun deleteProperty(id: Long) {
        isLoading = true
        errorMessage = null
        try {
            propertyRepository.delete(id)
            loadProperties()
        } catch (e: Exception) {
            errorMessage = "Erro ao excluir propriedade: ${e.message}"
            throw e
        } finally {
            isLoading = false
        }
    }

    suspend fun setArchived(id: Long, archived: Boolean) {
        isLoading = true
        errorMessage = null
        try {
            propertyRepository.setArchived(id, archived)
            loadProperties()
        } catch (e: Exception) {
            errorMessage = "Erro ao arquivar propriedade: ${e.message}"
            throw e
        } finally {
            isLoading = false
        }
    }

    fun getPropertyById(id: Long): Property? {
        return properties.find { it.id == id }
    }

    val activeProperties: List<Property>
        get() = properties.filter { !it.isArchived }

    val archivedProperties: List<Property>
        get() = properties.filter { it.isArchived }
}