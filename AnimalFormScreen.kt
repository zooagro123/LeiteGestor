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
import com.leitegestor.data.database.entities.Breed
import com.leitegestor.data.database.entities.Origin
import com.leitegestor.data.database.entities.Sex
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGNumberField
import com.leitegestor.presentation.ui.components.LGTextField
import com.leitegestor.presentation.ui.components.LGSelectionDialog
import com.leitegestor.presentation.ui.components.LGConfirmDialog
import com.leitegestor.presentation.viewmodel.AnimalViewModel
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun AnimalFormScreen(
    propertyId: Long,
    animalId: Long? = null,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    viewModel: AnimalViewModel = hiltViewModel()
) {
    viewModel.setPropertyId(propertyId)

    val isEditing = animalId != null
    val existingAnimal = if (isEditing) viewModel.getAnimalById(animalId!!) else null

    var identificationNumber by mutableStateOf(existingAnimal?.identificationNumber ?: "")
    var name by mutableStateOf(existingAnimal?.name ?: "")
    var registrationNumber by mutableStateOf(existingAnimal?.registrationNumber ?: "")
    var earTag by mutableStateOf(existingAnimal?.earTag ?: "")
    var breed by mutableStateOf(existingAnimal?.breed ?: Breed.CRUZAMENTO)
    var bloodGrade by mutableStateOf(existingAnimal?.bloodGrade ?: "")
    var birthDate by mutableStateOf(existingAnimal?.birthDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) ?: LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
    var sex by mutableStateOf(existingAnimal?.sex ?: Sex.FEMALE)
    var sireId by mutableStateOf<Long?>(existingAnimal?.sireId)
    var damId by mutableStateOf<Long?>(existingAnimal?.damId)
    var origin by mutableStateOf(existingAnimal?.origin ?: Origin.OWN_BORN)
    var category by mutableStateOf(existingAnimal?.category ?: AnimalCategory.CALF)
    var currentStatus by mutableStateOf(existingAnimal?.currentStatus ?: AnimalStatus.ACTIVE)
    var notes by mutableStateOf(existingAnimal?.notes ?: "")

    val scrollState = rememberScrollState()
    val snackbarHostState = SnackbarHostState()
    var showError by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var showDeleteConfirmation by mutableStateOf(false)
    var showSirePicker by mutableStateOf(false)
    var showDamPicker by mutableStateOf(false)

    val availableSires = viewModel.animals.filter { it.sex == Sex.MALE && it.currentStatus == AnimalStatus.ACTIVE }
    val availableDams = viewModel.animals.filter { it.sex == Sex.FEMALE && it.currentStatus == AnimalStatus.ACTIVE }

    val validateForm = {
        identificationNumber.isNotBlank() && birthDate.isNotBlank()
    }

    val saveAnimal = {
        if (!validateForm()) {
            errorMessage = "Preencha identificação e data de nascimento"
            showError = true
            return@saveAnimal
        }

        val animal = Animal(
            id = animalId ?: 0,
            propertyId = propertyId,
            identificationNumber = identificationNumber.trim().uppercase(),
            name = name.trim().takeIf { it.isNotBlank() },
            registrationNumber = registrationNumber.trim().takeIf { it.isNotBlank() },
            earTag = earTag.trim().takeIf { it.isNotBlank() },
            breed = breed,
            bloodGrade = bloodGrade.trim().takeIf { it.isNotBlank() },
            birthDate = parseDate(birthDate) ?: LocalDate.now(),
            sex = sex,
            sireId = sireId,
            damId = damId,
            origin = origin,
            category = category,
            currentStatus = currentStatus,
            notes = notes.trim().takeIf { it.isNotBlank() },
            photoPath = existingAnimal?.photoPath,
            createdAt = existingAnimal?.createdAt ?: java.time.Instant.now(),
            updatedAt = java.time.Instant.now()
        )

        viewModelScope.launch {
            try {
                if (isEditing) {
                    viewModel.updateAnimal(animal)
                } else {
                    viewModel.createAnimal(animal)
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
                title = { Text(text = if (isEditing) "Editar Animal" else "Novo Animal", style = MaterialTheme.typography.titleLarge) },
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
            // Identification Section
            SectionTitle(title = "Identificação")

            LGTextField(
                label = "Número Identificação *",
                value = identificationNumber,
                onValueChange = { identificationNumber = it.uppercase() },
                placeholder = "Ex: 001, BR123456",
                helperText = "Código único na propriedade"
            )

            LGTextField(
                label = "Nome",
                value = name,
                onValueChange = { name = it },
                placeholder = "Ex: Estrela, Luna"
            )

            LGTextField(
                label = "Número de Registro",
                value = registrationNumber,
                onValueChange = { registrationNumber = it },
                placeholder = "ABCZ, GIROLEITE, etc.",
                helperText = "Opcional - registro de associação"
            )

            LGTextField(
                label = "Brinco",
                value = earTag,
                onValueChange = { earTag = it },
                placeholder = "Ex: BR 001234",
                helperText = "Opcional - brinco oficial"
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Biological Data Section
            SectionTitle(title = "Dados Biológicos")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SelectionField(
                    label = "Raça *",
                    value = getBreedLabel(breed),
                    icon = androidx.compose.material.icons.outlined.Pets,
                    onClick = {
                        LGSelectionDialog(
                            title = "Raça",
                            items = Breed.values().toList(),
                            selectedItem = breed,
                            getLabel = ::getBreedLabel,
                            onConfirm = { breed = it },
                            onDismiss = {}
                        )
                    },
                    modifier = Modifier.weight(1f)
                )

                SelectionField(
                    label = "Sexo *",
                    value = getSexLabel(sex),
                    icon = androidx.compose.material.icons.outlined.Wc,
                    onClick = {
                        LGSelectionDialog(
                            title = "Sexo",
                            items = Sex.values().toList(),
                            selectedItem = sex,
                            getLabel = ::getSexLabel,
                            onConfirm = { sex = it },
                            onDismiss = {}
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            LGTextField(
                label = "Grau de Sangue",
                value = bloodGrade,
                onValueChange = { bloodGrade = it },
                placeholder = "Ex: 1/2, 3/4, 7/8, PO"
            )

            SelectionField(
                label = "Data Nascimento *",
                value = birthDate,
                icon = androidx.compose.material.icons.outlined.CalendarMonth,
                onClick = { /* Date picker */ }
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Genealogy Section
            SectionTitle(title = "Genealogia")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ParentSelectionField(
                    label = "Pai (Touro)",
                    value = sireId?.let { id -> viewModel.getAnimalById(id)?.identificationNumber } ?: "Não informado",
                    onClick = { showSirePicker = true },
                    icon = androidx.compose.material.icons.outlined.Male
                )
                ParentSelectionField(
                    label = "Mãe (Vaca)",
                    value = damId?.let { id -> viewModel.getAnimalById(id)?.identificationNumber } ?: "Não informado",
                    onClick = { showDamPicker = true },
                    icon = androidx.compose.material.icons.outlined.Female
                )
            }

            SelectionField(
                label = "Origem *",
                value = getOriginLabel(origin),
                icon = androidx.compose.material.icons.outlined.ArrowForward,
                onClick = {
                    LGSelectionDialog(
                        title = "Origem",
                        items = Origin.values().toList(),
                        selectedItem = origin,
                        getLabel = ::getOriginLabel,
                        onConfirm = { origin = it },
                        onDismiss = {}
                    )
                }
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Classification Section
            SectionTitle(title = "Classificação")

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
                            items = AnimalCategory.values().toList(),
                            selectedItem = category,
                            getLabel = ::getCategoryLabel,
                            onConfirm = { category = it },
                            onDismiss = {}
                        )
                    },
                    modifier = Modifier.weight(1f)
                )

                SelectionField(
                    label = "Situação *",
                    value = getStatusLabel(currentStatus),
                    icon = androidx.compose.material.icons.outlined.Flag,
                    onClick = {
                        LGSelectionDialog(
                            title = "Situação",
                            items = AnimalStatus.values().toList(),
                            selectedItem = currentStatus,
                            getLabel = ::getStatusLabel,
                            onConfirm = { currentStatus = it },
                            onDismiss = {}
                        )
                    },
                    modifier = Modifier.weight(1f)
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
                    onClick = saveAnimal,
                    label = if (isEditing) "Salvar Alterações" else "Cadastrar",
                    variant = ButtonVariant.FILLED,
                    modifier = Modifier.weight(1f)
                )
            }

            if (isEditing) {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
                LGButton(
                    onClick = { showDeleteConfirmation = true },
                    label = "Excluir Animal",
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
            title = "Excluir Animal",
            message = "Tem certeza que deseja excluir '$identificationNumber'? Esta ação não pode ser desfeita.",
            confirmText = "Excluir",
            cancelText = "Cancelar",
            onConfirm = {
                viewModelScope.launch {
                    try {
                        viewModel.deleteAnimal(animalId!!)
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

    if (showSirePicker) {
        ParentPickerDialog(
            title = "Selecionar Pai",
            animals = availableSires,
            selectedId = sireId,
            onSelect = { id ->
                sireId = id
                showSirePicker = false
            },
            onDismiss = { showSirePicker = false }
        )
    }

    if (showDamPicker) {
        ParentPickerDialog(
            title = "Selecionar Mãe",
            animals = availableDams,
            selectedId = damId,
            onSelect = { id ->
                damId = id
                showDamPicker = false
            },
            onDismiss = { showDamPicker = false }
        )
    }
}

@Composable
fun ParentPickerDialog(
    title: String,
    animals: List<Animal>,
    selectedId: Long?,
    onSelect: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                androidx.compose.material3.Text(
                    text = "Sem pai/mãe",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clickable { onSelect(null); onDismiss() }
                )
                Divider()
                animals.forEach { animal ->
                    val isSelected = animal.id == selectedId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clickable { onSelect(animal.id); onDismiss() },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = animal.identificationNumber,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            animal.name?.let { n ->
                                Text(
                                    text = n,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (isSelected) {
                            androidx.compose.material.icons.filled.Check(
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Divider()
                }
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(text = "Cancelar", fontWeight = FontWeight.Medium)
            }
        }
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

@Composable
fun ParentSelectionField(
    label: String,
    value: String,
    onClick: () -> Unit,
    icon: ImageVector
) {
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = {},
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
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

fun getBreedLabel(breed: Breed): String {
    return when (breed) {
        Breed.GIROLANDO -> "Girolando"
        Breed.HOLANDES -> "Holandês"
        Breed.JERSEY -> "Jersey"
        Breed.GUERNSEY -> "Guernsey"
        Breed.PARDO_SUIÇO -> "Pardo-Suíço"
        Breed.OUTROS -> "Outros"
        Breed.CRUZAMENTO -> "Cruzamento"
    }
}

fun getSexLabel(sex: Sex): String {
    return when (sex) {
        Sex.FEMALE -> "Fêmea"
        Sex.MALE -> "Macho"
    }
}

fun getOriginLabel(origin: Origin): String {
    return when (origin) {
        Origin.OWN_BORN -> "Nascida na propriedade"
        Origin.PURCHASED -> "Comprada"
        Origin.DONATION -> "Doação"
        Origin.LEASE -> "Arrendada/Parceria"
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

fun parseDate(text: String): LocalDate? {
    return try {
        LocalDate.parse(text, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    } catch (e: Exception) {
        null
    }
}