package com.leitegestor.presentation.ui.reproduction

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
import com.leitegestor.data.database.entities.ReproductionEvent
import com.leitegestor.data.database.entities.ReproductionEventType
import com.leitegestor.data.database.entities.PregnancyResult
import com.leitegestor.data.database.entities.Property
import com.leitegestor.presentation.ui.components.LGButton
import com.leitegestor.presentation.ui.components.LGCard
import com.leitegestor.presentation.ui.components.LGNumberField
import com.leitegestor.presentation.ui.components.LGTextField
import com.leitegestor.presentation.ui.components.LGSelectionDialog
import com.leitegestor.presentation.ui.components.LGConfirmDialog
import com.leitegestor.presentation.viewmodel.AnimalViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ReproductionEntryScreen(
    propertyId: Long,
    animalId: Long? = null,
    onSave: (ReproductionEvent) -> Unit,
    onCancel: () -> Unit,
    viewModel: AnimalViewModel = hiltViewModel()
) {
    viewModel.setPropertyId(propertyId)

    var eventType by mutableStateOf(ReproductionEventType.ESTRUS_OBSERVED)
    var eventDate by mutableStateOf(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
    var sireIdentifier by mutableStateOf("")
    var sireRegistration by mutableStateOf("")
    var protocol by mutableStateOf("")
    var result by mutableStateOf(PregnancyResult?)
    var responsible by mutableStateOf("")
    var notes by mutableStateOf("")

    var showError by mutableStateOf(false)
    val snackbarHostState = SnackbarHostState()
    var errorMessage by mutableStateOf<String?>(null)

    val validateForm = {
        eventDate.isNotBlank() && eventType.name.isNotBlank()
    }

    val saveEvent = {
        if (!validateForm()) {
            errorMessage = "Preencha o tipo de evento e data"
            showError = true
            return@saveEvent
        }

        val event = ReproductionEvent(
            id = 0L,
            propertyId = propertyId,
            animalId = animalId ?: 0L,
            eventDate = LocalDate.now(),
            eventType = eventType,
            sireIdentifier = sireIdentifier.trim().takeIf { it.isNotBlank() },
            sireRegistration = sireRegistration.trim().takeIf { it.isNotBlank() },
            protocol = protocol.trim().takeIf { it.isNotBlank() },
            result = result,
            responsible = responsible.trim().takeIf { it.isNotBlank() },
            notes = notes.trim().takeIf { it.isNotBlank() },
            createdAt = java.time.Instant.now(),
            updatedAt = java.time.Instant.now()
        )

        viewModelScope.launch {
            try {
                viewModelScope.launch {
                    onSave(event)
                }
                onCancel()
            } catch (e: Exception) {
                errorMessage = "Erro ao registrar evento: ${e.message}"
                showError = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Registrar Evento Reprodutivo", style = MaterialTheme.typography.titleLarge)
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
            // Event info
            SectionTitle(title = "Dados do Evento")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SelectionField(
                    label = "Tipo de Evento *",
                    value = eventType.name,
                    icon = when (eventType) {
                        ReproductionEventType.ESTRUS_OBSERVED -> androidx.compose.material.icons.outlined.Event
                        ReproductionEventType.ARTIFICIAL_INSEMINATION -> androidx.compose.material.icons.outlined.InsertInv
                        ReproductionEventType.FIXED_TIME_AI -> androidx.compose.material.icons.outlined.DateRange
                        ReproductionEventType.NATURAL_MATING -> androidx.compose.material.icons.outlined.Favorite
                        ReproductionEventType.PREGNANCY_DIAGNOSIS -> androidx.compose.material.icons.outlined.Book
                        ReproductionEventType.DRY_OFF -> androidx.compose.material.icons.outlined.Delete
                        ReproductionEventType.CALVING -> androidx.compose.material.icons.outlined.TrendingUp
                        ReproductionEventType.ABORTION -> androidx.compose.material.icons.outlined.Error
                        ReproductionEventType.PREGNANCY_LOSS -> androidx.compose.material.icons.outlined.Help
                        else -> androidx.compose.material.icons.outlined.Help
                    },
                    onClick = {
                        // Open type selector
                    }
                )
            }

            LGTextField(
                label = "Data *",
                value = eventDate,
                onValueChange = { eventDate = it },
                placeholder = "DD/MM/AAAA",
                keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Date),
                visualTransformation = androidx.compose.ui.text.input.DatePickerVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Sire info
            LGTextField(
                label = "Touro / Sêmen *",
                value = sireIdentifier,
                onValueChange = { sireIdentifier = it },
                placeholder = "Ex: Touro ZEBU, sêmen AI 5027"
            )

            LGTextField(
                label = "Registro do Reprodutor",
                value = sireRegistration,
                onValueChange = { sireRegistration = it },
                placeholder = "Ex: GIROLEITE, GIROLANDO, etc."
            )

            LGTextField(
                label = "Protocolo (IATF)",
                value = protocol,
                onValueChange = { protocol = it },
                placeholder = "Ex: CO-Synch, Ovsynch, etc."
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Result
            LGTextField(
                label = "Resultado",
                value = result?.let { when (it) {
                    PregnancyResult.POSITIVE -> "Positivo"
                    PregnancyResult.NEGATIVE -> "Negativo"
                    PregnancyResult.RECHECK -> "Re-cheque"
                } } ?: "Não informado",
                onValueChange = { result = result?.copy(name = it)?.takeIf { true } ?: PregnancyResult.POSITIVE },
                placeholder = "Positivo/Negativo/Re-cheque"
            )

            // Responsible
            LGTextField(
                label = "Responsável",
                value = responsible,
                onValueChange = { responsible = it },
                placeholder = "Ex: João, Maria, Técnico"
            )

            // Notes
            LGTextField(
                label = "Observações",
                value = notes,
                onValueChange = { notes = it },
                placeholder = "Informações adicionais...",
                singleLine = false,
                maxLines = 3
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
                    onClick = saveEvent,
                    label = "Salvar Evento",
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