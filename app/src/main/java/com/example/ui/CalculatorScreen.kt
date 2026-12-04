package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    isDarkTheme: Boolean,
    onCopyResult: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isHistoryOpen) {
        BackHandler { viewModel.onSetHistoryOpen(false) }
    }

    val copyToClipboard = onCopyResult

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
            val isExpandedTablet = maxWidth >= 840.dp
            val isLandscape = maxWidth > maxHeight && maxWidth < 840.dp
            val isCompactHeight = maxHeight < 500.dp

            when {
                isExpandedTablet -> {
                    // Canonical Tablet / Foldable Unfolded Supporting Pane Layout
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.7f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CalculatorTopBar(
                                angleMode = uiState.angleMode,
                                isScientificExpanded = true,
                                showScientificToggle = false,
                                hasHistory = uiState.history.isNotEmpty(),
                                isDarkTheme = isDarkTheme,
                                onToggleAngleMode = viewModel::onToggleAngleMode,
                                onToggleScientific = viewModel::onToggleScientific,
                                onOpenHistory = { viewModel.onSetHistoryOpen(true) },
                                onToggleTheme = { viewModel.onToggleTheme(isDarkTheme) },
                            )

                            CalculatorDisplay(
                                expression = uiState.expression,
                                lastEquation = uiState.lastEquation,
                                previewResult = uiState.previewResult,
                                error = uiState.error,
                                isResultCommitted = uiState.isResultCommitted,
                                compactHeight = false,
                                onCopyResult = copyToClipboard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(0.36f),
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(0.64f),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ScientificKeypad(
                                    isInverseMode = uiState.isInverseMode,
                                    onToggleInverse = viewModel::onToggleInverseMode,
                                    onFunction = viewModel::onFunction,
                                    onConstant = viewModel::onConstant,
                                    onPower = { viewModel.onOperator("^") },
                                    onSquare = viewModel::onSquare,
                                    onFactorial = viewModel::onFactorial,
                                    onOpenParen = viewModel::onOpenParen,
                                    onCloseParen = viewModel::onCloseParen,
                                    onToggleSign = viewModel::onToggleSign,
                                    verticalLayout = true,
                                    compactKeys = false,
                                    modifier = Modifier
                                        .weight(0.42f)
                                        .fillMaxHeight(),
                                )
                                StandardKeypad(
                                    onDigit = viewModel::onDigit,
                                    onDecimal = viewModel::onDecimal,
                                    onOperator = viewModel::onOperator,
                                    onSmartParenthesis = viewModel::onSmartParenthesis,
                                    onPercent = viewModel::onPercent,
                                    onBackspace = viewModel::onBackspace,
                                    onClear = viewModel::onClear,
                                    onEquals = viewModel::onEquals,
                                    compactKeys = false,
                                    modifier = Modifier
                                        .weight(0.58f)
                                        .fillMaxHeight(),
                                )
                            }
                        }

                        // Docked History Supporting Pane
                        Surface(
                            modifier = Modifier
                                .weight(0.85f)
                                .fillMaxHeight(),
                            shape = MaterialTheme.shapes.extraLarge,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            HistoryPanelContent(
                                history = uiState.history,
                                showCloseButton = false,
                                onClose = {},
                                onClearHistory = viewModel::onClearHistory,
                                onSelectEntry = viewModel::onUseHistoryEntry,
                            )
                        }
                    }
                }

                isLandscape -> {
                    // Compact Landscape Layout: Slim top + display, Scientific & Standard side-by-side
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.32f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.fillMaxHeight(),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                CalculatorTopBar(
                                    angleMode = uiState.angleMode,
                                    isScientificExpanded = true,
                                    showScientificToggle = false,
                                    hasHistory = uiState.history.isNotEmpty(),
                                    isDarkTheme = isDarkTheme,
                                    onToggleAngleMode = viewModel::onToggleAngleMode,
                                    onToggleScientific = viewModel::onToggleScientific,
                                    onOpenHistory = { viewModel.onSetHistoryOpen(true) },
                                    onToggleTheme = { viewModel.onToggleTheme(isDarkTheme) },
                                    modifier = Modifier.width(200.dp),
                                )
                            }
                            CalculatorDisplay(
                                expression = uiState.expression,
                                lastEquation = uiState.lastEquation,
                                previewResult = uiState.previewResult,
                                error = uiState.error,
                                isResultCommitted = uiState.isResultCommitted,
                                compactHeight = true,
                                onCopyResult = copyToClipboard,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.68f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ScientificKeypad(
                                isInverseMode = uiState.isInverseMode,
                                onToggleInverse = viewModel::onToggleInverseMode,
                                onFunction = viewModel::onFunction,
                                onConstant = viewModel::onConstant,
                                onPower = { viewModel.onOperator("^") },
                                onSquare = viewModel::onSquare,
                                onFactorial = viewModel::onFactorial,
                                onOpenParen = viewModel::onOpenParen,
                                onCloseParen = viewModel::onCloseParen,
                                onToggleSign = viewModel::onToggleSign,
                                verticalLayout = true,
                                compactKeys = true,
                                modifier = Modifier
                                    .weight(0.42f)
                                    .fillMaxHeight(),
                            )
                            StandardKeypad(
                                onDigit = viewModel::onDigit,
                                onDecimal = viewModel::onDecimal,
                                onOperator = viewModel::onOperator,
                                onSmartParenthesis = viewModel::onSmartParenthesis,
                                onPercent = viewModel::onPercent,
                                onBackspace = viewModel::onBackspace,
                                onClear = viewModel::onClear,
                                onEquals = viewModel::onEquals,
                                compactKeys = true,
                                modifier = Modifier
                                    .weight(0.58f)
                                    .fillMaxHeight(),
                            )
                        }
                    }
                }

                else -> {
                    // Compact / Medium Portrait Layout
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CalculatorTopBar(
                                angleMode = uiState.angleMode,
                                isScientificExpanded = uiState.isScientificExpanded,
                                showScientificToggle = true,
                                hasHistory = uiState.history.isNotEmpty(),
                                isDarkTheme = isDarkTheme,
                                onToggleAngleMode = viewModel::onToggleAngleMode,
                                onToggleScientific = viewModel::onToggleScientific,
                                onOpenHistory = { viewModel.onSetHistoryOpen(true) },
                                onToggleTheme = { viewModel.onToggleTheme(isDarkTheme) },
                            )

                            CalculatorDisplay(
                                expression = uiState.expression,
                                lastEquation = uiState.lastEquation,
                                previewResult = uiState.previewResult,
                                error = uiState.error,
                                isResultCommitted = uiState.isResultCommitted,
                                compactHeight = isCompactHeight,
                                onCopyResult = copyToClipboard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(if (uiState.isScientificExpanded) 0.27f else 0.35f),
                            )

                            AnimatedVisibility(
                                visible = uiState.isScientificExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut(),
                            ) {
                                ScientificKeypad(
                                    isInverseMode = uiState.isInverseMode,
                                    onToggleInverse = viewModel::onToggleInverseMode,
                                    onFunction = viewModel::onFunction,
                                    onConstant = viewModel::onConstant,
                                    onPower = { viewModel.onOperator("^") },
                                    onSquare = viewModel::onSquare,
                                    onFactorial = viewModel::onFactorial,
                                    onOpenParen = viewModel::onOpenParen,
                                    onCloseParen = viewModel::onCloseParen,
                                    onToggleSign = viewModel::onToggleSign,
                                    verticalLayout = false,
                                    compactKeys = false,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            StandardKeypad(
                                onDigit = viewModel::onDigit,
                                onDecimal = viewModel::onDecimal,
                                onOperator = viewModel::onOperator,
                                onSmartParenthesis = viewModel::onSmartParenthesis,
                                onPercent = viewModel::onPercent,
                                onBackspace = viewModel::onBackspace,
                                onClear = viewModel::onClear,
                                onEquals = viewModel::onEquals,
                                compactKeys = uiState.isScientificExpanded && isCompactHeight,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(if (uiState.isScientificExpanded) 0.50f else 0.65f),
                            )
                        }
                    }
                }
            }

            if (uiState.isHistoryOpen && !isExpandedTablet) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { viewModel.onSetHistoryOpen(false) },
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(460.dp),
                    ) {
                        HistoryPanelContent(
                            history = uiState.history,
                            showCloseButton = true,
                            onClose = { viewModel.onSetHistoryOpen(false) },
                            onClearHistory = viewModel::onClearHistory,
                            onSelectEntry = viewModel::onUseHistoryEntry,
                        )
                    }
                }
            }
        }
}
