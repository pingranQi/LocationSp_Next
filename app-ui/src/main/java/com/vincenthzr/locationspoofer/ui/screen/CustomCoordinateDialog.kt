package com.vincenthzr.locationspoofer.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.East
import androidx.compose.material.icons.outlined.North
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vincenthzr.locationspoofer.ui.R
import com.vincenthzr.locationspoofer.ui.theme.AppColors
import com.vincenthzr.locationspoofer.utils.CoordinateInputParser
import java.util.Locale

@Composable
fun CustomCoordinateDialog(
    initialLat: String,
    initialLng: String,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var lat by remember { mutableStateOf(initialLat) }
    var lng by remember { mutableStateOf(initialLng) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val primary = AppColors.primary(isDark)
    val textSecondary = AppColors.textSecondary(isDark)
    val currentContext = LocalContext.current
    val currentConfiguration = LocalConfiguration.current
    val clipboard = LocalClipboardManager.current

    val rangeErrorText = stringResource(R.string.coord_range_error)
    val parseFailedText = stringResource(R.string.paste_parse_failed)

    fun applyParsed(parsed: CoordinateInputParser.ParsedCoordinate) {
        lat = String.format(Locale.US, "%.6f", parsed.latitude)
        lng = String.format(Locale.US, "%.6f", parsed.longitude)
        errorMessage = null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.imePadding(),
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            CompositionLocalProvider(
                LocalContext provides currentContext,
                LocalConfiguration provides currentConfiguration
            ) {
                Text(
                    stringResource(R.string.custom_coordinate_title),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        text = {
            CompositionLocalProvider(
                LocalContext provides currentContext,
                LocalConfiguration provides currentConfiguration
            ) {
                Column {
                    Text(
                        stringResource(R.string.custom_coord_desc),
                        color = textSecondary,
                        fontSize = 13.5.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    TextButton(
                        onClick = {
                            val clipText = clipboard.getText()?.text.orEmpty()
                            val parsed = CoordinateInputParser.parse(clipText)
                            if (parsed != null) {
                                applyParsed(parsed)
                            } else {
                                errorMessage = parseFailedText
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Row {
                            Icon(
                                Icons.Outlined.ContentPaste,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.paste_and_parse_coord),
                                color = primary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = lng,
                        onValueChange = { input ->
                            val parsed = CoordinateInputParser.parse(input)
                            if (parsed != null && (input.contains(',') || input.contains('，') || input.contains('°') || input.contains("http") || input.startsWith("geo:", true))) {
                                applyParsed(parsed)
                            } else {
                                lng = input
                                errorMessage = null
                            }
                        },
                        label = { Text(stringResource(R.string.longitude)) },
                        placeholder = {
                            Text(stringResource(R.string.coordinate_hint), color = textSecondary)
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.East,
                                null,
                                tint = textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = coordinateFieldColors()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = lat,
                        onValueChange = { input ->
                            val parsed = CoordinateInputParser.parse(input)
                            if (parsed != null && (input.contains(',') || input.contains('，') || input.contains('°') || input.contains("http") || input.startsWith("geo:", true))) {
                                applyParsed(parsed)
                            } else {
                                lat = input
                                errorMessage = null
                            }
                        },
                        label = { Text(stringResource(R.string.latitude)) },
                        placeholder = {
                            Text(stringResource(R.string.coordinate_hint), color = textSecondary)
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.North,
                                null,
                                tint = textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = coordinateFieldColors()
                    )
                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            CompositionLocalProvider(
                LocalContext provides currentContext,
                LocalConfiguration provides currentConfiguration
            ) {
                TextButton(
                    onClick = {
                        val parsedLat = lat.trim().toDoubleOrNull()
                        val parsedLng = lng.trim().toDoubleOrNull()
                        if (parsedLat == null || parsedLng == null ||
                            !parsedLat.isFinite() || !parsedLng.isFinite() ||
                            parsedLat !in -90.0..90.0 || parsedLng !in -180.0..180.0
                        ) {
                            errorMessage = rangeErrorText
                        } else {
                            onConfirm(lat.trim(), lng.trim())
                        }
                    }
                ) {
                    Text(
                        stringResource(R.string.confirm),
                        color = primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        dismissButton = {
            CompositionLocalProvider(
                LocalContext provides currentContext,
                LocalConfiguration provides currentConfiguration
            ) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel), color = textSecondary)
                }
            }
        }
    )
}

@Composable
fun LocalizedDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(),
    content: @Composable () -> Unit
) {
    val currentContext = LocalContext.current
    val currentConfiguration = LocalConfiguration.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        CompositionLocalProvider(
            LocalContext provides currentContext,
            LocalConfiguration provides currentConfiguration
        ) {
            content()
        }
    }
}
