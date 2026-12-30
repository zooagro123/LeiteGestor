package com.leitegestor.presentation.ui.herd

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
import com.leitegestor.data.database.entities.Animal
import com.leitegestor.data.database.entities.AnimalCategory
import com.leitegestor.data.database.entities.AnimalStatus
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGCard
import com.leitegestor.presentation.ui.components.LGEmptyState
import com.leitegestor.presentation.ui.components.LGFAB
import com.leitegestor.presentation.ui.components.LGTextField
import com.leitegestor.presentation.ui.navigation.NavigationRoutes
import com.leitegestor.presentation.viewmodel.AnimalViewModel
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun AnimalListScreen(
    propertyId: Long,
    onAddAnimal: () -> Unit,
    onEditAnimal: (Long) -> Unit,
    onAnimalDetail: (Long) -> Unit,
    viewModel: AnimalViewModel = hiltViewModel()
) {
    viewModel.setPropertyId(propertyId)

    val filteredAnimals = viewModel.filteredAnimals
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    var searchQuery by mutableStateOf("")
    var showFilters by mutableStateOf(false)
    var selectedCategory by mutableStateOf<AnimalCategory?>(viewModel.selectedCategory)
    var selectedStatus by mutableStateOf<AnimalStatus?>(viewModel.selectedStatus)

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
                            placeholder = "Identificação, nome, brinco...",
                            leadingIcon = androidx.compose.material.icons.outlined.Search,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(text = "Rebanho", style = MaterialTheme.typography.titleLarge)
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
                    } else {
                        androidx.compose.material3.IconButton(onClick = { showFilters = true }) {
                            Icon(
                                imageVector = androidx.compose.material.icons.outlined.Search,
                                contentDescription = "Buscar",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                actions = {
                    if (!showFilters) {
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
                onClick = onAddAnimal,
                icon = androidx.compose.material.icons.outlined.Add,
                contentDescription = "Adicionar animal"
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Summary Cards
            SummaryRow(viewModel = viewModel)

            // Filters Bar
            if (showFilters || selectedCategory != null || selectedStatus != null) {
                FiltersBar(
                    selectedCategory = selectedCategory,
                    selectedStatus = selectedStatus,
                    onCategoryChange = { cat ->
                        selectedCategory = cat
                        viewModel.setCategoryFilter(cat)
                    },
                    onStatusChange = { status ->
                        selectedStatus = status
                        viewModel.setStatusFilter(status)
                    },
                    onClear = {
                        searchQuery = ""
                        selectedCategory = null
                        selectedStatus = null
                        viewModel.clearFilters()
                        showFilters = false
                    }
                )
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

            // Animals List
            if (isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .align(Alignment.CenterHorizontally)
                )
            } else if (filteredAnimals.isEmpty()) {
                LGEmptyState(
                    modifier = Modifier.fillMaxSize(),
                    icon = androidx.compose.material.icons.outlined.Pets,
                    title = searchQuery.isNotBlank() ? "Nenhum animal encontrado" : "Nenhum animal cadastrado",
                    message = if (searchQuery.isNotBlank()) {
                        "Tente alterar os filtros ou a busca"
                    } else {
                        "Cadastre o primeiro animal do rebanho"
                    },
                    actionLabel = "Cadastrar Animal",
                    onActionClick = onAddAnimal
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
                ) {
                    items(filteredAnimals) { animal ->
                        AnimalListItem(
                            animal = animal,
                            onClick = { onAnimalDetail(animal.id) },
                            onEdit = { onEditAnimal(animal.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryRow(viewModel: AnimalViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SummaryCard(
            label = "Total",
            value = viewModel.activeAnimals.size.toString(),
            icon = androidx.compose.material.icons.outlined.Groups,
            color = MaterialTheme.colorScheme.primary
        )
        SummaryCard(
            label = "Lactação",
            value = viewModel.lactatingCows.size.toString(),
            icon = androidx.compose.material.icons.outlined.LocalDrink,
            color = MaterialTheme.colorScheme.secondary
        )
        SummaryCard(
            label = "Prenhes",
            value = viewModel.pregnantAnimals.size.toString(),
            icon = androidx.compose.material.icons.outlined.Favorite,
            color = MaterialTheme.colorScheme.tertiary
        )
        SummaryCard(
            label = "Novilhas",
            value = viewModel.heifers.size.toString(),
            icon = androidx.compose.material.icons.outlined.Pets,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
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
    selectedCategory: AnimalCategory?,
    selectedStatus: AnimalStatus?,
    onCategoryChange: (AnimalCategory?) -> Unit,
    onStatusChange: (AnimalStatus?) -> Unit,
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
                selected = selectedCategory != null,
                onClick = { /* Show category picker */ },
                label = { Text(text = selectedCategory?.let { getCategoryLabel(it) } ?: "Categoria", style = MaterialTheme.typography.labelMedium) },
                leadingIcon = { Icon(imageVector = androidx.compose.material.icons.outlined.Category, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                modifier = Modifier.weight(1f)
            )
            androidx.compose.material3.FilterChip(
                selected = selectedStatus != null,
                onClick = { /* Show status picker */ },
                label = { Text(text = selectedStatus?.let { getStatusLabel(it) } ?: "Status", style = MaterialTheme.typography.labelMedium) },
                leadingIcon = { Icon(imageVector = androidx.compose.material.icons.outlined.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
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
fun AnimalListItem(
    animal: Animal,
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
                    Text(
                        text = animal.identificationNumber,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    animal.name?.let { name ->
                        Text(
                            text = "($name)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CategoryChip(category = animal.category)
                    StatusChip(status = animal.currentStatus)
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    animal.earTag?.let { tag ->
                        Text(
                            text = "Brinco: $tag",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    animal.breed?.let { breed ->
                        Text(
                            text = breed.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Nasc: ${animal.birthDate.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))}",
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
fun CategoryChip(category: AnimalCategory) {
    val (label, color) = when (category) {
        AnimalCategory.CALF -> "Bezerra" to MaterialTheme.colorScheme.primary
        AnimalCategory.HEIFER -> "Novilha" to MaterialTheme.colorScheme.secondary
        AnimalCategory.PREGNANT_HEIFER -> "Novilha Prenhe" to MaterialTheme.colorScheme.tertiary
        AnimalCategory.LACTATING_COW -> "Vaca Lactação" to Color(0xFF1B5E20)
        AnimalCategory.DRY_COW -> "Vaca Seca" to MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        AnimalCategory.PREGNANT_COW -> "Vaca Prenhe" to MaterialTheme.colorScheme.tertiary.copy(alpha = 0.8f)
        AnimalCategory.BULL -> "Touro" to MaterialTheme.colorScheme.error
        AnimalCategory.OTHER -> "Outro" to MaterialTheme.colorScheme.onSurfaceVariant
    }

    androidx.compose.material3.Chip(
        onClick = {},
        label = { Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary) },
        colors = androidx.compose.material3.ChipDefaults.chipColors(containerColor = color),
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
fun StatusChip(status: AnimalStatus) {
    val (label, color) = when (status) {
        AnimalStatus.ACTIVE -> "Ativo" to Color(0xFF2E7D32)
        AnimalStatus.SOLD -> "Vendido" to MaterialTheme.colorScheme.onSurfaceVariant
        AnimalStatus.DECEASED -> "Falecido" to MaterialTheme.colorScheme.error
        AnimalStatus.CULLED -> "Descartado" to MaterialTheme.colorScheme.warning
        AnimalStatus.TRANSFERRED -> "Transferido" to MaterialTheme.colorScheme.info
        AnimalStatus.ARCHIVED -> "Arquivado" to MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }

    androidx.compose.material3.Chip(
        onClick = {},
        label = { Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary) },
        colors = androidx.compose.material3.ChipDefaults.chipColors(containerColor = color),
        modifier = Modifier.padding(start = 4.dp)
    )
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

fun getStatusLabel(status: AnimalStatus): String {
    return when (status) {
        AnimalStatus.ACTIVE -> "Ativo"
        AnimalStatus.SOLD -> "Vendido"
        AnimalStatus.DECEASED -> "Falecido"
        AnimalStatus.CULLED -> "Descartado"
        AnimalStatus.TRANSFERRED -> "Transferido"
        AnimalStatus.ARCHIVED -> "Arquivado"
    }
}