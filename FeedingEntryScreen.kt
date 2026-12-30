package com.leitegestor.presentation.ui.feeding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewModelScope
import com.leitegestor.data.database.entities.Feed
import com.leitegestor.data.database.entities.FeedingRecord
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGCard
import com.leitegestor.presentation.ui.components.LGNumberField
import com.leitegestor.presentation.ui.components.LGTextField
import com.leitegestor.presentation.viewmodel.FeedViewModel
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun FeedingEntryScreen(
    propertyId: Long,
    onSave: (FeedingRecord) -> Unit,
    onCancel: () -> Unit,
    viewModel: FeedViewModel = hiltViewModel()
) {
    viewModel.setPropertyId(propertyId)

    var feedId by mutableStateOf<Long?>(null)
    var quantitySupplied by mutableStateOf("")
    var quantityLeftovers by mutableStateOf("")
    var animalsCount by mutableStateOf("")
    var animalCategory by mutableStateOf(AnimalCategory.LACTATING_COW)
    var notes by mutableStateOf("")
    var recordDate by mutableStateOf(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))

    var showError by mutableStateOf(false)
    val snackbarHostState = SnackbarHostState()
    var errorMessage by mutableStateOf<String?>(null)

    val format = java.text.DecimalFormat("#,##0.00", java.text.DecimalFormatSymbols(java.util.Locale("pt", "BR")))

    val quantitySuppliedDecimal = parseBigDecimal(quantitySupplied)
    val leftoversDecimal = parseBigDecimal(quantityLeftovers)
    val consumed = quantitySuppliedDecimal - leftoversDecimal

    val validateForm = {
        feedId != null && quantitySupplied.isNotBlank() && animalsCount.isNotBlank()
    }

    val saveRecord = {
        if (!validateForm()) {
            errorMessage = "Preencha todos os campos obrigatórios"
            showError = true
            return@saveRecord
        }

        val record = FeedingRecord(
            id = 0L,
            propertyId = propertyId,
            feedId = feedId!!,
            recordDate = LocalDate.now(),
            quantitySupplied = quantitySuppliedDecimal ?: BigDecimal.ZERO,
            quantityLeftovers = leftoversDecimal ?: BigDecimal.ZERO,
            animalsCount = parseInt(animalsCount),
            animalCategory = animalCategory,
            totalCost = BigDecimal.ZERO, // Will be calculated later
            notes = notes.trim().takeIf { it.isNotBlank() },
            createdAt = java.time.Instant.now(),
            updatedAt = java.time.Instant.now()
        )

        viewModelScope.launch {
            try {
                viewModelScope.launch {
                    onSave(record)
                }
                onCancel()
            } catch (e: Exception) {
                errorMessage = "Erro ao registrar consumo: ${e.message}"
                showError = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Registrar Consumo Alimentar", style = MaterialTheme.typography.titleLarge)
                },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onCancel) {
                        Icon(
                            imageVector = androidx.compose.material.icons.outlined.ArrowBack,
                            contentDescription = "Voltar",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Feed selection
            LGTextField(
                label = "Alimento *",
                value = viewModel.getFeedById(feedId)?.name ?: "Selecionar alimento",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth()
            )

            androidx.compose.material3.OutlinedTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clickable {
                        // Open feed selector
                    },
                readOnly = true,
                label = { Text(text = "Selecionar", style = MaterialTheme.typography.labelLarge) },
                trailingIcon = {
                    Icon(imageVector = androidx.compose.material.icons.outlined.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Form fields
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LGNumberField(
                    label = "Quantidade Fornecida (${feedId != null && viewModel.getFeedById(feedId)?.unit.name != null ? viewModel.getFeedById(feedId).unit.name : "KG")} *)",
                    value = quantitySupplied,
                    onValueChange = { quantitySupplied = it },
                    placeholder = "0,00",
                    suffix = viewModel.getFeedById(feedId)?.unit.name ?: "",
                    decimals = 2,
                    modifier = Modifier.weight(1f)
                )
                LGNumberField(
                    label = "Animais Atendidos *",
                    value = animalsCount,
                    onValueChange = { animalsCount = it },
                    placeholder = "0",
                    suffix = "animais",
                    decimals = 0,
                    modifier = Modifier.weight(1f)
                )
            }

            LGTextField(
                label = "Sobras (opcional)",
                value = quantityLeftovers,
                onValueChange = { quantityLeftovers = it },
                placeholder = "0,00",
                keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                visualTransformation = androidx.compose.ui.text.input.NumberVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Category
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SelectionField(
                    label = "Categoria Animal *",
                    value = getCategoryLabel(animalCategory),
                    icon = androidx.compose.material.icons.outlined.Category,
                    onClick = {
                        LGSelectionDialog(
                            title = "Categoria Animal",
                            items = AnimalCategory.values().toList(),
                            selectedItem = animalCategory,
                            getLabel = ::getCategoryLabel,
                            onConfirm = { animalCategory = it },
                            onDismiss = {}
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Date
            LGTextField(
                label = "Data (DD/MM/AAAA) *",
                value = recordDate,
                onValueChange = { recordDate = it },
                placeholder = "31/12/2024",
                keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Date),
                visualTransformation = androidx.compose.ui.text.input.DatePickerVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Notes
            LGTextField(
                label = "Observações",
                value = notes,
                onValueChange = { notes = it },
                placeholder = "Ex: Cocho vazio, animais rejeitaram, etc.",
                singleLine = false,
                maxLines = 3
            )

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Auto calculation preview
            LGCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CalcField(label = "Fornecida", value = format.format(quantitySuppliedDecimal ?: BigDecimal.ZERO))
                        CalcField(label = "Sobras", value = format.format(leftoversDecimal ?: BigDecimal.ZERO))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CalcField(label = "Consumida", value = format.format(consumed))
                        CalcField(label = "Animais", value = animalsCount)
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LGButton(
                    onClick = onCancel,
                    label = "Cancelar",
                    variant = ButtonVariant.OUTLINED,
                    modifier = Modifier.weight(1f)
                )
                LGButton(
                    onClick = saveRecord,
                    label = "Registrar Consumo",
                    variant = ButtonVariant.FILLED,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    )

    if (showError && errorMessage != null) {
        viewModelScope.launch {
            snackbarHostState.showSnackbar(errorMessage!!)
            showError = false
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    )
}

@Composable
fun CalcField(label: String, value: String) {
    LGCard {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

fun parseBigDecimal(text: String): java.math.BigDecimal? {
    return try {
        val cleaned = text.replace(".", "").replace(",", ".").trim()
        if (cleaned.isEmpty()) null else java.math.BigDecimal(cleaned).setScale(2, java.math.RoundingMode.HALF_UP)
    } catch (e: Exception) {
        null
    }
}

fun parseInt(text: String): Int {
    return try { text.trim().toIntOrNull() ?: 0 } catch (e: Exception) { 0 }
}

fun getCategoryLabel(category: AnimalCategory): String {
    return when (category) {
        AnimalCategory.CALF -> "Bezerra"
        AnimalCategory.HEIFER -> "Novilha"
        AnimalCategory.PREGNANT_HEIFER -> "Novilha Prenhe"
        AnimalCategory.LACTATING_COW -> "Vaca em Lactação"
        AnimalCategory.DRY_COW -> "Vaca Seca"
        AnimalCategory.PREGNANT_COW -> "Vaca Prenhe"
        AnimalCategory.BULL -> "Touro"
        AnimalCategory.OTHER -> "Outro"
    }
}