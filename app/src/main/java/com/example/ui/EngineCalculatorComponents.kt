package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EngineCardsColumn(
    engineState: EngineCalculatorState,
    formatInput: (String) -> String,
    onSelectSolveFor: (EngineVariable) -> Unit,
    onSelectInput: (EngineVariable) -> Unit,
    onCyclePowerUnit: () -> Unit,
    onCycleTorqueUnit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth(),
        ) {
            EngineVariable.entries.forEachIndexed { index, variable ->
                SegmentedButton(
                    selected = engineState.solveFor == variable,
                    onClick = { onSelectSolveFor(variable) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = EngineVariable.entries.size,
                    ),
                    modifier = Modifier.testTag("engine_solve_${variable.name}"),
                ) {
                    Text(
                        text = variable.label,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        EngineFieldCard(
            title = stringResource(R.string.engine_label_power),
            unitSymbol = engineState.powerUnit.symbol,
            valueText = if (engineState.solveFor == EngineVariable.POWER) {
                engineState.solvedFormatted
            } else {
                formatInput(engineState.powerInput)
            },
            isResult = engineState.solveFor == EngineVariable.POWER,
            isEditing = engineState.solveFor != EngineVariable.POWER && engineState.activeInput == EngineVariable.POWER,
            unitChangeable = true,
            onCardClick = { onSelectInput(EngineVariable.POWER) },
            onCycleUnit = onCyclePowerUnit,
            testTag = "engine_card_power",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )

        EngineFieldCard(
            title = stringResource(R.string.engine_label_torque),
            unitSymbol = engineState.torqueUnit.symbol,
            valueText = if (engineState.solveFor == EngineVariable.TORQUE) {
                engineState.solvedFormatted
            } else {
                formatInput(engineState.torqueInput)
            },
            isResult = engineState.solveFor == EngineVariable.TORQUE,
            isEditing = engineState.solveFor != EngineVariable.TORQUE && engineState.activeInput == EngineVariable.TORQUE,
            unitChangeable = true,
            onCardClick = { onSelectInput(EngineVariable.TORQUE) },
            onCycleUnit = onCycleTorqueUnit,
            testTag = "engine_card_torque",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )

        EngineFieldCard(
            title = stringResource(R.string.engine_label_rpm),
            unitSymbol = engineState.rpmUnit.symbol,
            valueText = if (engineState.solveFor == EngineVariable.RPM) {
                engineState.solvedFormatted
            } else {
                formatInput(engineState.rpmInput)
            },
            isResult = engineState.solveFor == EngineVariable.RPM,
            isEditing = engineState.solveFor != EngineVariable.RPM && engineState.activeInput == EngineVariable.RPM,
            unitChangeable = false,
            onCardClick = { onSelectInput(EngineVariable.RPM) },
            onCycleUnit = {},
            testTag = "engine_card_rpm",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
    }
}

@Composable
private fun EngineFieldCard(
    title: String,
    unitSymbol: String,
    valueText: String,
    isResult: Boolean,
    isEditing: Boolean,
    unitChangeable: Boolean,
    onCardClick: () -> Unit,
    onCycleUnit: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()
    val containerColor = when {
        isResult -> MaterialTheme.colorScheme.surfaceContainerHigh
        isEditing -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val border = if (isEditing) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    } else {
        null
    }

    Card(
        onClick = onCardClick,
        enabled = !isResult,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            disabledContainerColor = containerColor,
        ),
        border = border,
        modifier = modifier.testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (isResult) {
                        Text(
                            text = stringResource(R.string.engine_result),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else if (isEditing) {
                        Text(
                            text = stringResource(R.string.engine_editing),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                if (unitChangeable) {
                    Surface(
                        onClick = onCycleUnit,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier.testTag("${testTag}_unit"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = unitSymbol,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Icon(
                                imageVector = Icons.Outlined.SwapHoriz,
                                contentDescription = stringResource(R.string.cd_select_unit),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                } else {
                    Text(
                        text = unitSymbol,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scroll),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.End,
            ) {
                val fontSize = when {
                    valueText.length > 11 -> 22.sp
                    valueText.length > 8 -> 26.sp
                    else -> 30.sp
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = fontSize,
                        fontWeight = if (isResult) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                    color = if (isResult) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}
