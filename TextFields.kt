package com.leitegestor.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun LGTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    helperText: String? = null,
    errorText: String? = null,
    isError: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = 1
) {
    val colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
        unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
        disabledIndicatorColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.38f),
        errorIndicatorColor = MaterialTheme.colorScheme.error,
        errorContainerColor = MaterialTheme.colorScheme.errorContainer,
        errorLabelColor = MaterialTheme.colorScheme.error
    )

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(text = label, style = MaterialTheme.typography.labelLarge) },
        placeholder = { Text(text = placeholder, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = leadingIcon?.let { { Icon(imageVector = it, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) } },
        trailingIcon = trailingIcon?.let { {
            Icon(
                imageVector = it,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onTrailingIconClick?.invoke() }
                    .padding(16.dp)
            )
        } },
        singleLine = singleLine,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        textAlign = textAlign,
        isError = isError,
        enabled = enabled,
        colors = colors,
        textStyle = MaterialTheme.typography.bodyLarge
    )

    if (helperText != null && !isError) {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = helperText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (isError && errorText != null) {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = errorText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
fun LGNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    helperText: String? = null,
    errorText: String? = null,
    isError: Boolean = false,
    suffix: String? = null,
    decimals: Int = 2,
    enabled: Boolean = true,
    allowNegative: Boolean = false
) {
    val keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    val visualTransformation = NumberVisualTransformation(decimals, allowNegative)

    LGTextField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        helperText = helperText,
        errorText = errorText,
        isError = isError,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        enabled = enabled,
        textAlign = TextAlign.End
    )

    suffix?.let {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = it,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

class NumberVisualTransformation(
    private val decimals: Int,
    private val allowNegative: Boolean
) : VisualTransformation {
    override fun filter(text: androidx.compose.ui.text.AnnotatedString): androidx.compose.ui.text.TransformedText {
        val original = text.text
        var filtered = original.filter { it.isDigit() || it == ',' || it == '.' || (allowNegative && it == '-') }

        // Replace comma with dot for processing
        filtered = filtered.replace(',', '.')

        // Ensure only one decimal separator
        val parts = filtered.split('.')
        if (parts.size > 2) {
            filtered = parts[0] + "." + parts.drop(1).joinToString("")
        }

        // Limit decimal places
        if (parts.size == 2 && parts[1].length > decimals) {
            filtered = "${parts[0]}.${parts[1].take(decimals)}"
        }

        // Handle negative sign
        if (!allowNegative && filtered.startsWith("-")) {
            filtered = filtered.substring(1)
        }

        return androidx.compose.ui.text.TransformedText(
            androidx.compose.ui.text.AnnotatedString(filtered),
            object : androidx.compose.ui.text.input.OffsetMapping {
                override fun originalToTransformed(offset: Int): Int = offset
                override fun transformedToOriginal(offset: Int): Int = offset
            }
        )
    }
}

@Composable
fun LGMoneyField(
    label: String,
    value: BigDecimal,
    onValueChange: (BigDecimal) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "R$ 0,00",
    helperText: String? = null,
    errorText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true
) {
    val stringValue = androidx.compose.runtime.remember { mutableStateOf(value.toPlainString()) }
    val formatted = androidx.compose.runtime.remember { mutableStateOf(formatCurrency(value)) }

    LGTextField(
        label = label,
        value = stringValue.value,
        onValueChange = { newValue ->
            stringValue.value = newValue
            val parsed = parseCurrency(newValue)
            if (parsed != null) {
                formatted.value = formatCurrency(parsed)
                onValueChange(parsed)
            }
        },
        modifier = modifier,
        placeholder = placeholder,
        helperText = helperText,
        errorText = errorText,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        visualTransformation = MoneyVisualTransformation(),
        enabled = enabled,
        textAlign = TextAlign.End
    )
}

class MoneyVisualTransformation : VisualTransformation {
    override fun filter(text: androidx.compose.ui.text.AnnotatedString): androidx.compose.ui.text.TransformedText {
        val original = text.text
        var filtered = original.filter { it.isDigit() || it == ',' || it == '.' }

        filtered = filtered.replace('.', ',')

        val parts = filtered.split(',')
        if (parts.size > 2) {
            filtered = parts[0] + "," + parts.drop(1).joinToString("")
        }

        if (parts.size == 2 && parts[1].length > 2) {
            filtered = "${parts[0]},${parts[1].take(2)}"
        }

        return androidx.compose.ui.text.TransformedText(
            androidx.compose.ui.text.AnnotatedString(filtered),
            object : androidx.compose.ui.text.input.OffsetMapping {
                override fun originalToTransformed(offset: Int): Int = offset
                override fun transformedToOriginal(offset: Int): Int = offset
            }
        )
    }
}

fun formatCurrency(value: BigDecimal): String {
    val symbols = DecimalFormatSymbols(Locale("pt", "BR"))
    symbols.decimalSeparator = ','
    symbols.groupingSeparator = '.'
    val format = DecimalFormat("#,##0.00", symbols)
    return "R$ ${format.format(value)}"
}

fun parseCurrency(text: String): BigDecimal? {
    return try {
        val cleaned = text.replace("R$", "").replace(".", "").replace(",", ".").trim()
        if (cleaned.isEmpty()) BigDecimal.ZERO else BigDecimal(cleaned)
    } catch (e: Exception) {
        null
    }
}

fun parseNumber(text: String, decimals: Int = 2): BigDecimal? {
    return try {
        val cleaned = text.replace(".", "").replace(",", ".").trim()
        if (cleaned.isEmpty()) BigDecimal.ZERO else BigDecimal(cleaned).setScale(decimals, BigDecimal.ROUND_HALF_UP)
    } catch (e: Exception) {
        null
    }
}