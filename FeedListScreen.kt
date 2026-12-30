package com.leitegestor.presentation.ui.feeding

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
import com.leitegestor.data.database.entities.Feed
import com.leitegestor.data.database.entities.FeedCategory
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGCard
import com.leitegestor.presentation.ui.components.LGEmptyState
import com.leitegestor.presentation.ui.components.LGFAB
import com.leitegestor.presentation.ui.components.LGTextField
import com.leitegestor.presentation.ui.navigation.NavigationRoutes
import com.leitegestor.presentation.viewmodel.FeedViewModel
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun FeedListScreen(
    propertyId: Long,
    onAddFeed: () -> Unit,
    onEditFeed: (Long) -> Unit,
    onFeedDetail: (Long) -> Unit,
    viewModel: FeedViewModel = hiltViewModel()
) {
    viewModel.setPropertyId(propertyId)

    val filteredFeeds = viewModel.filteredFeeds
    val feedsLoading = viewModel.feedsLoading
    val feedsError = viewModel.feedsError

    var searchQuery by mutableStateOf("")
    var showFilters by mutableStateOf(false)
    var selectedCategory by mutableStateOf<FeedCategory?>(viewModel.selectedCategory)
    var showOnlyActive by mutableStateOf(viewModel.showOnlyActive)

    val snackbarHostState = SnackbarHostState()
    var showError by mutableStateOf(false)

    if (feedsError != null && !showError) {
        showError = true
        viewModelScope.launch {
            snackbarHostState.showSnackbar(feedsError!!)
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
                            placeholder = "Nome do alimento...",
                            leadingIcon = androidx.compose.material.icons.outlined.Search,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(text = "Alimentos", style = MaterialTheme.typography.titleLarge)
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
                onClick = onAddFeed,
                icon = androidx.compose.material.icons.outlined.Add,
                contentDescription = "Adicionar alimento"
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Filters Bar
            if (showFilters || selectedCategory != null || !showOnlyActive) {
                FiltersBar(
                    selectedCategory = selectedCategory,
                    showOnlyActive = showOnlyActive,
                    onCategoryChange = { cat ->
                        selectedCategory = cat
                        viewModel.setCategoryFilter(cat)
                    },
                    onActiveChange = { show ->
                        showOnlyActive = show
                        viewModel.setShowOnlyActive(show)
                    },
                    onClear = {
                        searchQuery = ""
                        selectedCategory = null
                        showOnlyActive = true
                        viewModel.clearFeedFilters()
                        showFilters = false
                    }
                )
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

            // Feeds List
            if (feedsLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .align(Alignment.CenterHorizontally)
                )
            } else if (filteredFeeds.isEmpty()) {
                LGEmptyState(
                    modifier = Modifier.fillMaxSize(),
                    icon = androidx.compose.material.icons.outlined.Grass,
                    title = searchQuery.isNotBlank() ? "Nenhum alimento encontrado" : "Nenhum alimento cadastrado",
                    message = if (searchQuery.isNotBlank()) {
                        "Tente alterar a busca ou filtros"
                    } else {
                        "Cadastre alimentos para controlar a alimentação do rebanho"
                    },
                    actionLabel = "Cadastrar Alimento",
                    onActionClick = onAddFeed
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
                ) {
                    items(filteredFeeds) { feed ->
                        FeedListItem(
                            feed = feed,
                            onClick = { onFeedDetail(feed.id) },
                            onEdit = { onEditFeed(feed.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FiltersBar(
    selectedCategory: FeedCategory?,
    showOnlyActive: Boolean,
    onCategoryChange: (FeedCategory?) -> Unit,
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
                selected = selectedCategory != null,
                onClick = { /* Show category picker */ },
                label = { Text(text = selectedCategory?.let { getCategoryLabel(it) } ?: "Categoria", style = MaterialTheme.typography.labelMedium) },
                leadingIcon = { Icon(imageVector = androidx.compose.material.icons.outlined.Category, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                modifier = Modifier.weight(1f)
            )
            androidx.compose.material3.FilterChip(
                selected = !showOnlyActive,
                onClick = { onActiveChange(!showOnlyActive) },
                label = { Text(text = if (showOnlyActive) "Apenas Ativos" : "Todos", style = MaterialTheme.typography.labelMedium) },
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
fun FeedListItem(
    feed: Feed,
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
                    CategoryIcon(category = feed.category, size = 24.dp)
                    Text(
                        text = feed.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                    if (!feed.isActive) {
                        androidx.compose.material3.Chip(
                            onClick = {},
                            label = { Text("Inativo", style = MaterialTheme.typography.labelSmall) },
                            colors = androidx.compose.material3.ChipDefaults.chipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            ),
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${getCategoryLabel(feed.category)} • ${feed.unit.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "MS: ${feed.dryMatterPercent.setScale(1, java.math.RoundingMode.HALF_UP)}% • PB: ${feed.crudeProteinPercent.setScale(1, java.math.RoundingMode.HALF_UP)}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatCurrency(feed.pricePerKg) + "/kg",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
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
fun CategoryIcon(category: FeedCategory, size: androidx.compose.ui.unit.Dp = 24.dp) {
    val (icon, color) = when (category) {
        FeedCategory.ROUGHAGE -> androidx.compose.material.icons.outlined.Grass to Color(0xFF2E7D32)
        FeedCategory.CONCENTRATE -> androidx.compose.material.icons.outlined.Grain to Color(0xFFF57F17)
        FeedCategory.SILAGE -> androidx.compose.material.icons.outlined.Storage to Color(0xFF5D4037)
        FeedCategory.HAY -> androidx.compose.material.icons.outlined.Eco to Color(0xFF8D6E63)
        FeedCategory.PASTURE -> androidx.compose.material.icons.outlined.Nature to Color(0xFF1B5E20)
        FeedCategory.MINERAL_SUPPLEMENT -> androidx.compose.material.icons.outlined.Science to Color(0xFF6A1B9A)
        FeedCategory.NUCLEUS -> androidx.compose.material.icons.outlined.Pharmacy to Color(0xFF0D47A1)
        FeedCategory.OTHER -> androidx.compose.material.icons.outlined.Help to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(size)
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

fun formatCurrency(value: BigDecimal): String {
    val symbols = DecimalFormatSymbols(Locale("pt", "BR"))
    symbols.decimalSeparator = ','
    symbols.groupingSeparator = '.'
    val format = DecimalFormat("¤ #,##0.00", symbols)
    format.currency = java.util.Currency.getInstance("BRL")
    return format.format(value)
}