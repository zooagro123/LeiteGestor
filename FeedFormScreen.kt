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
import com.leitegestor.data.database.entities.FeedCategory
import com.leitegestor.data.database.entities.FeedUnit
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGNumberField
import com.leitegestor.presentation.ui.components.LGTextField
import com.leitegestor.presentation.ui.components.LGSelectionDialog
import com.leitegestor.presentation.ui.components.LGConfirmDialog
import com.leitegestor.presentation.viewmodel.FeedViewModel
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun FeedFormScreen(
    propertyId: Long,
    feedId: Long? = null,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    viewModel: FeedViewModel = hiltViewModel()
) {
    viewModel.setPropertyId(propertyId)

    val isEditing = feedId != null
    val existingFeed = if (isEditing) viewModel.getFeedById(feedId!!) else null

    var name by mutableStateOf(existingFeed?.name ?: "")
    var category by mutableStateOf(existingFeed?.category ?: FeedCategory.ROUGHAGE)
    var unit by mutableStateOf(existingFeed?.unit ?: FeedUnit.KG)
    var dryMatterPercent by mutableStateOf(existingFeed?.dryMatterPercent.toPlainString() ?: "")
    var crudeProteinPercent by mutableStateOf(existingFeed?.crudeProteinPercent.toPlainString() ?: "")
    var ndtPercent by mutableStateOf(existingFeed?.ndtPercent.toPlainString() ?: "")
    var ndfPercent by mutableStateOf(existingFeed?.ndfPercent.toPlainString() ?: "")
    var pricePerUnit by mutableStateOf(existingFeed?.pricePerUnit.toPlainString() ?: "")
    var priceUpdateDate by mutableStateOf(existingFeed?.priceUpdateDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) ?: LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
    var notes by mutableStateOf(existingFeed?.notes ?: "")
    var isActive by mutableStateOf(existingFeed?.isActive ?: true)

    val scrollState = rememberScrollState()
    val snackbarHostState = SnackbarHostState()
    var showError by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var showDeleteConfirmation by mutableStateOf(false)

    val validateForm = {
        name.isNotBlank() && dryMatterPercent.isNotBlank() && pricePerUnit.isNotBlank()
    }

    val saveFeed = {
        if (!validateForm()) {
            errorMessage = "Preencha nome, matéria seca e preço"
            showError = true
            return@saveFeed
        }

        val feed = Feed(
            id = feedId ?: 0,
            propertyId = propertyId,
            name = name.trim(),
            category = category,
            unit = unit,
            dryMatterPercent = parseBigDecimal(dryMatterPercent) ?: BigDecimal.ZERO,
            crudeProteinPercent = parseBigDecimal(crudeProteinPercent) ?: BigDecimal.ZERO,
            ndtPercent = parseBigDecimal(ndtPercent) ?: BigDecimal.ZERO,
            ndfPercent = parseBigDecimal(ndfPercent) ?: BigDecimal.ZERO,
            pricePerUnit = parseBigDecimal(pricePerUnit) ?: BigDecimal.ZERO,
            priceUpdateDate = parseDate(priceUpdateDate) ?: LocalDate.now(),
            notes = notes.trim().takeIf { it.isNotBlank() },
            isActive = isActive,
            createdAt = existingFeed?.createdAt ?: java.time.Instant.now(),
            updatedAt = java.time.Instant.now()
        )

        viewModelScope.launch {
            try {
                if (isEditing) {
                    viewModel.updateFeed(feed)
                } else {
                    viewModel.createFeed(feed)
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
                title = { Text(text = if (isEditing) "Editar Alimento" else "Novo Alimento", style = MaterialTheme.typography.titleLarge) },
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
            SectionTitle(title = "Identificação")

            LGTextField(
                label = "Nome do Alimento *",
                value = name,
                onValueChange = { name = it },
                placeholder = "Ex: Silagem de Milho, Farelo de Soja"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SelectionField(
                    label = "Categoria *",
                    value = getCategoryLabel(category),
                    icon = androidx.compose.material.icons.outlined.Category,
                    onClick = {
                        LGSelectionDialog(
                            title = "Categoria",
                            items = FeedCategory.values().toList(),
                            selectedItem = category,
                            getLabel = ::getCategoryLabel,
                            onConfirm = { category = it },
                            onDismiss = {}
                        )
                    },
                    modifier = Modifier.weight(1f)
                )

                SelectionField(
                    label = "Unidade *",
                    value = unit.name,
                    icon = androidx.compose.material.icons.outlined.Straighten,
                    onClick = {
                        LGSelectionDialog(
                            title = "Unidade de Medida",
                            items = FeedUnit.values().toList(),
                            selectedItem = unit,
                            getLabel = { it.name },
                            onConfirm = { unit = it },
                            onDismiss = {}
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Nutritional Composition Section
            SectionTitle(title = "Composição Nutricional (base matéria natural)")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LGNumberField(
                    label = "Matéria Seca (%) *",
                    value = dryMatterPercent,
                    onValueChange = { dryMatterPercent = it },
                    placeholder = "0,00",
                    suffix = "%",
                    decimals = 2,
                    modifier = Modifier.weight(1f)
                )
                LGNumberField(
                    label = "Proteína Bruta (%) *",
                    value = crudeProteinPercent,
                    onValueChange = { crudeProteinPercent = it },
                    placeholder = "0,00",
                    suffix = "%",
                    decimals = 2,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LGNumberField(
                    label = "NDT (%)",
                    value = ndtPercent,
                    onValueChange = { ndtPercent = it },
                    placeholder = "0,00",
                    suffix = "%",
                    decimals = 2,
                    modifier = Modifier.weight(1f)
                )
                LGNumberField(
                    label = "FDN (%)",
                    value = ndfPercent,
                    onValueChange = { ndfPercent = it },
                    placeholder = "0,00",
                    suffix = "%",
                    decimals = 2,
                    modifier = Modifier.weight(1f)
                )
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Pricing Section
            SectionTitle(title = "Preço")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LGNumberField(
                    label = "Preço por ${unit.name} *",
                    value = pricePerUnit,
                    onValueChange = { pricePerUnit = it },
                    placeholder = "0,00",
                    suffix = unit.name,
                    decimals = 2,
                    modifier = Modifier.weight(1f)
                )
                SelectionField(
                    label = "Data Atualização *",
                    value = priceUpdateDate,
                    icon = androidx.compose.material.icons.outlined.CalendarMonth,
                    onClick = { /* Date picker */ }
                )
            }

            // Show calculated price per kg DM
            if (dryMatterPercent.isNotBlank() && pricePerUnit.isNotBlank()) {
                val dm = parseBigDecimal(dryMatterPercent)
                val price = parseBigDecimal(pricePerUnit)
                if (dm != null && price != null && dm > BigDecimal.ZERO) {
                    val pricePerKg = if (unit == FeedUnit.TON) price / BigDecimal(1000) else price
                    val dmPrice = (pricePerKg / (dm / BigDecimal(100))).setScale(2, java.math.RoundingMode.HALF_UP)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Preço/kg MS: ${formatCurrency(dmPrice)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Status Section
            SectionTitle(title = "Status")

            androidx.compose.material3.Switch(
                checked = isActive,
                onCheckedChange = { isActive = it },
                colors = androidx.compose.material3.SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Text(
                    text = if (isActive) "Alimento ativo para uso" else "Alimento inativo (não aparece em listas)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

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
                    onClick = saveFeed,
                    label = if (isEditing) "Salvar Alterações" else "Cadastrar",
                    variant = ButtonVariant.FILLED,
                    modifier = Modifier.weight(1f)
                )
            }

            if (isEditing) {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
                LGButton(
                    onClick = { showDeleteConfirmation = true },
                    label = "Excluir Alimento",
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
            title = "Excluir Alimento",
            message = "Tem certeza que deseja excluir '$name'? Lançamentos de consumo associados serão mantidos.",
            confirmText = "Excluir",
            cancelText = "Cancelar",
            onConfirm = {
                viewModelScope.launch {
                    try {
                        viewModel.deleteFeed(feedId!!)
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = {},
        modifier = modifier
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

fun getCategoryLabel(category: FeedCategory): String {
    return when (category) {
        FeedCategory.ROUGHAGE -> "Volumoso"
        FeedCategory.CONCENTRATE -> "Concentrado"
        FeedCategory.SILAGE -> "Silagem"
        FeedCategory.HAY -> "Feno"
        FeedCategory.PASTURE -> "Pastagem"
        FeedCategory.MINERAL_SUPPLEMENT -> "Suplemento Mineral"
        FeedCategory.NUCLEUS -> "Núcleo"
        FeedCategory.OTHER -> "Outro"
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

fun formatCurrency(value: BigDecimal): String {
    val symbols = java.text.DecimalFormatSymbols(java.util.Locale("pt", "BR"))
    symbols.decimalSeparator = ','
    symbols.groupingSeparator = '.'
    val format = java.text.DecimalFormat("¤ #,##0.00", symbols)
    format.currency = java.util.Currency.getInstance("BRL")
    return format.format(value)
}