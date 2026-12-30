package com.leitegestor.presentation.ui.property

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
import com.leitegestor.data.database.entities.MilkingType
import com.leitegestor.data.database.entities.ProductionSystem
import com.leitegestor.data.database.entities.Property
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGNumberField
import com.leitegestor.presentation.ui.components.LGTextField
import com.leitegestor.presentation.ui.components.LGSelectionDialog
import com.leitegestor.presentation.ui.components.LGConfirmDialog
import com.leitegestor.presentation.ui.navigation.NavigationRoutes
import com.leitegestor.presentation.viewmodel.PropertyViewModel
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun PropertyFormScreen(
    propertyId: Long? = null,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    viewModel: PropertyViewModel = hiltViewModel()
) {
    val isEditing = propertyId != null
    val existingProperty = if (isEditing) viewModel.getPropertyById(propertyId!!) else null

    var name by mutableStateOf(existingProperty?.name ?: "")
    var producerName by mutableStateOf(existingProperty?.producerName ?: "")
    var cpfCnpj by mutableStateOf(existingProperty?.cpfCnpj ?: "")
    var municipality by mutableStateOf(existingProperty?.municipality ?: "")
    var state by mutableStateOf(existingProperty?.state ?: "")
    var totalAreaHectares by mutableStateOf(existingProperty?.totalAreaHectares.toPlainString() ?: "")
    var dairyAreaHectares by mutableStateOf(existingProperty?.dairyAreaHectares.toPlainString() ?: "")
    var productionSystem by mutableStateOf(existingProperty?.productionSystem ?: ProductionSystem.PASTURE)
    var milkingType by mutableStateOf(existingProperty?.milkingType ?: MilkingType.MECHANICAL_PIPELINE)
    var dailyMilkingCount by mutableStateOf(existingProperty?.dailyMilkingCount ?: 2)
    var trackingStartDate by mutableStateOf(existingProperty?.trackingStartDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) ?: LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
    var notes by mutableStateOf(existingProperty?.notes ?: "")

    val scrollState = rememberScrollState()
    val snackbarHostState = SnackbarHostState()
    var showError by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var showDeleteConfirmation by mutableStateOf(false)

    val validateForm = {
        name.isNotBlank() && producerName.isNotBlank() && municipality.isNotBlank() && state.isNotBlank()
    }

    val saveProperty = {
        if (!validateForm()) {
            errorMessage = "Preencha todos os campos obrigatórios"
            showError = true
            return@saveProperty
        }

        val property = Property(
            id = propertyId ?: 0,
            name = name.trim(),
            producerName = producerName.trim(),
            cpfCnpj = cpfCnpj.trim().takeIf { it.isNotBlank() },
            municipality = municipality.trim(),
            state = state.trim().uppercase(),
            totalAreaHectares = parseBigDecimal(totalAreaHectares) ?: BigDecimal.ZERO,
            dairyAreaHectares = parseBigDecimal(dairyAreaHectares) ?: BigDecimal.ZERO,
            productionSystem = productionSystem,
            milkingType = milkingType,
            dailyMilkingCount = dailyMilkingCount,
            trackingStartDate = parseDate(trackingStartDate) ?: LocalDate.now(),
            notes = notes.trim().takeIf { it.isNotBlank() },
            isArchived = existingProperty?.isArchived ?: false,
            createdAt = existingProperty?.createdAt ?: java.time.Instant.now(),
            updatedAt = java.time.Instant.now()
        )

        viewModelScope.launch {
            try {
                if (isEditing) {
                    viewModel.updateProperty(property)
                } else {
                    viewModel.createProperty(property)
                }
                onSave()
            } catch (e: Exception) {
                errorMessage = "Erro ao salvar: ${e.message}"
                showError = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = if (isEditing) "Editar Propriedade" else "Nova Propriedade", style = MaterialTheme.typography.titleLarge) },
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
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Basic Info Section
            SectionTitle(title = "Dados Básicos")

            LGTextField(
                label = "Nome da Propriedade *",
                value = name,
                onValueChange = { name = it },
                placeholder = "Ex: Fazenda Santa Maria",
                helperText = "Nome para identificação da propriedade"
            )

            LGTextField(
                label = "Nome do Produtor *",
                value = producerName,
                onValueChange = { producerName = it },
                placeholder = "Ex: João Silva"
            )

            LGTextField(
                label = "CPF/CNPJ",
                value = cpfCnpj,
                onValueChange = { cpfCnpj = it },
                placeholder = "00.000.000/0000-00",
                helperText = "Opcional"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LGTextField(
                    label = "Município *",
                    value = municipality,
                    onValueChange = { municipality = it },
                    placeholder = "Ex: Uberaba",
                    modifier = Modifier.weight(1f)
                )
                LGTextField(
                    label = "Estado *",
                    value = state,
                    onValueChange = { state = it },
                    placeholder = "UF",
                    modifier = Modifier.width(80.dp)
                )
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Area Section
            SectionTitle(title = "Áreas (hectares)")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LGNumberField(
                    label = "Área Total *",
                    value = totalAreaHectares,
                    onValueChange = { totalAreaHectares = it },
                    placeholder = "0,00",
                    suffix = "ha",
                    decimals = 2,
                    modifier = Modifier.weight(1f)
                )
                LGNumberField(
                    label = "Área Leiteira *",
                    value = dairyAreaHectares,
                    onValueChange = { dairyAreaHectares = it },
                    placeholder = "0,00",
                    suffix = "ha",
                    decimals = 2,
                    modifier = Modifier.weight(1f)
                )
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Production System Section
            SectionTitle(title = "Sistema de Produção")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SelectionField(
                    label = "Sistema *",
                    value = getProductionSystemLabel(productionSystem),
                    icon = androidx.compose.material.icons.outlined.Agriculture,
                    onClick = {
                        LGSelectionDialog(
                            title = "Sistema de Produção",
                            items = ProductionSystem.values().toList(),
                            selectedItem = productionSystem,
                            getLabel = ::getProductionSystemLabel,
                            onConfirm = { productionSystem = it },
                            onDismiss = {}
                        )
                    }
                )

                SelectionField(
                    label = "Tipo de Ordenha *",
                    value = getMilkingTypeLabel(milkingType),
                    icon = androidx.compose.material.icons.outlined.Settings,
                    onClick = {
                        LGSelectionDialog(
                            title = "Tipo de Ordenha",
                            items = MilkingType.values().toList(),
                            selectedItem = milkingType,
                            getLabel = ::getMilkingTypeLabel,
                            onConfirm = { milkingType = it },
                            onDismiss = {}
                        )
                    }
                )
            }

            LGNumberField(
                label = "Ordenhas por Dia *",
                value = dailyMilkingCount.toString(),
                onValueChange = { dailyMilkingCount = it.toIntOrNull() ?: 2 },
                placeholder = "2",
                suffix = "x/dia",
                decimals = 0
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Tracking Section
            SectionTitle(title = "Acompanhamento")

            SelectionField(
                label = "Data Início *",
                value = trackingStartDate,
                icon = androidx.compose.material.icons.outlined.CalendarMonth,
                onClick = {
                    // Date picker would go here
                }
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Notes Section
            SectionTitle(title = "Observações")

            LGTextField(
                label = "Observações",
                value = notes,
                onValueChange = { notes = it },
                placeholder = "Informações adicionais...",
                singleLine = false,
                maxLines = 4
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
                    onClick = saveProperty,
                    label = if (isEditing) "Salvar Alterações" else "Cadastrar",
                    variant = ButtonVariant.FILLED,
                    modifier = Modifier.weight(1f)
                )
            }

            if (isEditing) {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
                LGButton(
                    onClick = { showDeleteConfirmation = true },
                    label = "Excluir Propriedade",
                    variant = ButtonVariant.TEXT,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showError && errorMessage != null) {
        viewModelScope.launch {
            snackbarHostState.showSnackbar(errorMessage!!)
            showError = false
        }
    }

    if (showDeleteConfirmation) {
        LGConfirmDialog(
            title = "Excluir Propriedade",
            message = "Tem certeza que deseja excluir '$name'? Esta ação não pode ser desfeita e removerá todos os dados associados.",
            confirmText = "Excluir",
            cancelText = "Cancelar",
            onConfirm = {
                viewModelScope.launch {
                    try {
                        viewModel.deleteProperty(propertyId!!)
                        onSave()
                    } catch (e: Exception) {
                        errorMessage = "Erro ao excluir: ${e.message}"
                        showError = true
                    }
                }
                showDeleteConfirmation = false
            },
            onDismiss = { showDeleteConfirmation = false },
            isDestructive = true
        )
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
fun SelectionField(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = {},
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        readOnly = true,
        label = { Text(text = label, style = MaterialTheme.typography.labelLarge) },
        leadingIcon = { Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
        trailingIcon = {
            Icon(
                imageVector = androidx.compose.material.icons.outlined.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}

fun getProductionSystemLabel(system: ProductionSystem): String {
    return when (system) {
        ProductionSystem.PASTURE -> "A pasto"
        ProductionSystem.SEMI_CONFINED -> "Semi-confinado"
        ProductionSystem.CONFINED -> "Confinado"
        ProductionSystem.COMPOST_BARN -> "Compost Barn"
        ProductionSystem.FREE_STALL -> "Free Stall"
    }
}

fun getMilkingTypeLabel(type: MilkingType): String {
    return when (type) {
        MilkingType.MANUAL -> "Manual"
        MilkingType.MECHANICAL_BUCKET -> "Mecânica - Balde"
        MilkingType.MECHANICAL_PIPELINE -> "Mecânica - Tubulação"
        MilkingType.ROBOTIC -> "Robotizada"
    }
}

fun parseBigDecimal(text: String): BigDecimal? {
    return try {
        val cleaned = text.replace(".", "").replace(",", ".").trim()
        if (cleaned.isEmpty()) null else BigDecimal(cleaned).setScale(2, BigDecimal.ROUND_HALF_UP)
    } catch (e: Exception) {
        null
    }
}

fun parseDate(text: String): LocalDate? {
    return try {
        LocalDate.parse(text, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    } catch (e: Exception) {
        null
    }
}