package com.application.synccartandroid.ui.house

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.maxLengthTrim


private enum class HouseSetupMode(val label: String) {
    CREATE("Crear casa"),
    JOIN("Unirme a una")
}

private const val MAX_HOUSE_NAME_LENGTH = 100

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HouseSetupScreen(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onCreateHouse: (houseName: String) -> Unit,
    onJoinHouse: (inviteCode: String) -> Unit,
    onClearError: () -> Unit = {}
) {
    var selectedMode by remember { mutableStateOf(HouseSetupMode.CREATE) }
    val houseNameState = rememberTextFieldState()
    val inviteCodeState = rememberTextFieldState()
    var showValidationErrors by remember { mutableStateOf(false) }

    val keyboardController = LocalSoftwareKeyboardController.current

    val houseNameText = houseNameState.text.toString().trim()
    val inviteCodeText = inviteCodeState.text.toString().trim()

    LaunchedEffect(selectedMode, houseNameText, inviteCodeText) {
        if (errorMessage != null) {
            onClearError()
        }
    }

    val houseNameError = if (showValidationErrors && selectedMode == HouseSetupMode.CREATE) {
        when {
            houseNameText.isEmpty() -> "Escribe un nombre para tu casa"
            houseNameText.length < 3 -> "Debe tener al menos 3 caracteres"
            else -> null
        }
    } else null

    val inviteCodeError = if (showValidationErrors && selectedMode == HouseSetupMode.JOIN) {
        when {
            inviteCodeText.isEmpty() -> "Introduce el código de la casa"
            inviteCodeText.length < 4 -> "El código es demasiado corto"
            else -> null
        }
    } else null

    fun submit() {
        if (isLoading) return
        showValidationErrors = true

        when (selectedMode) {
            HouseSetupMode.CREATE -> {
                val cleanName = houseNameState.text.toString().trim()
                if (cleanName.length >= 3) {
                    keyboardController?.hide()
                    onCreateHouse(cleanName)
                }
            }
            HouseSetupMode.JOIN -> {
                val cleanCode = inviteCodeState.text.toString().trim()
                if (cleanCode.length >= 4) {
                    keyboardController?.hide()
                    onJoinHouse(cleanCode)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Cabecera
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Configura tu casa",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Crea un hogar nuevo o únete al de tu familia para compartir la lista de la compra.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Selector moderno de Material 3 para alternar entre Crear o Unirse
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HouseSetupMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = HouseSetupMode.entries.size
                            ),
                            onClick = {
                                if (!isLoading) {
                                    selectedMode = mode
                                    showValidationErrors = false
                                }
                            },
                            selected = selectedMode == mode,
                            enabled = !isLoading,
                            label = { Text(mode.label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

                // Formulario animado según la opción elegida
                AnimatedContent(
                    targetState = selectedMode,
                    transitionSpec = {
                        fadeIn(effectsSpec) togetherWith fadeOut(effectsSpec)
                    },
                    label = "house_setup_mode"
                ) { mode ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        when (mode) {
                            HouseSetupMode.CREATE -> {
                                OutlinedTextField(
                                    state = houseNameState,
                                    enabled = !isLoading,
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Nombre de la casa") },
                                    placeholder = { Text("Ej. Casa Centro, Piso Familia...") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null
                                        )
                                    },
                                    inputTransformation = InputTransformation.maxLengthTrim(MAX_HOUSE_NAME_LENGTH),
                                    isError = houseNameError != null,
                                    supportingText = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = houseNameError ?: "Podrás invitar a más personas después.",
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "${houseNameState.text.length}/$MAX_HOUSE_NAME_LENGTH"
                                            )
                                        }
                                    },
                                    lineLimits = TextFieldLineLimits.SingleLine,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Sentences,
                                        imeAction = ImeAction.Done
                                    ),
                                    onKeyboardAction = { submit() },
                                    shape = MaterialTheme.shapes.medium
                                )
                            }

                            HouseSetupMode.JOIN -> {
                                OutlinedTextField(
                                    state = inviteCodeState,
                                    enabled = !isLoading,
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Código de invitación") },
                                    placeholder = { Text("Ej. HOGAR-4829") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null
                                        )
                                    },
                                    isError = inviteCodeError != null,
                                    supportingText = inviteCodeError?.let { error -> { Text(error) } }
                                        ?: { Text("Pide el código a alguien que ya esté en la casa.") },
                                    lineLimits = TextFieldLineLimits.SingleLine,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Characters,
                                        autoCorrectEnabled = false,
                                        imeAction = ImeAction.Done
                                    ),
                                    onKeyboardAction = { submit() },
                                    shape = MaterialTheme.shapes.medium
                                )
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Botón inferior
            Button(
                onClick = { submit() },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
                    .height(56.dp),
                shape = MaterialTheme.shapes.large
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (selectedMode == HouseSetupMode.CREATE) {
                            "Creando casa..."
                        } else {
                            "Uniéndote..."
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                } else {
                    Text(
                        text = if (selectedMode == HouseSetupMode.CREATE) {
                            "Crear casa y continuar"
                        } else {
                            "Unirme y continuar"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun HouseSetupScreenPreview() {
    MaterialExpressiveTheme(
        motionScheme = MotionScheme.expressive()
    ) {
        HouseSetupScreen(
            onCreateHouse = {},
            onJoinHouse = {}
        )
    }
}