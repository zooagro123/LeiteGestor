package com.leitegestor.presentation.ui.dashboard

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewModelScope
import com.leitegestor.data.database.entities.Property
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGCard
import com.leitegestor.presentation.ui.components.LGEmptyState
import com.leitegestor.presentation.ui.components.LGFAB
import com.leitegestor.presentation.ui.components.LGIndicatorCard
import com.leitegestor.presentation.ui.components.Trend
import com.leitegestor.presentation.ui.components.AlertItem
import com.leitegestor.presentation.ui.components.AlertType
import com.leitegestor.presentation.viewmodel.DashboardViewModel
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    onNavigateToProperties: () -> Unit,
    onNavigateToProduction: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val activeProperty = viewModel.activeProperty

    var showError by mutableStateOf(false)
    val snackbarHostState = SnackbarHostState()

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
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Dashboard", style = MaterialTheme.typography.titleLarge)
                        activeProperty?.let { prop ->
                            Text(
                                text = prop.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onNavigateToProperties) {
                        Icon(
                            imageVector = androidx.compose.material.icons.outlined.Agriculture,
                            contentDescription = "Propriedades",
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
        floatingActionButton = {
            LGFAB(
                onClick = onNavigateToProduction,
                icon = androidx.compose.material.icons.outlined.Add,
                contentDescription = "Lançar Produção"
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        if (activeProperty == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                LGEmptyState(
                    icon = androidx.compose.material.icons.outlined.Agriculture,
                    title = "Nenhuma propriedade ativa",
                    message = "Cadastre uma propriedade para começar a usar o LEITE GESTOR.",
                    actionLabel = "Cadastrar Propriedade",
                    onActionClick = onNavigateToProperties
                )
            }
        } else if (isLoading) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .align(Alignment.Center)
            )
        } else {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
                    .padding(16.dp)
            ) {
                // Quick Stats Row
                QuickStatsRow(viewModel = viewModel)

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                // Main Indicators Grid
                MainIndicatorsGrid(viewModel = viewModel)

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                // Charts Section
                ChartsSection(viewModel = viewModel)

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                // Diagnostic Alerts
                DiagnosticAlertsSection()
            }
        }
    }
}

@Composable
fun QuickStatsRow(viewModel: DashboardViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickStatCard(
            label = "Hoje",
            value = formatVolume(viewModel.todayProduction),
            icon = androidx.compose.material.icons.outlined.LocalDrink,
            color = MaterialTheme.colorScheme.primary
        )
        QuickStatCard(
            label = "Mês",
            value = formatVolume(viewModel.monthProduction),
            icon = androidx.compose.material.icons.outlined.CalendarMonth,
            color = MaterialTheme.colorScheme.secondary
        )
        QuickStatCard(
            label = "Vacas",
            value = viewModel.lactatingCowsCount.toString(),
            icon = androidx.compose.material.icons.outlined.Pets,
            color = MaterialTheme.colorScheme.tertiary
        )
    }
}

@Composable
fun QuickStatCard(
    label: String,
    value: String,
    icon: androidx.compose.material.icons outlined.ImageVector,
    color: Color
) {
    LGCard(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .height(80.dp)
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
                modifier = Modifier.size(24.dp)
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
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
fun MainIndicatorsGrid(viewModel: DashboardViewModel) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LGIndicatorCard(
                title = "Média/Vaca/Dia",
                value = formatVolume(viewModel.averagePerCow) + "/dia",
                icon = androidx.compose.material.icons.outlined.TrendingUp,
                trend = if (viewModel.averagePerCow > 15) Trend.UP else Trend.STABLE,
                trendValue = "+2.5%"
            )
            LGIndicatorCard(
                title = "Total Animais",
                value = viewModel.totalAnimals.toString(),
                icon = androidx.compose.material.icons.outlined.Groups,
                trend = Trend.STABLE
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LGIndicatorCard(
                title = "Receita Mês",
                value = formatCurrency(viewModel.monthRevenue),
                icon = androidx.compose.material.icons.outlined.AttachMoney,
                trend = Trend.UP,
                trendValue = "+5.2%"
            )
            LGIndicatorCard(
                title = "Despesas Mês",
                value = formatCurrency(viewModel.monthExpenses),
                icon = androidx.compose.material.icons.outlined.MoneyOff,
                trend = Trend.DOWN,
                trendValue = "-1.8%"
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LGIndicatorCard(
                title = "Margem Bruta",
                value = formatCurrency(viewModel.grossMargin),
                icon = androidx.compose.material.icons.outlined.AccountBalance,
                trend = if (viewModel.grossMargin > 0) Trend.UP else Trend.DOWN
            )
            LGIndicatorCard(
                title = "Custo/Litro",
                value = formatCurrency(viewModel.costPerLiter),
                icon = androidx.compose.material.icons.outlined.Calculate,
                trend = if (viewModel.costPerLiter < 2.0) Trend.DOWN else Trend.UP,
                trendValue = "R$ 1,85"
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LGIndicatorCard(
                title = "Resultado Econômico",
                value = formatCurrency(viewModel.economicResult),
                icon = androidx.compose.material.icons.outlined.Leaderboard,
                trend = if (viewModel.economicResult > 0) Trend.UP else Trend.DOWN
            )
            LGIndicatorCard(
                title = "Taxa Prenhez",
                value = "${viewModel.pregnancyRate.setScale(1, java.math.RoundingMode.HALF_UP)}%",
                icon = androidx.compose.material.icons.outlined.Favorite,
                trend = if (viewModel.pregnancyRate > 40) Trend.UP else Trend.DOWN,
                trendValue = "Meta: 45%"
            )
        }
    }
}

@Composable
fun ChartsSection(viewModel: DashboardViewModel) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Production Chart
        ChartCard(
            title = "Evolução da Produção (Litros)",
            data = viewModel.productionChartData,
            color = MaterialTheme.colorScheme.primary
        )

        // Revenue vs Expense
        ChartCard(
            title = "Receitas vs Despesas (Resultado Líquido)",
            data = viewModel.revenueExpenseChartData,
            color = MaterialTheme.colorScheme.secondary
        )

        // Cost per Liter
        ChartCard(
            title = "Custo por Litro (R$)",
            data = viewModel.costPerLiterChartData,
            color = MaterialTheme.colorScheme.tertiary
        )

        // Cost Composition
        CompositionChartCard(
            title = "Composição dos Custos (Mês Atual)",
            data = viewModel.costCompositionData
        )

        // Herd Evolution
        ChartCard(
            title = "Evolução do Rebanho",
            data = viewModel.herdEvolutionData,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
        )

        // Avg per Cow
        ChartCard(
            title = "Produção Média por Vaca (Litros/Dia)",
            data = viewModel.avgPerCowChartData,
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
        )

        // Margin Evolution
        ChartCard(
            title = "Evolução da Margem Bruta (R$)",
            data = viewModel.marginChartData,
            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun ChartCard(
    title: String,
    data: List<DashboardViewModel.ChartDataPoint>,
    color: Color
) {
    LGCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
            if (data.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Sem dados disponíveis",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            } else {
                SimpleBarChart(data = data, color = color)
            }
        }
    }
}

@Composable
fun SimpleBarChart(
    data: List<DashboardViewModel.ChartDataPoint>,
    color: Color
) {
    val maxValue = data.maxByOrNull { it.value }?.value ?: 1.0
    val minValue = data.minByOrNull { it.value }?.value ?: 0.0
    val range = if (maxValue != minValue) maxValue - minValue else 1.0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEach { point ->
            val normalizedHeight = ((point.value - minValue) / range * 160).coerceIn(20.0, 160.0)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .height(normalizedHeight.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(normalizedHeight.dp)
                        .background(color, androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun CompositionChartCard(
    title: String,
    data: List<DashboardViewModel.CompositionData>
) {
    LGCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
            if (data.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    Text(
                        text = "Sem despesas no período",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            } else {
                val total = data.sumOf { it.value }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(data) { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .background(Color(item.color), androidx.compose.foundation.shape.RoundedCornerShape(6.dp))
                                )
                                Column {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${(item.value / total * 100).toInt()}% do total",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = formatCurrency(BigDecimal(item.value)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiagnosticAlertsSection() {
    LGCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Diagnóstico Técnico-Gerencial",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Ver todos",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AlertItem(
                    title = "Produção estável",
                    message = "Produção média por vaca dentro da meta (20 L/dia)",
                    type = AlertType.INFO
                )
                AlertItem(
                    title = "Custo alimentar alto",
                    message = "Participação da alimentação no COE está em 55% (meta < 50%)",
                    type = AlertType.WARNING
                )
                AlertItem(
                    title = "Taxa de prenhez abaixo da meta",
                    message = "Taxa atual 38% vs meta 45% - revisar protocolo IATF",
                    type = AlertType.WARNING
                )
            }
        }
    }
}