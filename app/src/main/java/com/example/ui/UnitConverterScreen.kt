package com.example.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.CalculatorEngine
import com.example.domain.MeasureUnit
import com.example.domain.UnitCategory

private enum class UnitPickerTarget { FROM, TO }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen(
    viewModel: UnitConverterViewModel,
    onCopyResult: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var pickerTarget by remember { mutableStateOf<UnitPickerTarget?>(null) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        val isWide = maxWidth >= 720.dp || maxWidth > maxHeight
        val isCompactHeight = maxHeight < 500.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp),
        ) {
            // Header + Category Chips
            Text(
                text = stringResource(R.string.unit_converter_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(UnitCategory.entries) { category ->
                    val selected = !uiState.isEngineMode && category == uiState.category
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.onSelectCategory(category) },
                        label = {
                            Text(
                                text = category.displayName,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        border = null,
                        shape = CircleShape,
                        modifier = Modifier.testTag("unit_cat_${category.name}"),
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.isEngineMode,
                        onClick = viewModel::onSelectEngineMode,
                        label = {
                            Text(
                                text = stringResource(R.string.unit_cat_engine),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        ),
                        border = null,
                        shape = CircleShape,
                        modifier = Modifier.testTag("unit_cat_ENGINE"),
                    )
                }
            }

            val copyTargetText = if (uiState.isEngineMode) {
                val e = uiState.engineState
                val sym = when (e.solveFor) {
                    EngineVariable.POWER -> e.powerUnit.symbol
                    EngineVariable.TORQUE -> e.torqueUnit.symbol
                    EngineVariable.RPM -> e.rpmUnit.symbol
                }
                if (e.solvedPlain.isNotEmpty()) "${e.solvedFormatted} $sym" else ""
            } else {
                uiState.outputFormatted
            }

            val hasCopyable = if (uiState.isEngineMode) {
                uiState.engineState.solvedPlain.isNotEmpty()
            } else {
                uiState.outputPlain.isNotEmpty()
            }

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (uiState.isEngineMode) {
                        EngineCardsColumn(
                            engineState = uiState.engineState,
                            formatInput = viewModel::formatRawInput,
                            onSelectSolveFor = viewModel::onSelectEngineSolveFor,
                            onSelectInput = viewModel::onSelectEngineInput,
                            onCyclePowerUnit = viewModel::onCycleEnginePowerUnit,
                            onCycleTorqueUnit = viewModel::onCycleEngineTorqueUnit,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    } else {
                        UnitCardsColumn(
                            uiState = uiState,
                            displayInput = viewModel.formattedInput(),
                            onPickFrom = { pickerTarget = UnitPickerTarget.FROM },
                            onPickTo = { pickerTarget = UnitPickerTarget.TO },
                            onSwap = viewModel::onSwapUnits,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                    ConverterNumericKeypad(
                        supportsNegative = !uiState.isEngineMode && uiState.category.supportsNegative,
                        hasCopyableResult = hasCopyable,
                        onDigit = viewModel::onDigit,
                        onDecimal = viewModel::onDecimal,
                        onToggleSign = viewModel::onToggleSign,
                        onBackspace = viewModel::onBackspace,
                        onClear = viewModel::onClear,
                        onSwap = viewModel::onSwapUnits,
                        onCopy = { if (copyTargetText.isNotEmpty()) onCopyResult(copyTargetText) },
                        compactKeys = isCompactHeight,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (uiState.isEngineMode) {
                            EngineCardsColumn(
                                engineState = uiState.engineState,
                                formatInput = viewModel::formatRawInput,
                                onSelectSolveFor = viewModel::onSelectEngineSolveFor,
                                onSelectInput = viewModel::onSelectEngineInput,
                                onCyclePowerUnit = viewModel::onCycleEnginePowerUnit,
                                onCycleTorqueUnit = viewModel::onCycleEngineTorqueUnit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(0.50f),
                            )
                        } else {
                            UnitCardsColumn(
                                uiState = uiState,
                                displayInput = viewModel.formattedInput(),
                                onPickFrom = { pickerTarget = UnitPickerTarget.FROM },
                                onPickTo = { pickerTarget = UnitPickerTarget.TO },
                                onSwap = viewModel::onSwapUnits,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(0.45f),
                            )
                        }

                        ConverterNumericKeypad(
                            supportsNegative = !uiState.isEngineMode && uiState.category.supportsNegative,
                            hasCopyableResult = hasCopyable,
                            onDigit = viewModel::onDigit,
                            onDecimal = viewModel::onDecimal,
                            onToggleSign = viewModel::onToggleSign,
                            onBackspace = viewModel::onBackspace,
                            onClear = viewModel::onClear,
                            onSwap = viewModel::onSwapUnits,
                            onCopy = { if (copyTargetText.isNotEmpty()) onCopyResult(copyTargetText) },
                            compactKeys = uiState.isEngineMode,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(if (uiState.isEngineMode) 0.50f else 0.55f),
                        )
                    }
                }
            }
        }
    }

    pickerTarget?.let { target ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val selectedId = if (target == UnitPickerTarget.FROM) uiState.fromUnit.id else uiState.toUnit.id
        ModalBottomSheet(
            onDismissRequest = { pickerTarget = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text(
                    text = stringResource(R.string.unit_select_title, uiState.category.displayName),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                ) {
                    items(uiState.availableUnits, key = { it.id }) { unit ->
                        val isSelected = unit.id == selectedId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (target == UnitPickerTarget.FROM) {
                                        viewModel.onSelectFromUnit(unit)
                                    } else {
                                        viewModel.onSelectToUnit(unit)
                                    }
                                    pickerTarget = null
                                }
                                .padding(horizontal = 8.dp, vertical = 14.dp)
                                .testTag("unit_option_${unit.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                ) {
                                    Text(
                                        text = unit.symbol,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                                Text(
                                    text = unit.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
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
private fun UnitCardsColumn(
    uiState: UnitConverterUiState,
    displayInput: String,
    onPickFrom: () -> Unit,
    onPickTo: () -> Unit,
    onSwap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            UnitValueCard(
                label = stringResource(R.string.label_from),
                unit = uiState.fromUnit,
                valueText = displayInput,
                isPrimaryOutput = false,
                onSelectUnit = onPickFrom,
                testTag = "unit_from_card",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            UnitValueCard(
                label = stringResource(R.string.label_to),
                unit = uiState.toUnit,
                valueText = uiState.outputFormatted,
                isPrimaryOutput = true,
                onSelectUnit = onPickTo,
                testTag = "unit_to_card",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }

        FilledTonalIconButton(
            onClick = onSwap,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
                .size(44.dp)
                .testTag("unit_swap_button"),
        ) {
            Icon(
                imageVector = Icons.Outlined.SwapVert,
                contentDescription = stringResource(R.string.cd_swap_units),
            )
        }
    }
}

@Composable
private fun UnitValueCard(
    label: String,
    unit: MeasureUnit,
    valueText: String,
    isPrimaryOutput: Boolean,
    onSelectUnit: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = if (isPrimaryOutput) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
        ),
        modifier = modifier.testTag(testTag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    onClick = onSelectUnit,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.testTag("${testTag}_selector"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "${unit.name} (${unit.symbol})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.cd_select_unit),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scroll),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.End,
            ) {
                val fontSize = when {
                    valueText.length > 14 -> 24.sp
                    valueText.length > 10 -> 30.sp
                    else -> 36.sp
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = fontSize,
                        fontWeight = if (isPrimaryOutput) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (isPrimaryOutput) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    softWrap = false,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = unit.symbol,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
        }
    }
}
