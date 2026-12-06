package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R

enum class EngineLabTab {
    FIRING_ORDER,
    POWER_TORQUE,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EngineHubScreen(
    firingOrderViewModel: FiringOrderViewModel,
    unitConverterViewModel: UnitConverterViewModel,
    onCopyResult: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableStateOf(EngineLabTab.FIRING_ORDER) }
    val unitUiState by unitConverterViewModel.uiState.collectAsStateWithLifecycle()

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
            Text(
                text = stringResource(R.string.engine_hub_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
            ) {
                EngineLabTab.entries.forEachIndexed { index, tab ->
                    val labelRes = if (tab == EngineLabTab.FIRING_ORDER) {
                        R.string.engine_tab_firing
                    } else {
                        R.string.engine_tab_power
                    }
                    SegmentedButton(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = EngineLabTab.entries.size,
                        ),
                        modifier = Modifier.testTag("engine_hub_tab_${tab.name}"),
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            when (selectedTab) {
                EngineLabTab.FIRING_ORDER -> FiringOrderScreen(
                    viewModel = firingOrderViewModel,
                    onCopyResult = onCopyResult,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )

                EngineLabTab.POWER_TORQUE -> {
                    val engineState = unitUiState.engineState
                    val sym = when (engineState.solveFor) {
                        EngineVariable.POWER -> engineState.powerUnit.symbol
                        EngineVariable.TORQUE -> engineState.torqueUnit.symbol
                        EngineVariable.RPM -> engineState.rpmUnit.symbol
                    }
                    val copyText = if (engineState.solvedPlain.isNotEmpty()) {
                        "${engineState.solvedFormatted} $sym"
                    } else {
                        ""
                    }

                    if (isWide) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            EngineCardsColumn(
                                engineState = engineState,
                                formatInput = unitConverterViewModel::formatRawInput,
                                onSelectSolveFor = unitConverterViewModel::onSelectEngineSolveFor,
                                onSelectInput = unitConverterViewModel::onSelectEngineInput,
                                onCyclePowerUnit = unitConverterViewModel::onCycleEnginePowerUnit,
                                onCycleTorqueUnit = unitConverterViewModel::onCycleEngineTorqueUnit,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                            ConverterNumericKeypad(
                                supportsNegative = false,
                                hasCopyableResult = copyText.isNotEmpty(),
                                onDigit = unitConverterViewModel::onEngineDigit,
                                onDecimal = unitConverterViewModel::onEngineDecimal,
                                onToggleSign = {},
                                onBackspace = unitConverterViewModel::onEngineBackspace,
                                onClear = unitConverterViewModel::onEngineClear,
                                onSwap = unitConverterViewModel::onEngineSwapInputs,
                                onCopy = { if (copyText.isNotEmpty()) onCopyResult(copyText) },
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
                                EngineCardsColumn(
                                    engineState = engineState,
                                    formatInput = unitConverterViewModel::formatRawInput,
                                    onSelectSolveFor = unitConverterViewModel::onSelectEngineSolveFor,
                                    onSelectInput = unitConverterViewModel::onSelectEngineInput,
                                    onCyclePowerUnit = unitConverterViewModel::onCycleEnginePowerUnit,
                                    onCycleTorqueUnit = unitConverterViewModel::onCycleEngineTorqueUnit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(0.50f),
                                )
                                ConverterNumericKeypad(
                                    supportsNegative = false,
                                    hasCopyableResult = copyText.isNotEmpty(),
                                    onDigit = unitConverterViewModel::onEngineDigit,
                                    onDecimal = unitConverterViewModel::onEngineDecimal,
                                    onToggleSign = {},
                                    onBackspace = unitConverterViewModel::onEngineBackspace,
                                    onClear = unitConverterViewModel::onEngineClear,
                                    onSwap = unitConverterViewModel::onEngineSwapInputs,
                                    onCopy = { if (copyText.isNotEmpty()) onCopyResult(copyText) },
                                    compactKeys = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(0.50f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
