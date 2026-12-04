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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.CurrencyCatalog
import com.example.domain.CalculatorEngine
import kotlinx.coroutines.launch

private enum class CurrencyPickerTarget { FROM, TO }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyConverterScreen(
    viewModel: CurrencyConverterViewModel,
    onCopyResult: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var pickerTarget by remember { mutableStateOf<CurrencyPickerTarget?>(null) }

    val displayInput = remember(uiState.inputText) {
        val raw = uiState.inputText
        if (raw.endsWith(".")) {
            "${CalculatorEngine.formatDisplay(raw.dropLast(1))}."
        } else if (raw.contains('.')) {
            val parts = raw.split('.')
            "${CalculatorEngine.formatDisplay(parts[0])}.${parts[1]}"
        } else {
            CalculatorEngine.formatDisplay(raw)
        }
    }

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
            // Top bar with Live Rate Status + Refresh button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.currency_converter_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    when (val state = uiState.ratesState) {
                        is CurrencyRatesState.Loading -> {
                            Text(
                                text = stringResource(R.string.currency_loading),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        is CurrencyRatesState.Success -> {
                            val statusText = buildString {
                                append(stringResource(R.string.currency_updated_at, state.updatedLabel))
                                if (uiState.unitRateLabel.isNotEmpty()) {
                                    append("  •  ${uiState.unitRateLabel}")
                                }
                            }
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("currency_rate_status"),
                            )
                        }
                        is CurrencyRatesState.Error -> {
                            Text(
                                text = stringResource(R.string.currency_error_offline),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                FilledTonalIconButton(
                    onClick = { viewModel.loadRates(forceRefresh = true) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                    modifier = Modifier.testTag("currency_refresh_button"),
                ) {
                    if (uiState.ratesState is CurrencyRatesState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh_rates),
                        )
                    }
                }
            }

            if (uiState.ratesState is CurrencyRatesState.Loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (uiState.ratesState is CurrencyRatesState.Error) {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Text(
                                text = stringResource(R.string.currency_error_offline),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.loadRates(forceRefresh = true) },
                            modifier = Modifier.testTag("currency_retry_button"),
                        ) {
                            Text(text = stringResource(R.string.currency_retry))
                        }
                    }
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    CurrencyCardsColumn(
                        uiState = uiState,
                        displayInput = displayInput,
                        onPickFrom = { pickerTarget = CurrencyPickerTarget.FROM },
                        onPickTo = { pickerTarget = CurrencyPickerTarget.TO },
                        onSwap = viewModel::onSwapCurrencies,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    ConverterNumericKeypad(
                        supportsNegative = false,
                        hasCopyableResult = uiState.convertedPlain.isNotEmpty(),
                        onDigit = viewModel::onDigit,
                        onDecimal = viewModel::onDecimal,
                        onToggleSign = {},
                        onBackspace = viewModel::onBackspace,
                        onClear = viewModel::onClear,
                        onSwap = viewModel::onSwapCurrencies,
                        onCopy = { onCopyResult("${uiState.convertedFormatted} ${uiState.toCode}") },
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
                        CurrencyCardsColumn(
                            uiState = uiState,
                            displayInput = displayInput,
                            onPickFrom = { pickerTarget = CurrencyPickerTarget.FROM },
                            onPickTo = { pickerTarget = CurrencyPickerTarget.TO },
                            onSwap = viewModel::onSwapCurrencies,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.45f),
                        )

                        ConverterNumericKeypad(
                            supportsNegative = false,
                            hasCopyableResult = uiState.convertedPlain.isNotEmpty(),
                            onDigit = viewModel::onDigit,
                            onDecimal = viewModel::onDecimal,
                            onToggleSign = {},
                            onBackspace = viewModel::onBackspace,
                            onClear = viewModel::onClear,
                            onSwap = viewModel::onSwapCurrencies,
                            onCopy = { onCopyResult("${uiState.convertedFormatted} ${uiState.toCode}") },
                            compactKeys = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.55f),
                        )
                    }
                }
            }
        }
    }

    pickerTarget?.let { target ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val selectedCode = if (target == CurrencyPickerTarget.FROM) uiState.fromCode else uiState.toCode
        var searchQuery by remember { mutableStateOf("") }

        val filteredCodes = remember(searchQuery, uiState.availableCodes) {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) {
                uiState.availableCodes
            } else {
                uiState.availableCodes.filter { code ->
                    val info = CurrencyCatalog.infoFor(code)
                    info.code.lowercase().contains(q) || info.name.lowercase().contains(q)
                }
            }
        }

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
                    text = stringResource(R.string.currency_select_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.currency_search_hint)) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
                    },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("currency_search_input"),
                )
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (filteredCodes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.currency_no_matches),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(380.dp),
                        contentPadding = PaddingValues(vertical = 8.dp),
                    ) {
                        items(filteredCodes, key = { it }) { code ->
                            val info = CurrencyCatalog.infoFor(code)
                            val isSelected = code == selectedCode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (target == CurrencyPickerTarget.FROM) {
                                            viewModel.onSelectFromCurrency(code)
                                        } else {
                                            viewModel.onSelectToCurrency(code)
                                        }
                                        pickerTarget = null
                                    }
                                    .padding(horizontal = 8.dp, vertical = 12.dp)
                                    .testTag("currency_option_$code"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = info.flag,
                                        fontSize = 22.sp,
                                    )
                                    Column {
                                        Text(
                                            text = info.code,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        if (info.name != info.code) {
                                            Text(
                                                text = info.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = info.symbol,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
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
    }
}

@Composable
private fun CurrencyCardsColumn(
    uiState: CurrencyConverterUiState,
    displayInput: String,
    onPickFrom: () -> Unit,
    onPickTo: () -> Unit,
    onSwap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val toDisplay = when (uiState.ratesState) {
        is CurrencyRatesState.Loading -> if (uiState.convertedFormatted.isEmpty()) "…" else uiState.convertedFormatted
        is CurrencyRatesState.Error -> "—"
        is CurrencyRatesState.Success -> uiState.convertedFormatted.ifEmpty { "0" }
    }

    Box(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CurrencyValueCard(
                label = stringResource(R.string.label_from),
                currencyCode = uiState.fromCode,
                valueText = displayInput,
                isPrimaryOutput = false,
                onSelectCurrency = onPickFrom,
                testTag = "currency_from_card",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            CurrencyValueCard(
                label = stringResource(R.string.label_to),
                currencyCode = uiState.toCode,
                valueText = toDisplay,
                isPrimaryOutput = true,
                onSelectCurrency = onPickTo,
                testTag = "currency_to_card",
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
                .testTag("currency_swap_button"),
        ) {
            Icon(
                imageVector = Icons.Outlined.SwapVert,
                contentDescription = stringResource(R.string.cd_swap_currencies),
            )
        }
    }
}

@Composable
private fun CurrencyValueCard(
    label: String,
    currencyCode: String,
    valueText: String,
    isPrimaryOutput: Boolean,
    onSelectCurrency: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val info = remember(currencyCode) { CurrencyCatalog.infoFor(currencyCode) }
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
                    onClick = onSelectCurrency,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.testTag("${testTag}_selector"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(text = info.flag, fontSize = 16.sp)
                        Text(
                            text = info.code,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.cd_select_unit),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Text(
                    text = if (info.name != info.code) info.name else label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scroll),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.End,
            ) {
                Text(
                    text = info.symbol,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp, end = 6.dp),
                )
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
            }
        }
    }
}
