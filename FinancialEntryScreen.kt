package com.leitegestor.presentation.ui.financial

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
import com.leitegestor.data.database.entities.FinancialTransaction
import com.leitegestor.data.database.entities.TransactionType
import com.leitegestor.data.database.entities.TransactionStatus
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGCard
import com.leitegestor.presentation.ui.components.LGNumberField
import com.leitegestor.presentation.ui.components.LGTextField
import com.leitegestor.presentation.ui.components.LGSelectionDialog
import com.leitegestor.presentation.ui.components.LGConfirmDialog
import com.leitegestor.presentation.viewmodel.FinancialCategoryViewModel
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@Composable
fun FinancialEntryScreen(
    propertyId: Long,
    transactionType: TransactionType,
    onSave: (FinancialTransaction) -> Unit,
    onCancel: () -> Unit,
    viewModel: FinancialCategoryViewModel = hiltViewModel()
) {
    viewModel.setPropertyId(propertyId)

    var description by mutableStateOf("")
    var quantity by mutableStateOf("1")
    var unit by mutableStateOf(TransactionUnit.LITER)
    var unitValue by mutableStateOf("")
    var totalValue by mutableStateOf("")
    var counterpart by mutableStateOf("")
    var paymentMethod by mutableStateOf(TransactionStatus.PENDING)
    var notes by mutableStateOf("")
    var date by mutableStateOf(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))

    var showError by mutableStateOf(false)
    val snackbarHostState = SnackbarHostState()
    var errorMessage by mutableStateOf<String?>(null)

    val format = java.text.DecimalFormat("#,##0.00", java.text.DecimalFormatSymbols(java.util.Locale("pt", "BR")))

    val morningMilkLiters = ""
    val afternoonMilkLiters = ""

    val validateForm = {
        description.isNotBlank() && unitValue.isNotBlank()
    }

    val totalValueCalc = {
        val uv = parseBigDecimal(unitValue)
        val q = parseQuantity()
        uv?.multiply(q).setScale(2, java.math.RoundingMode.HALF_UP) ?: BigDecimal.ZERO
    }

    val saveRecord = {
        if (!validateForm()) {
            errorMessage = "Preencha descrição e valor unitário"
            showError = true
            return@saveRecord
        }

        val transaction = FinancialTransaction(
            id = 0L,
            propertyId = propertyId,
            transactionDate = LocalDate.now(),
            type = transactionType,
            categoryId = viewModel.revenueCategories.firstOrNull()?.id ?: 0L,
            description = description.trim(),
            quantity = parseQuantity(),
            unit = unit,
            unitValue = parseBigDecimal(unitValue) ?: BigDecimal.ZERO,
            totalValue = totalValueCalc,
            counterpart = counterpart.trim().takeIf { it.isNotBlank() },
            paymentMethod = paymentMethod,
            status = TransactionStatus.PENDING,
            notes = notes.trim().takeIf { it.isNotBlank() },
            createdAt = java.time.Instant.now(),
            updatedAt = java.time.Instant.now()
        )

        viewModelScope.launch {
            try {
                viewModelScope.launch {
                    onSave(transaction)
                }
                onCancel()
            } catch (e: Exception) {
                errorMessage = "Erro ao salvar lançamento: ${e.message}"
                showError = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = when (transactionType) {
                        TransactionType.REVENUE -> "Lançar Receita"
                        TransactionType.EXPENSE -> "Lançar Despesa"
                        TransactionType.INVESTMENT -> "Registrar Investimento"
                        else -> "Lançamento Financeiro"
                    }, style = MaterialTheme.typography.titleLarge)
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
            // Quick info row based on type
            TypeInfoRow(transactionType = transactionType)

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Form
            SectionTitle(title = "Dados do Lançamento")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LGTextField(
                    label = "Descrição *",
                    value = description,
                    onValueChange = { description = it },
                    placeholder = "Ex: Venda de leite, ração comprada, compra de vaca, energia elétrica"
                )
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LGTextField(
                    label = "Quantidade",
                    value = quantity,
                    onValueChange = { quantity = it },
                    placeholder = "0",
                    keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    visualTransformation = androidx.compose.ui.text.input.NumberVisualTransformation(),
                    modifier = Modifier.weight(1f)
                )
                LGTextField(
                    label = "Valor Unit. (R$) *",
                    value = unitValue,
                    onValueChange = { unitValue = it },
                    placeholder = "0,00",
                    keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    visualTransformation = androidx.compose.ui.text.input.NumberVisualTransformation(),
                    modifier = Modifier.weight(1f)
                )
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Auto total
            if (validateForm) {
                LGCard {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Total: ${format.format(totalValueCalc)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "R$ - ${quantity} ${unit.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Additional fields based on type
            when (transactionType) {
                TransactionType.EXPENSE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LGSelectionDialog(
                            title = "Categoria",
                            items = viewModel.expenseCategories,
                            selectedItem = null,
                            getLabel = { it.name },
                            onConfirm = { cat ->
                                // category selection done elsewhere
                            },
                            onDismiss = {}
                        ).let { dialog ->
                            dialog
                        }
                    }
                    LGTextField(
                        label = "Fornecedor",
                        value = counterpart,
                        onValueChange = { counterpart = it },
                        placeholder = "Ex: Cooperativa, Mercado, etc."
                    )
                }
                TransactionType.INVESTMENT -> {
                    LGTextField(
                        label = "Descrição do Bem",
                        value = description,
                        onValueChange = { description = it },
                        placeholder = "Ex: Compra de vaca Holandesa, máquina de ordenhar, construção de curral"
                    )
                    LGNumberField(
                        label = "Valor Aquisição (R$)",
                        value = unitValue,
                        onValueChange = { unitValue = it },
                        placeholder = "0,00",
                        suffix = "R$",
                        decimals = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LGNumberField(
                        label = "Vida Útil (anos)",
                        value = "",
                        onValueChange = {},
                        placeholder = "Ex: 10",
                        suffix = "anos",
                        decimals = 0,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LGTextField(
                        label = "Valor Residual (R$)",
                        value = "",
                        onValueChange = {},
                        placeholder = "Ex: 2000",
                        suffix = "R$",
                        decimals = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Notes
            LGTextField(
                label = "Observações",
                value = notes,
                onValueChange = { notes = it },
                placeholder = "Informações adicionais...",
                singleLine = false,
                maxLines = 3
            )

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Transaction Date
            LGTextField(
                label = "Data (DD/MM/AAAA) *",
                value = date,
                onValueChange = { date = it },
                placeholder = "31/12/2024",
                keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Date),
                visualTransformation = androidx.compose.ui.text.input.DatePickerVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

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
                    label = "Salvar Lançamento",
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
fun TypeInfoRow(transactionType: TransactionType) {
    when (transactionType) {
        TransactionType.REVENUE -> {
            LGCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row {
                        Icon(
                            imageVector = androidx.compose.material.icons.outlined.TrendingUp,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Receita",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "Increase in revenue / income",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        TransactionType.EXPENSE -> {
            LGCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row {
                        Icon(
                            imageVector = androidx.compose.material.icons.outlined.TrendingDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Despesa",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "Decrease in assets / increase in costs",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        TransactionType.INVESTMENT -> {
            LGCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row {
                        Icon(
                            imageVector = androidx.compose.material.icons.outlined.AccountBalance,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.info,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Investimento",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.info,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "Capital expenditure / asset acquisition",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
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

fun parseBigDecimal(text: String): java.math.BigDecimal? {
    return try {
        val cleaned = text.replace(".", "").replace(",", ".").trim()
        if (cleaned.isEmpty()) null else java.math.BigDecimal(cleaned).setScale(2, java.math.RoundingMode.HALF_UP)
    } catch (e: Exception) {
        null
    }
}

fun parseQuantity(): java.math.BigDecimal {
    return try {
        val cleaned = quantity.replace(".", "").replace(",", ".").trim()
        if (cleaned.isEmpty()) java.math.BigDecimal.ZERO else java.math.BigDecimal(cleaned).setScale(2, java.math.RoundingMode.HALF_UP)
    } catch (e: Exception) {
        java.math.BigDecimal.ZERO
    }
}

fun formatCurrency(value: java.math.BigDecimal): String {
    val symbols = java.text.DecimalFormatSymbols(java.util.Locale("pt", "BR"))
    symbols.decimalSeparator = ','
    symbols.groupingSeparator = '.'
    val format = java.text.DecimalFormat("¤ #,##0.00", symbols)
    format.currency = java.util.Currency.getInstance("BRL")
    return format.format(value)
}

enum class TransactionUnit {
    LITER, KG, HEAD, HECTARE, UNIT, MONTH, SERVICE
}

@Composable
fun FinancialUnitChip(unit: TransactionUnit) {
    val (label, color) = when (unit) {
        TransactionUnit.LITER -> "L" to Color(0xFF1B5E20)
        TransactionUnit.KG -> "Kg" to Color(0xFF2E7D32)
        TransactionUnit.HEAD -> "Cabeça" to Color(0xFF6A1B9A)
        TransactionUnit.HECTARE -> "ha" to Color(0xFF8D6E63)
        TransactionUnit.UNIT -> "Un." to Color(0xFF0D47A1)
        TransactionUnit.MONTH -> "Mês" to Color(0xFF8E24AA)
        TransactionUnit.SERVICE -> "Serv." to Color(0xFF0277BD)
    }

    androidx.compose.material3.Chip(
        onClick = {},
        label = { Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary) },
        colors = androidx.compose.material3.ChipDefaults.chipColors(containerColor = color)
    )
}