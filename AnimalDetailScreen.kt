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
import androidx.lifecycle.viewModelScope
import com.leitegestor.data.database.entities.Animal
import com.leitegestor.data.database.entities.AnimalCategory
import com.leitegestor.data.database.entities.AnimalStatus
import com.leitegestor.data.database.entities.LactationRecord
import com.leitegestor.data.database.entities.MilkingType
import com.leitegestor.data.database.entities.ProductionSystem
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGCard
import com.leitegestor.presentation.ui.components.LGInfoCard
import com.leitegestor.presentation.ui.components.InfoItem
import com.leitegestor.presentation.viewmodel.AnimalViewModel
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun AnimalDetailScreen(
    animalId: Long,
    propertyId: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    viewModel: AnimalViewModel = hiltViewModel()
) {
    viewModel.setPropertyId(propertyId)
    viewModel.loadLactations(animalId)

    val animal = viewModel.getAnimalById(animalId)
    val lactations = viewModel.lactations

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = animal?.identificationNumber ?: "Detalhes", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onBack) {
                        Icon(
                            imageVector = androidx.compose.material.icons.outlined.ArrowBack,
                            contentDescription = "Voltar",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    androidx.compose.material3.IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = androidx.compose.material.icons.outlined.Edit,
                            contentDescription = "Editar",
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
        animal?.let { a ->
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
                                    Text(
                                        text = a.identificationNumber,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    CategoryChip(category = a.category)
                                    StatusChip(status = a.currentStatus)
                                }
                                a.name?.let { name ->
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            InfoItemRow(label = "Raça", value = getBreedLabel(a.breed))
                            InfoItemRow(label = "Sexo", value = getSexLabel(a.sex))
                            InfoItemRow(label = "Nascimento", value = a.birthDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            InfoItemRow(label = "Origem", value = getOriginLabel(a.origin))
                            a.earTag?.let { InfoItemRow(label = "Brinco", value = it) }
                            a.registrationNumber?.let { InfoItemRow(label = "Registro", value = it) }
                        }
                    }
                }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                // Basic Info
                SectionTitle(title = "Dados Cadastrais")
                LGInfoCard(
                    items = listOf(
                        InfoItem("Identificação", a.identificationNumber),
                        InfoItem("Nome", a.name ?: "Não informado"),
                        InfoItem("Registro", a.registrationNumber ?: "Não informado"),
                        InfoItem("Brinco", a.earTag ?: "Não informado"),
                        InfoItem("Raça", getBreedLabel(a.breed)),
                        InfoItem("Grau de Sangue", a.bloodGrade ?: "Não informado"),
                        InfoItem("Sexo", getSexLabel(a.sex)),
                        InfoItem("Nascimento", a.birthDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))),
                        InfoItem("Idade", "${calculateAge(a.birthDate)} meses"),
                        InfoItem("Origem", getOriginLabel(a.origin)),
                        InfoItem("Categoria Atual", getCategoryLabel(a.category)),
                        InfoItem("Situação", getStatusLabel(a.currentStatus)),
                        a.sireId?.let { InfoItem("Pai (ID)", it.toString()) },
                        a.damId?.let { InfoItem("Mãe (ID)", it.toString()) }
                    ).filterNotNull()
                )

                // Genealogy
                if (a.sireId != null || a.damId != null) {
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                    SectionTitle(title = "Genealogia")
                    LGCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            a.sireId?.let { sireId ->
                                viewModel.getAnimalById(sireId)?.let { sire ->
                                    ParentRow(label = "Pai", animal = sire)
                                    Divider()
                                }
                            }
                            a.damId?.let { damId ->
                                viewModel.getAnimalById(damId)?.let { dam ->
                                    ParentRow(label = "Mãe", animal = dam)
                                }
                            }
                        }
                    }
                }

                // Lactations
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                SectionTitle(title = "Lactações (${lactations.size})")
                if (lactations.isEmpty()) {
                    LGCard {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Nenhuma lactação registrada",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                } else {
                    lactations.forEach { lactation ->
                        LactationCard(lactation = lactation)
                    }
                }

                // Notes
                a.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                    SectionTitle(title = "Observações")
                    LGCard {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = notes,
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
fun ParentRow(label: String, animal: Animal) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column {
            Text(
                text = animal.identificationNumber,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            animal.name?.let { n ->
                Text(
                    text = n,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun LactationCard(lactation: LactationRecord) {
    LGCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Lactação #${lactation.lactationNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
                if (lactation.isCompleted) {
                    androidx.compose.material3.Chip(
                        onClick = {},
                        label = { Text("Finalizada", style = MaterialTheme.typography.labelSmall) },
                        colors = androidx.compose.material3.ChipDefaults.chipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    )
                } else {
                    androidx.compose.material3.Chip(
                        onClick = {},
                        label = { Text("Em andamento", style = MaterialTheme.typography.labelSmall) },
                        colors = androidx.compose.material3.ChipDefaults.chipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LactationInfoItem(label = "Início", value = lactation.startDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                lactation.endDate?.let { LactationInfoItem(label = "Fim", value = it.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))) }
                LactationInfoItem(label = "Dias (DEL)", value = lactation.daysInMilk.toString())
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LactationInfoItem(label = "Total (L)", value = formatVolume(lactation.totalLiters))
                LactationInfoItem(label = "Média/Dia (L)", value = formatVolume(lactation.averageDailyLiters))
                LactationInfoItem(label = "Pico (L)", value = formatVolume(lactation.peakLiters))
                if (lactation.peakDay > 0) {
                    LactationInfoItem(label = "Dia do Pico", value = lactation.peakDay.toString())
                }
            }
        }
    }
}

@Composable
fun LactationInfoItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun InfoItemRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium
        )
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
        colors = androidx.compose.material3.ChipDefaults.chipColors(containerColor = color)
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
        colors = androidx.compose.material3.ChipDefaults.chipColors(containerColor = color)
    )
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

fun getBreedLabel(breed: com.leitegestor.data.database.entities.Breed): String {
    return when (breed) {
        com.leitegestor.data.database.entities.Breed.GIROLANDO -> "Girolando"
        com.leitegestor.data.database.entities.Breed.HOLANDES -> "Holandês"
        com.leitegestor.data.database.entities.Breed.JERSEY -> "Jersey"
        com.leitegestor.data.database.entities.Breed.GUERNSEY -> "Guernsey"
        com.leitegestor.data.database.entities.Breed.PARDO_SUIÇO -> "Pardo-Suíço"
        com.leitegestor.data.database.entities.Breed.OUTROS -> "Outros"
        com.leitegestor.data.database.entities.Breed.CRUZAMENTO -> "Cruzamento"
    }
}

fun getSexLabel(sex: com.leitegestor.data.database.entities.Sex): String {
    return when (sex) {
        com.leitegestor.data.database.entities.Sex.FEMALE -> "Fêmea"
        com.leitegestor.data.database.entities.Sex.MALE -> "Macho"
    }
}

fun getOriginLabel(origin: com.leitegestor.data.database.entities.Origin): String {
    return when (origin) {
        com.leitegestor.data.database.entities.Origin.OWN_BORN -> "Nascida na propriedade"
        com.leitegestor.data.database.entities.Origin.PURCHASED -> "Comprada"
        com.leitegestor.data.database.entities.Origin.DONATION -> "Doação"
        com.leitegestor.data.database.entities.Origin.LEASE -> "Arrendada/Parceria"
    }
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

fun calculateAge(birthDate: LocalDate): Int {
    return birthDate.until(LocalDate.now()).months
}

fun formatVolume(value: BigDecimal): String {
    val format = java.text.DecimalFormat("#,##0.00", java.text.DecimalFormatSymbols(java.util.Locale("pt", "BR")))
    return "${format.format(value)} L"
}