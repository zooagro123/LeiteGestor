package com.leitegestor.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LGButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String,
    icon: ImageVector? = null,
    isLoading: Boolean = false,
    variant: ButtonVariant = ButtonVariant.FILLED,
    colors: ButtonColors = ButtonDefaults.buttonColors()
) {
    val buttonContent = {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                icon?.let {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (icon != null) androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    when (variant) {
        ButtonVariant.FILLED -> Button(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled && !isLoading,
            colors = colors
        ) { buttonContent() }

        ButtonVariant.OUTLINED -> androidx.compose.material3.OutlinedButton(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled && !isLoading
        ) { buttonContent() }

        ButtonVariant.TEXT -> androidx.compose.material3.TextButton(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled && !isLoading
        ) { buttonContent() }

        ButtonVariant.ELEVATED -> androidx.compose.material3.ElevatedButton(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled && !isLoading
        ) { buttonContent() }
    }
}

enum class ButtonVariant {
    FILLED, OUTLINED, TEXT, ELEVATED
}

@Composable
fun LGIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector,
    contentDescription: String,
    size: androidx.compose.ui.unit.Dp = 48.dp,
    tint: Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(size),
        enabled = enabled
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun LGFAB(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean = true,
    containerColor: Color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
    contentColor: Color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
) {
    androidx.compose.material3.FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        containerColor = containerColor,
        contentColor = contentColor,
        shape = androidx.compose.material3.Shapes.medium
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun LGExtendedFAB(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector,
    text: String,
    contentDescription: String,
    enabled: Boolean = true
) {
    androidx.compose.material3.ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        icon = { Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(24.dp)) },
        text = { Text(text = text, fontWeight = FontWeight.Medium) },
        contentDescription = contentDescription
    )
}