package com.leitegestor.presentation.ui.property

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewModelScope
import com.leitegestor.data.database.entities.Property
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGCard
import com.leitegestor.presentation.ui.components.LGConfirmDialog
import com.leitegestor.presentation.ui.components.LGEmptyState
import com.leitegestor.presentation.ui.components.LGFAB
import com.leitegestor.presentation.ui.navigation.NavigationRoutes
import com.leitegestor.presentation.viewmodel.PropertyViewModel
import kotlinx.coroutines.launch

@Composable
fun PropertyListScreen(
    onAddProperty: () -> Unit,
    onEditProperty: (Long) -> Unit,
    onPropertyDetail: (Long) -> Unit,
    viewModel: PropertyViewModel = hiltViewModel()
) {
    val properties = viewModel.properties
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    var showError by mutableStateOf(false)
    val snackbarHostState = SnackbarHostState()

    // Show error snackbar
    if (errorMessage != null && !showError) {
        showError = true
        viewModelScope.launch {
            snackbarHostState.showSnackbar(errorMessage)
            showError = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Minhas Propriedades", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        floatingActionButton = {
            LGFAB(
                onClick = onAddProperty,
                icon = androidx.compose.material.icons.outlined.Add,
                contentDescription = "Adicionar propriedade"
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .align(Alignment.CenterHorizontally)
                )
            } else if (properties.isEmpty()) {
                LGEmptyState(
                    icon = androidx.compose.material.icons.outlined.Agriculture,
                    title = "Nenhuma propriedade cadastrada",
                    message = "Cadastre sua primeira propriedade para começar a gerenciar sua atividade leiteira.",
                    actionLabel = "Cadastrar Propriedade",
                    onActionClick = onAddProperty
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Active properties
                    val activeProps = viewModel.activeProperties
                    if (activeProps.isNotEmpty()) {
                        Text(
                            text = "Ativas (${activeProps.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(activeProps) { property ->
                                PropertyListItem(
                                    property = property,
                                    onClick = { onPropertyDetail(property.id) },
                                    onEdit = { onEditProperty(property.id) },
                                    onArchive = { viewModel.setArchived(property.id, true) },
                                    onDelete = { showDeleteConfirmation(property) }
                                )
                            }
                        }
                    }

                    // Archived properties
                    val archivedProps = viewModel.archivedProperties
                    if (archivedProps.isNotEmpty()) {
                        Text(
                            text = "Arquivadas (${archivedProps.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(archivedProps) { property ->
                                PropertyListItem(
                                    property = property,
                                    onClick = { onPropertyDetail(property.id) },
                                    onEdit = { onEditProperty(property.id) },
                                    onArchive = { viewModel.setArchived(property.id, false) },
                                    onDelete = { showDeleteConfirmation(property) },
                                    isArchived = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PropertyListItem(
    property: Property,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
    isArchived: Boolean = false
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
                    Icon(
                        imageVector = androidx.compose.material.icons.outlined.Agriculture,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = androidx.compose.foundation.layout.Modifier.size(24.dp)
                    )
                    Text(
                        text = property.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                    if (isArchived) {
                        androidx.compose.material3.Chip(
                            onClick = {},
                            label = { Text("Arquivada", style = MaterialTheme.typography.labelSmall) },
                            colors = androidx.compose.material3.ChipDefaults.chipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            ),
                            modifier = androidx.compose.foundation.layout.Modifier.padding(start = 8.dp)
                        )
                    }
                }
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.Modifier.height(4.dp))
                Text(
                    text = "${property.municipality}/${property.state} - ${property.producerName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.Modifier.height(2.dp))
                Text(
                    text = "Sistema: ${getProductionSystemLabel(property.productionSystem)} | ${property.dailyMilkingCount}x/dia",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            androidx.compose.foundation.layout.Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                androidx.compose.material3.IconButton(
                    onClick = onEdit,
                    modifier = androidx.compose.foundation.layout.Modifier.padding(4.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.outlined.Edit,
                        contentDescription = "Editar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = androidx.compose.foundation.layout.Modifier.size(20.dp)
                    )
                }
                androidx.compose.material3.IconButton(
                    onClick = onArchive,
                    modifier = androidx.compose.foundation.layout.Modifier.padding(4.dp)
                ) {
                    Icon(
                        imageVector = if (isArchived)
                            androidx.compose.material.icons.outlined.Unarchive
                        else
                            androidx.compose.material.icons.outlined.Archive,
                        contentDescription = if (isArchived) "Desarquivar" else "Arquivar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = androidx.compose.foundation.layout.Modifier.size(20.dp)
                    )
                }
                androidx.compose.material3.IconButton(
                    onClick = onDelete,
                    modifier = androidx.compose.foundation.layout.Modifier.padding(4.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.outlined.Delete,
                        contentDescription = "Excluir",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = androidx.compose.foundation.layout.Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PropertyFormScreen(
    propertyId: Long? = null,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    viewModel: PropertyViewModel = hiltViewModel()
) {
    // Implementation in next step
}

@Composable
fun PropertyDetailScreen(
    propertyId: Long,
    onBack: () -> Unit,
    viewModel: PropertyViewModel = hiltViewModel()
) {
    // Implementation in next step
}

@Composable
fun showDeleteConfirmation(property: Property) {
    // Will be implemented with Dialog
}

fun getProductionSystemLabel(system: com.leitegestor.data.database.entities.ProductionSystem): String {
    return when (system) {
        com.leitegestor.data.database.entities.ProductionSystem.PASTURE -> "A pasto"
        com.leitegestor.data.database.entities.ProductionSystem.SEMI_CONFINED -> "Semi-confinado"
        com.leitegestor.data.database.entities.ProductionSystem.CONFINED -> "Confinado"
        com.leitegestor.data.database.entities.ProductionSystem.COMPOST_BARN -> "Compost Barn"
        com.leitegestor.data.database.entities.ProductionSystem.FREE_STALL -> "Free Stall"
    }
}