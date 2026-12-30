package com.leitegestor.presentation.ui.production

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
import com.leitegestor.data.database.entities.ProductionRecord
import com.leitegestor.data.database.entities.Property
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGCard
import com.leitegestor.presentation.ui.components.LGNumberField
import com.leitegestor.presentation.ui.components.LGTextField
import com.leitegestor.presentation.ui.components.LGTextField.DecimalTextField
import com.leitegestor.presentation.viewmodel.DashboardViewModel
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ProductionEntryScreen(
    propertyId: Long,
    onSave: (ProductionRecord) -> Unit,
    onCancel: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    viewModel.setActiveProperty(viewModel.activeProperty!!)

    var morningMilkLiters by mutableStateOf("")
    var afternoonMilkLiters by mutableStateOf("")
    var otherMilkLiters by mutableStateOf("")
    var cowsMilkedCount by mutableStateOf("")
    var commercializedLiters by mutableStateOf("")
    var internalUseLiters by mutableStateOf("")
    var discardedLiters by mutableStateOf("")
    var notes by mutableStateOf("")

    var showError by mutableStateOf(false)
    val snackbarHostState = SnackbarHostState()
    var errorMessage by mutableStateOf<String?>(null)

    val format = java.text.DecimalFormat("#,##0.00", java.text.DecimalFormatSymbols(java.util.Locale("pt", "BR")))

    val morningMilk = parseLiters(morningMilkLiters)
    val afternoonMilk = parseLiters(afternoonMilkLiters)
    val otherMilk = parseLiters(otherMilkLiters)
    val totalMilk = morningMilk + afternoonMilk + otherMilk
    val commercialized = parseLiters(commercializedLiters)
    val internal = parseLiters(internalUseLiters)
    val discarded = parseLiters(discardedLiters)
    val cows = parseInt(cowsMilkedCount)

    val validateForm = {
        morningMilkLiters.isNotBlank() || afternoonMilkLiters.isNotBlank() || otherMilkLiters.isNotBlank()
    }

    val saveRecord = {
        if (!validateForm()) {
            errorMessage = "Registre pelo menos uma ordenha"
            showError = true
            return@saveRecord
        }

        val record = ProductionRecord(
            id = 0L,
            propertyId = propertyId,
            recordDate = LocalDate.now(),
            morningMilkingLiters = morningMilk,
            afternoonMilkingLiters = afternoonMilk,
            otherMilkingsLiters = otherMilk,
            totalLiters = totalMilk,
            commercializedLiters = commercialized,
            internalUseLiters = internal,
            discardedLiters = discarded,
            cowsMilkedCount = cows,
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
                errorMessage = "Erro ao salvar produção: ${e.message}"
                showError = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Lançar Produção", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${format.format(totalMilk)} L",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                ),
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
            // Quick Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatField(label = "Manhã", value = format.format(morningMilk) + " L", icon = androidx.compose.material.icons.outlined.LocalDrink)
                StatField(label = "Tarde", value = format.format(afternoonMilk) + " L", icon = androidx.compose.material.icons.outlined.LocalDrink)
                StatField(label = "Outras", value = format.format(otherMilk) + " L", icon = androidx.compose.material.icons.outlined.LocalDrink)
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

            // Form
            SectionTitle(title = "Dados da Ordenha")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LGTextField(
                    label = "Produção Manhã (L) *",
                    value = morningMilkLiters,
                    onValueChange = { morningMilkLiters = it; /* Recalculate */ }
                        .let { _ ->
                            // Just updating state, total recalculates below
                        },
                    placeholder = "0,00",
                    keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    visualTransformation = androidx.compose.ui.text.input.NumberVisualTransformation(),
                    modifier = Modifier.weight(1f)
                )
                LGTextField(
                    label = "Produção Tarde (L) *",
                    value = afternoonMilkLiters,
                    onValueChange = { afternoonMilkLiters = it },
                    placeholder = "0,00",
                    keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    visualTransformation = androidx.compose.ui.text.input.NumberVisualTransformation(),
                    modifier = Modifier.weight(1f)
                )
            }

            LGTextField(
                label = "Outras Ordenhas (L)",
                value = otherMilkLiters,
                onValueChange = { otherMilkLiters = it },
                placeholder = "0,00",
                keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                visualTransformation = androidx.compose.ui.text.input.NumberVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Cows Count
            LGNumberField(
                label = "Quantidade de Vacas Ordenhadas *",
                value = cowsMilkedCount,
                onValueChange = { cowsMilkedCount = it.toString() },
                placeholder = "0",
                suffix = "vacas",
                decimals = 0,
                modifier = Modifier.fillMaxWidth()
            )

            // Auto Calculations Preview
            SectionTitle(title = "Total Auto-Calculado")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CalcField(label = "Total Produzido", value = format.format(totalMilk) + " L")
                CalcField(label = "Descartado", value = format.format(discarded) + " L")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CalcField(label = "Comercializado", value = format.format(commercialized) + " L")
                CalcField(label = "Uso Interno", value = format.format(internal) + " L")
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Notes
            LGTextField(
                label = "Observações",
                value = notes,
                onValueChange = { notes = it },
                placeholder = "Ex: Alta produção, vaca com mastite, etc.",
                singleLine = false,
                maxLines = 3
            )

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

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
                    label = "Salvar Produção",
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
fun StatField(label: String, value: String, icon: ImageVector) {
    LGCard(modifier = Modifier.weight(1f).height(60.dp)) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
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

fun parseLiters(text: String): BigDecimal {
    return try {
        val cleaned = text.replace(".", "").replace(",", ".").trim()
        if (cleaned.isEmpty()) BigDecimal.ZERO else BigDecimal(cleaned).setScale(2, BigDecimal.ROUND_HALF_UP)
    } catch (e: Exception) {
        BigDecimal.ZERO
    }
}

fun parseInt(text: String): Int {
    return try { text.trim().toIntOrNull() ?: 0 } catch (e: Exception) { 0 }
}