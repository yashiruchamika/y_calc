package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.EngineLayout
import com.example.domain.FiringOrderEngine
import com.example.domain.FiringOrderResult
import com.example.domain.StrokeCycle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun FiringOrderScreen(
    viewModel: FiringOrderViewModel,
    onCopyResult: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val result = uiState.result
    val activeStep = result.steps.getOrNull(uiState.activeStepIndex)
    val orderSequenceText = result.selectedVariant.order.joinToString(" - ")

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
    ) {
        val isWide = maxWidth >= 720.dp || maxWidth > maxHeight

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FiringControlsPanel(
                        uiState = uiState,
                        onSelectLayout = viewModel::onSelectLayout,
                        onSelectCylinderCount = viewModel::onSelectCylinderCount,
                        onSelectStrokeCycle = viewModel::onSelectStrokeCycle,
                        onSelectVariant = viewModel::onSelectVariant,
                    )
                    FiringReadoutCard(
                        result = result,
                        orderSequenceText = orderSequenceText,
                        onCopy = { onCopyResult(orderSequenceText) },
                    )
                }

                FiringVisualizerCard(
                    result = result,
                    activeStepIndex = uiState.activeStepIndex,
                    activeCylinder = activeStep?.cylinderNumber,
                    activeAngleText = activeStep?.let { FiringOrderEngine.formatAngle(it.crankAngleDegrees) } ?: "0°",
                    isPlaying = uiState.isPlaying,
                    onTogglePlay = viewModel::onTogglePlay,
                    onStepNext = viewModel::onStepNext,
                    onSelectStep = viewModel::onSelectStep,
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight(),
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FiringControlsPanel(
                        uiState = uiState,
                        onSelectLayout = viewModel::onSelectLayout,
                        onSelectCylinderCount = viewModel::onSelectCylinderCount,
                        onSelectStrokeCycle = viewModel::onSelectStrokeCycle,
                        onSelectVariant = viewModel::onSelectVariant,
                    )
                    FiringReadoutCard(
                        result = result,
                        orderSequenceText = orderSequenceText,
                        onCopy = { onCopyResult(orderSequenceText) },
                    )
                    FiringVisualizerCard(
                        result = result,
                        activeStepIndex = uiState.activeStepIndex,
                        activeCylinder = activeStep?.cylinderNumber,
                        activeAngleText = activeStep?.let { FiringOrderEngine.formatAngle(it.crankAngleDegrees) } ?: "0°",
                        isPlaying = uiState.isPlaying,
                        onTogglePlay = viewModel::onTogglePlay,
                        onStepNext = viewModel::onStepNext,
                        onSelectStep = viewModel::onSelectStep,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FiringControlsPanel(
    uiState: FiringOrderUiState,
    onSelectLayout: (EngineLayout) -> Unit,
    onSelectCylinderCount: (Int) -> Unit,
    onSelectStrokeCycle: (StrokeCycle) -> Unit,
    onSelectVariant: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Layout selector
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(EngineLayout.entries) { layout ->
                val selected = layout == uiState.layout
                FilterChip(
                    selected = selected,
                    onClick = { onSelectLayout(layout) },
                    label = {
                        Text(
                            text = layout.displayName,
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
                    modifier = Modifier.testTag("firing_layout_${layout.name}"),
                )
            }
        }

        // Cylinder count chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.firing_cylinders_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp),
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(uiState.layout.supportedCylinders) { count ->
                    val selected = count == uiState.cylinderCount
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCylinderCount(count) },
                        label = {
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                        border = null,
                        shape = CircleShape,
                        modifier = Modifier.testTag("firing_cyl_$count"),
                    )
                }
            }
        }

        // Stroke cycle segmented selector
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth(),
        ) {
            StrokeCycle.entries.forEachIndexed { index, cycle ->
                val label = if (cycle == StrokeCycle.FOUR_STROKE) {
                    stringResource(R.string.firing_cycle_4stroke)
                } else {
                    stringResource(R.string.firing_cycle_2stroke)
                }
                SegmentedButton(
                    selected = uiState.strokeCycle == cycle,
                    onClick = { onSelectStrokeCycle(cycle) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = StrokeCycle.entries.size,
                    ),
                    modifier = Modifier.testTag("firing_cycle_${cycle.name}"),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Variants (if multiple crank/firing variants exist)
        if (uiState.result.variants.size > 1) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(uiState.result.variants, key = { it.id }) { variant ->
                    val selected = variant.id == uiState.result.selectedVariant.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectVariant(variant.id) },
                        label = {
                            Text(
                                text = variant.name,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        ),
                        border = null,
                        shape = CircleShape,
                        modifier = Modifier.testTag("firing_variant_${variant.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun FiringReadoutCard(
    result: FiringOrderResult,
    orderSequenceText: String,
    onCopy: () -> Unit,
) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("firing_readout_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = result.engineCode,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    Text(
                        text = "${result.layout.displayName} • ${result.cylinderCount} Cyl",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                IconButton(
                    onClick = onCopy,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("firing_copy_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_result),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text = orderSequenceText,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("firing_order_text"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.firing_interval_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = result.firingIntervalSummary,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("firing_interval_text"),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.firing_crank_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = result.selectedVariant.crankDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun FiringVisualizerCard(
    result: FiringOrderResult,
    activeStepIndex: Int,
    activeCylinder: Int?,
    activeAngleText: String,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onStepNext: () -> Unit,
    onSelectStep: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stepIndexByCylinder = result.steps.associate { it.cylinderNumber to it.stepIndex }

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        modifier = modifier.testTag("firing_visualizer_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = if (activeCylinder != null) {
                            stringResource(R.string.firing_active_cyl, activeCylinder, activeAngleText)
                        } else {
                            result.engineCode
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilledTonalButton(
                        onClick = onTogglePlay,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("firing_play_pause"),
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(if (isPlaying) R.string.firing_pause else R.string.firing_play),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onStepNext,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        ),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("firing_step_next"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = stringResource(R.string.firing_step),
                        )
                    }
                }
            }

            // Cylinder schematic
            when (result.layout) {
                EngineLayout.INLINE -> InlineCylinderSchematic(
                    cylinders = result.leftBankCylinders,
                    activeCylinder = activeCylinder,
                    stepIndexByCylinder = stepIndexByCylinder,
                    onSelectStep = onSelectStep,
                )

                EngineLayout.RADIAL -> RadialCylinderSchematic(
                    cylinders = result.leftBankCylinders,
                    activeCylinder = activeCylinder,
                    stepIndexByCylinder = stepIndexByCylinder,
                    onSelectStep = onSelectStep,
                )

                EngineLayout.V_TYPE,
                EngineLayout.BOXER,
                EngineLayout.W_TYPE -> BankedCylinderSchematic(
                    leftBank = result.leftBankCylinders,
                    rightBank = result.rightBankCylinders,
                    activeCylinder = activeCylinder,
                    stepIndexByCylinder = stepIndexByCylinder,
                    onSelectStep = onSelectStep,
                )
            }

            // Firing timeline pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                itemsIndexed(result.steps) { index, step ->
                    val isActive = index == activeStepIndex
                    val bg by animateColorAsState(
                        targetValue = if (isActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        label = "stepPillBg",
                    )
                    val fg by animateColorAsState(
                        targetValue = if (isActive) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        label = "stepPillFg",
                    )
                    Surface(
                        onClick = { onSelectStep(index) },
                        shape = MaterialTheme.shapes.medium,
                        color = bg,
                        modifier = Modifier.testTag("firing_step_pill_$index"),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "#${index + 1} C${step.cylinderNumber}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = fg,
                            )
                            Text(
                                text = FiringOrderEngine.formatAngle(step.crankAngleDegrees),
                                style = MaterialTheme.typography.labelSmall,
                                color = fg.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineCylinderSchematic(
    cylinders: List<Int>,
    activeCylinder: Int?,
    stepIndexByCylinder: Map<Int, Int>,
    onSelectStep: (Int) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.firing_inline_bank),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(cylinders) { cyl ->
                CylinderNode(
                    cylinderNumber = cyl,
                    isFiring = cyl == activeCylinder,
                    size = 48.dp,
                    onClick = { stepIndexByCylinder[cyl]?.let(onSelectStep) },
                )
            }
        }
    }
}

@Composable
private fun BankedCylinderSchematic(
    leftBank: List<Int>,
    rightBank: List<Int>,
    activeCylinder: Int?,
    stepIndexByCylinder: Map<Int, Int>,
    onSelectStep: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.firing_bank_left),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            leftBank.forEach { cyl ->
                CylinderNode(
                    cylinderNumber = cyl,
                    isFiring = cyl == activeCylinder,
                    size = if (leftBank.size > 4) 44.dp else 48.dp,
                    onClick = { stepIndexByCylinder[cyl]?.let(onSelectStep) },
                )
            }
        }

        Box(
            modifier = Modifier
                .width(6.dp)
                .height((maxOf(leftBank.size, rightBank.size) * 50).coerceAtLeast(80).dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        )

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.firing_bank_right),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            rightBank.forEach { cyl ->
                CylinderNode(
                    cylinderNumber = cyl,
                    isFiring = cyl == activeCylinder,
                    size = if (rightBank.size > 4) 44.dp else 48.dp,
                    onClick = { stepIndexByCylinder[cyl]?.let(onSelectStep) },
                )
            }
        }
    }
}

@Composable
private fun RadialCylinderSchematic(
    cylinders: List<Int>,
    activeCylinder: Int?,
    stepIndexByCylinder: Map<Int, Int>,
    onSelectStep: (Int) -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        contentAlignment = Alignment.Center,
    ) {
        val nodeSize = 46.dp
        val diameter = min(maxWidth.value, maxHeight.value)
        val radiusDp = ((diameter / 2f) - 30f).coerceAtLeast(56f)

        // Central crank hub
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "R${cylinders.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        cylinders.forEachIndexed { index, cyl ->
            val angleRad = (-PI / 2.0) + (2.0 * PI * index / cylinders.size.coerceAtLeast(1))
            val xOffset = (radiusDp * cos(angleRad)).dp
            val yOffset = (radiusDp * sin(angleRad)).dp
            CylinderNode(
                cylinderNumber = cyl,
                isFiring = cyl == activeCylinder,
                size = nodeSize,
                onClick = { stepIndexByCylinder[cyl]?.let(onSelectStep) },
                modifier = Modifier.offset(x = xOffset, y = yOffset),
            )
        }
    }
}

@Composable
private fun CylinderNode(
    cylinderNumber: Int,
    isFiring: Boolean,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (isFiring) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        label = "cylBg",
    )
    val fg by animateColorAsState(
        targetValue = if (isFiring) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        label = "cylFg",
    )
    val scale by animateFloatAsState(
        targetValue = if (isFiring) 1.08f else 1f,
        label = "cylScale",
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .testTag("firing_node_$cylinderNumber"),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = cylinderNumber.toString(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = if (isFiring) FontWeight.Bold else FontWeight.Medium,
            ),
            color = fg,
        )
    }
}
