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
import com.leitegestor.data.database.entities.MilkingType
import com.leitegestor.data.database.entities.ProductionSystem
import com.leitegestor.data.database.entities.Property
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGCard
import com.leitegestor.presentation.ui.components.LGInfoCard
import com.leitegestor.presentation.ui.components.InfoItem
import com.leitegestor.presentation.viewmodel.PropertyViewModel
import java.time.format.DateTimeFormatter

@Composable
fun PropertyDetailScreen(
    propertyId: Long,
    onBack: () -> Unit,
    viewModel: PropertyViewModel = hiltViewModel()
) {
    val property = viewModel.getPropertyById(propertyId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = property?.name ?: "Detalhes", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onBack) {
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
        }
    ) { padding ->
        property?.let { prop ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Header Card
                LGCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                        modifier = androidx.compose.foundation.layout.Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = prop.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (prop.isArchived) {
                                    androidx.compose.material3.Chip(
                                        onClick = {},
                                        label = { Text("Arquivada", style = MaterialTheme.typography.labelSmall) },
                                        colors = androidx.compose.material3.ChipDefaults.chipColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                        ),
                                        modifier = androidx.compose.foundation.layout.Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${prop.producerName} - ${prop.municipality}/${prop.state}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                // Basic Info
                SectionTitle(title = "Dados Cadastrais")
                LGInfoCard(
                    items = listOf(
                        InfoItem("Produtor", prop.producerName),
                        InfoItem("CPF/CNPJ", prop.cpfCnpj ?: "Não informado"),
                        InfoItem("Município/UF", "${prop.municipality}/${prop.state}"),
                        InfoItem("Data Início", prop.trackingStartDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))),
                        InfoItem("Status", if (prop.isArchived) "Arquivada" else "Ativa")
                    )
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                // Areas
                SectionTitle(title = "Áreas")
                LGInfoCard(
                    items = listOf(
                        InfoItem("Área Total", formatArea(prop.totalAreaHectares)),
                        InfoItem("Área Leiteira", formatArea(prop.dairyAreaHectares)),
                        InfoItem("% Área Leiteira", if (prop.totalAreaHectares > 0) {
                            (prop.dairyAreaHectares / prop.totalAreaHectares * 100).setScale(1, java.math.RoundingMode.HALF_UP).toString() + "%"
                        } else "0%")
                    )
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                // Production System
                SectionTitle(title = "Sistema de Produção")
                LGInfoCard(
                    items = listOf(
                        InfoItem("Sistema", getProductionSystemLabel(prop.productionSystem)),
                        InfoItem("Tipo de Ordenha", getMilkingTypeLabel(prop.milkingType)),
                        InfoItem("Ordenhas/Dia", "${prop.dailyMilkingCount}x")
                    )
                )

                if (prop.notes != null && prop.notes!!.isNotBlank()) {
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                    SectionTitle(title = "Observações")
                    LGCard {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = prop.notes!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    androidx.compose.material3.Text(
        text = title,
        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
        color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        modifier = androidx.compose.foundation.layout.Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    )
}

fun formatArea(value: java.math.BigDecimal): String {
    val format = java.text.DecimalFormat("#,##0.00", java.text.DecimalFormatSymbols(java.util.Locale("pt", "BR")))
    return "${format.format(value)} ha"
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