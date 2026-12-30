package com.leitegestor.presentation.ui.financial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.leitegestor.data.database.entities.EconomicClassification
import com.leitegestor.data.database.entities.FinancialCategory
import com.leitegestor.data.database.entities.TransactionType
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGCard
import com.leitegestor.presentation.ui.components.LGEmptyState
import com.leitegestor.presentation.ui.components.LGFAB
import com.leitegestor.presentation.ui.components.LGTextField
import com.leitegestor.presentation.ui.navigation.NavigationRoutes
import com.leitegestor.presentation.viewmodel.FinancialCategoryViewModel
import kotlinx.coroutines.launch

@Composable
fun FinancialCategoryListScreen(
    propertyId: Long,
    onAddCategory: () -> Unit,
    onEditCategory: (Long) -> Unit,
    viewModel: FinancialCategoryViewModel = hiltViewModel()
) {
    viewModel.setPropertyId(propertyId)

    val filteredCategories = viewModel.filteredCategories
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    var searchQuery by mutableStateOf("")
    var showFilters by mutableStateOf(false)
    var selectedType by mutableStateOf<TransactionType?>(viewModel.selectedType)
    var selectedClassification by mutableStateOf<EconomicClassification?>(viewModel.selectedClassification)
    var showOnlyActive by mutableStateOf(viewModel.showOnlyActive)

    val snackbarHostState = SnackbarHostState()
    var showError by mutableStateOf(false)

    if (errorMessage != null && !showError) {
        showError = true
        viewModelScope.launch {
            snackbarHostState.showSnackbar(errorMessage!!)
            showError = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (showFilters) {
                        LGTextField(
                            label = "Buscar",
                            value = searchQuery,
                            onValueChange = { searchQuery = it; viewModel.setSearchQuery(it) },
                            placeholder = "Nome da categoria...",
                            leadingIcon = androidx.compose.material.icons.outlined.Search,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(text = "Categorias Financeiras", style = MaterialTheme.typography.titleLarge)
                    }
                },
                navigationIcon = {
                    if (showFilters) {
                        androidx.compose.material3.IconButton(onClick = { showFilters = false }) {
                            Icon(
                                imageVector = androidx.compose.material.icons.outlined.Close,
                                contentDescription = "Fechar busca",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                actions = {
                    if (!showFilters) {
                        androidx.compose.material3.IconButton(onClick = { showFilters = true }) {
                            Icon(
                                imageVector = androidx.compose.material.icons.outlined.Search,
                                contentDescription = "Buscar",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        androidx.compose.material3.IconButton(onClick = { /* Filter dialog */ }) {
                            Icon(
                                imageVector = androidx.compose.material.icons.outlined.FilterList,
                                contentDescription = "Filtrar",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        floatingActionButton = {
            LGFAB(
                onClick = onAddCategory,
                icon = androidx.compose.material.icons.outlined.Add,
                contentDescription = "Adicionar categoria"
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Summary by Type
            SummaryRow(viewModel = viewModel)

            // Filters Bar
            if (showFilters || selectedType != null || selectedClassification != null || !showOnlyActive) {
                FiltersBar(
                    selectedType = selectedType,
                    selectedClassification = selectedClassification,
                    showOnlyActive = showOnlyActive,
                    onTypeChange = { type ->
                        selectedType = type
                        viewModel.setTypeFilter(type)
                    },
                    onClassificationChange = { classification ->
                        selectedClassification = classification
                        viewModel.setClassificationFilter(classification)
                    },
                    onActiveChange = { show ->
                        showOnlyActive = show
                        viewModel.setShowOnlyActive(show)
                    },
                    onClear = {
                        searchQuery = ""
                        selectedType = null
                        selectedClassification = null
                        showOnlyActive = true
                        viewModel.clearFilters()
                        showFilters = false
                    }
                )
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

            // Categories List
            if (isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .align(Alignment.CenterHorizontally)
                )
            } else if (filteredCategories.isEmpty()) {
                LGEmptyState(
                    modifier = Modifier.fillMaxSize(),
                    icon = androidx.compose.material.icons.outlined.Category,
                    title = searchQuery.isNotBlank() ? "Nenhuma categoria encontrada" : "Nenhuma categoria cadastrada",
                    message = if (searchQuery.isNotBlank()) {
                        "Tente alterar a busca ou filtros"
                    } else {
                        "Crie categorias para organizar receitas, despesas e investimentos"
                    },
                    actionLabel = "Criar Categoria",
                    onActionClick = onAddCategory
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
                ) {
                    items(filteredCategories) { category ->
                        CategoryListItem(
                            category = category,
                            onClick = { /* Detail */ },
                            onEdit = { onEditCategory(category.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryRow(viewModel: FinancialCategoryViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SummaryCard(
            label = "Receitas",
            value = viewModel.revenueCategories.size.toString(),
            icon = androidx.compose.material.icons.outlined.TrendingUp,
            color = Color(0xFF2E7D32)
        )
        SummaryCard(
            label = "Despesas",
            value = viewModel.expenseCategories.size.toString(),
            icon = androidx.compose.material.icons.outlined.TrendingDown,
            color = MaterialTheme.colorScheme.error
        )
        SummaryCard(
            label = "Investimentos",
            value = viewModel.investmentCategories.size.toString(),
            icon = androidx.compose.material.icons.outlined.AccountBalance,
            color = MaterialTheme.colorScheme.info
        )
        SummaryCard(
            label = "COE",
            value = viewModel.coeCategories.size.toString(),
            icon = androidx.compose.material.icons.outlined.Calculate,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun SummaryCard(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color
) {
    LGCard(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .height(70.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun FiltersBar(
    selectedType: TransactionType?,
    selectedClassification: EconomicClassification?,
    showOnlyActive: Boolean,
    onTypeChange: (TransactionType?) -> Unit,
    onClassificationChange: (EconomicClassification?) -> Unit,
    onActiveChange: (Boolean) -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.material3.FilterChip(
                selected = selectedType != null,
                onClick = { /* Show type picker */ },
                label = { Text(text = selectedType?.let { getTypeLabel(it) } ?: "Tipo", style = MaterialTheme.typography.labelMedium) },
                leadingIcon = { Icon(imageVector = androidx.compose.material.icons.outlined.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                modifier = Modifier.weight(1f)
            )
            androidx.compose.material3.FilterChip(
                selected = selectedClassification != null,
                onClick = { /* Show classification picker */ },
                label = { Text(text = selectedClassification?.let { getClassificationLabel(it) } ?: "Classificação", style = MaterialTheme.typography.labelMedium) },
                leadingIcon = { Icon(imageVector = androidx.compose.material.icons.outlined.Category, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                modifier = Modifier.weight(1f)
            )
            androidx.compose.material3.FilterChip(
                selected = !showOnlyActive,
                onClick = { onActiveChange(!showOnlyActive) },
                label = { Text(text = if (showOnlyActive) "Apenas Ativas" : "Todas", style = MaterialTheme.typography.labelMedium) },
                leadingIcon = { Icon(imageVector = androidx.compose.material.icons.outlined.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                modifier = Modifier.weight(1f)
            )
            androidx.compose.material3.IconButton(onClick = onClear) {
                Icon(
                    imageVector = androidx.compose.material.icons.outlined.Clear,
                    contentDescription = "Limpar filtros",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CategoryListItem(
    category: FinancialCategory,
    onClick: () -> Unit,
    onEdit: () -> Unit
) {
    LGCard(onClick = onClick) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TypeIcon(type = category.type, size = 24.dp)
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                    if (!category.isActive) {
                        androidx.compose.material3.Chip(
                            onClick = {},
                            label = { Text("Inativa", style = MaterialTheme.typography.labelSmall) },
                            colors = androidx.compose.material3.ChipDefaults.chipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            ),
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    if (category.isSystem) {
                        androidx.compose.material3.Chip(
                            onClick = {},
                            label = { Text("Sistema", style = MaterialTheme.typography.labelSmall) },
                            colors = androidx.compose.material3.ChipDefaults.chipColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ClassificationChip(classification = category.economicClassification)
                    if (category.parentCategoryId != null) {
                        Text(
                            text = "Subcategoria",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Ordem: ${category.displayOrder}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            androidx.compose.material3.IconButton(onClick = onEdit) {
                Icon(
                    imageVector = androidx.compose.material.icons.outlined.Edit,
                    contentDescription = "Editar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp).padding(4.dp)
                )
            }
        }
    }
}

@Composable
fun TypeIcon(type: TransactionType, size: androidx.compose.ui.unit.Dp = 24.dp) {
    val (icon, color) = when (type) {
        TransactionType.REVENUE -> androidx.compose.material.icons.outlined.TrendingUp to Color(0xFF2E7D32)
        TransactionType.EXPENSE -> androidx.compose.material.icons.outlined.TrendingDown to MaterialTheme.colorScheme.error
        TransactionType.INVESTMENT -> androidx.compose.material.icons.outlined.AccountBalance to MaterialTheme.colorScheme.info
    }

    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(size)
    )
}

@Composable
fun ClassificationChip(classification: EconomicClassification) {
    val (label, color) = when (classification) {
        EconomicClassification.COE -> "COE" to MaterialTheme.colorScheme.primary
        EconomicClassification.DEPRECIATION -> "Depreciação" to MaterialTheme.colorScheme.secondary
        EconomicClassification.FAMILY_LABOR -> "Mão Obra Fam." to MaterialTheme.colorScheme.tertiary
        EconomicClassification.OPPORTUNITY_CAPITAL -> "Oport. Capital" to MaterialTheme.colorScheme.info
        EconomicClassification.OPPORTUNITY_LAND -> "Oport. Terra" to MaterialTheme.colorScheme.warning
        EconomicClassification.REVENUE -> "Receita" to Color(0xFF2E7D32)
        EconomicClassification.NONE -> "Sem Classif." to MaterialTheme.colorScheme.onSurfaceVariant
    }

    androidx.compose.material3.Chip(
        onClick = {},
        label = { Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary) },
        colors = androidx.compose.material3.ChipDefaults.chipColors(containerColor = color)
    )
}

fun getTypeLabel(type: TransactionType): String {
    return when (type) {
        TransactionType.REVENUE -> "Receita"
        TransactionType.EXPENSE -> "Despesa"
        TransactionType.INVESTMENT -> "Investimento"
    }
}

fun getClassificationLabel(classification: EconomicClassification): String {
    return when (classification) {
        EconomicClassification.COE -> "COE (Desembolso)"
        EconomicClassification.DEPRECIATION -> "Depreciação"
        EconomicClassification.FAMILY_LABOR -> "Mão Obra Familiar"
        EconomicClassification.OPPORTUNITY_CAPITAL -> "Oport. Capital"
        EconomicClassification.OPPORTUNITY_LAND -> "Oport. Terra"
        EconomicClassification.REVENUE -> "Receita"
        EconomicClassification.NONE -> "Sem Classificação"
    }
}