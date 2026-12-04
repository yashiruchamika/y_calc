package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AngleMode
import com.example.domain.CalculatorEngine
import com.example.domain.EvalError

enum class KeyRole {
    NUMBER,
    OPERATOR,
    UTILITY,
    CLEAR,
    EQUALS,
    SCIENTIFIC,
    SCIENTIFIC_ACTIVE,
}

@Composable
fun CalculatorTopBar(
    angleMode: AngleMode,
    isScientificExpanded: Boolean,
    showScientificToggle: Boolean,
    hasHistory: Boolean,
    isDarkTheme: Boolean,
    onToggleAngleMode: () -> Unit,
    onToggleScientific: () -> Unit,
    onOpenHistory: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = angleMode == AngleMode.RAD,
                onClick = onToggleAngleMode,
                label = {
                    Text(
                        text = if (angleMode == AngleMode.DEG) {
                            stringResource(R.string.label_deg)
                        } else {
                            stringResource(R.string.label_rad)
                        },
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
                modifier = Modifier.testTag("angle_mode_toggle"),
            )

            if (showScientificToggle) {
                FilterChip(
                    selected = isScientificExpanded,
                    onClick = onToggleScientific,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Functions,
                            contentDescription = stringResource(R.string.cd_toggle_scientific),
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.label_sci),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ),
                    border = null,
                    shape = CircleShape,
                    modifier = Modifier.testTag("scientific_toggle"),
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilledTonalIconButton(
                onClick = onToggleTheme,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("theme_toggle_button"),
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = stringResource(R.string.cd_theme_toggle),
                )
            }

            FilledTonalIconButton(
                onClick = onOpenHistory,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("history_button"),
            ) {
                BadgedBox(
                    badge = {
                        if (hasHistory) {
                            Badge(containerColor = MaterialTheme.colorScheme.primary)
                        }
                    },
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = stringResource(R.string.cd_history),
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorDisplay(
    expression: String,
    lastEquation: String,
    previewResult: String,
    error: EvalError?,
    isResultCommitted: Boolean,
    compactHeight: Boolean,
    onCopyResult: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val exprScroll = rememberScrollState()
    LaunchedEffect(expression) {
        exprScroll.scrollTo(exprScroll.maxValue)
    }

    val displayText = when {
        expression.isEmpty() -> "0"
        isResultCommitted -> {
            // If expression is a plain number just committed, display with nice comma grouping
            if (expression.matches(Regex("-?\\d+(\\.\\d+)?"))) {
                CalculatorEngine.formatDisplay(expression)
            } else {
                expression
            }
        }
        else -> expression
    }

    val mainFontSize = when {
        compactHeight && displayText.length > 14 -> 26.sp
        compactHeight && displayText.length > 9 -> 32.sp
        compactHeight -> 38.sp
        displayText.length > 16 -> 30.sp
        displayText.length > 11 -> 38.sp
        displayText.length > 8 -> 46.sp
        else -> 56.sp
    }

    val copyableValue = when {
        previewResult.isNotEmpty() -> previewResult
        expression.isNotEmpty() && isResultCommitted -> displayText
        expression.isNotEmpty() -> expression
        else -> null
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = if (compactHeight) 10.dp else 18.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End,
        ) {
            if (lastEquation.isNotEmpty()) {
                Text(
                    text = lastEquation,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("display_last_equation"),
                    textAlign = TextAlign.End,
                )
                Spacer(modifier = Modifier.height(if (compactHeight) 2.dp else 6.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(exprScroll),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = displayText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = mainFontSize,
                            lineHeight = mainFontSize * 1.12f,
                        ),
                        color = if (expression.isEmpty()) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        } else if (isResultCommitted) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.testTag("display_expression"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compactHeight) 2.dp else 8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (compactHeight) 24.dp else 32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AnimatedVisibility(
                    visible = copyableValue != null && error == null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    IconButton(
                        onClick = { copyableValue?.let(onCopyResult) },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("copy_result_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_result),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    when {
                        error != null -> {
                            val errText = when (error) {
                                EvalError.DIVIDE_BY_ZERO -> stringResource(R.string.error_divide_by_zero)
                                EvalError.SYNTAX -> stringResource(R.string.error_syntax)
                                EvalError.DOMAIN -> stringResource(R.string.error_domain)
                                EvalError.OVERFLOW -> stringResource(R.string.error_overflow)
                            }
                            Text(
                                text = errText,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("display_error"),
                            )
                        }
                        previewResult.isNotEmpty() -> {
                            Text(
                                text = "= $previewResult",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("display_preview"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorKey(
    label: String,
    role: KeyRole,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentDescription: String? = null,
    cornerRadius: Dp = 20.dp,
    fontSizeSp: Int? = null,
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "keyScale",
    )

    val containerColor = when (role) {
        KeyRole.NUMBER -> MaterialTheme.colorScheme.surfaceContainerLow
        KeyRole.OPERATOR -> MaterialTheme.colorScheme.secondaryContainer
        KeyRole.UTILITY -> MaterialTheme.colorScheme.surfaceContainerHighest
        KeyRole.CLEAR -> MaterialTheme.colorScheme.tertiaryContainer
        KeyRole.EQUALS -> MaterialTheme.colorScheme.primary
        KeyRole.SCIENTIFIC -> MaterialTheme.colorScheme.surfaceContainerHigh
        KeyRole.SCIENTIFIC_ACTIVE -> MaterialTheme.colorScheme.tertiary
    }

    val contentColor = when (role) {
        KeyRole.NUMBER -> MaterialTheme.colorScheme.onSurface
        KeyRole.OPERATOR -> MaterialTheme.colorScheme.onSecondaryContainer
        KeyRole.UTILITY -> MaterialTheme.colorScheme.onSurfaceVariant
        KeyRole.CLEAR -> MaterialTheme.colorScheme.onTertiaryContainer
        KeyRole.EQUALS -> MaterialTheme.colorScheme.onPrimary
        KeyRole.SCIENTIFIC -> MaterialTheme.colorScheme.onSurfaceVariant
        KeyRole.SCIENTIFIC_ACTIVE -> MaterialTheme.colorScheme.onTertiary
    }

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription ?: label,
                tint = contentColor,
                modifier = Modifier.size(22.dp),
            )
        } else {
            val resolvedFontSize = fontSizeSp?.sp ?: when (role) {
                KeyRole.SCIENTIFIC, KeyRole.SCIENTIFIC_ACTIVE -> 15.sp
                KeyRole.OPERATOR, KeyRole.EQUALS -> 26.sp
                KeyRole.CLEAR, KeyRole.UTILITY -> 20.sp
                KeyRole.NUMBER -> 24.sp
            }
            Text(
                text = label,
                fontFamily = MaterialTheme.typography.titleLarge.fontFamily,
                fontWeight = when (role) {
                    KeyRole.EQUALS, KeyRole.OPERATOR -> FontWeight.SemiBold
                    else -> FontWeight.Medium
                },
                fontSize = resolvedFontSize,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
fun StandardKeypad(
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onSmartParenthesis: () -> Unit,
    onPercent: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    compactKeys: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val gap = if (compactKeys) 8.dp else 12.dp
    val corner = if (compactKeys) 24.dp else 36.dp
    val numSize = if (compactKeys) 20 else 26
    val opSize = if (compactKeys) 22 else 28

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        // Row 1: AC, (), %, ÷
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            CalculatorKey(
                label = "AC",
                role = KeyRole.CLEAR,
                testTag = "key_ac",
                onClick = onClear,
                cornerRadius = corner,
                fontSizeSp = if (compactKeys) 16 else 20,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            CalculatorKey(
                label = "( )",
                role = KeyRole.UTILITY,
                testTag = "key_parens",
                onClick = onSmartParenthesis,
                cornerRadius = corner,
                fontSizeSp = if (compactKeys) 16 else 20,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            CalculatorKey(
                label = "%",
                role = KeyRole.UTILITY,
                testTag = "key_percent",
                onClick = onPercent,
                cornerRadius = corner,
                fontSizeSp = if (compactKeys) 18 else 22,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            CalculatorKey(
                label = "÷",
                role = KeyRole.OPERATOR,
                testTag = "key_divide",
                onClick = { onOperator("÷") },
                cornerRadius = corner,
                fontSizeSp = opSize,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }

        // Row 2: 7, 8, 9, ×
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            CalculatorKey(
                label = "7",
                role = KeyRole.NUMBER,
                testTag = "key_7",
                onClick = { onDigit("7") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "8",
                role = KeyRole.NUMBER,
                testTag = "key_8",
                onClick = { onDigit("8") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "9",
                role = KeyRole.NUMBER,
                testTag = "key_9",
                onClick = { onDigit("9") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "×",
                role = KeyRole.OPERATOR,
                testTag = "key_multiply",
                onClick = { onOperator("×") },
                cornerRadius = corner,
                fontSizeSp = opSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }

        // Row 3: 4, 5, 6, −
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            CalculatorKey(
                label = "4",
                role = KeyRole.NUMBER,
                testTag = "key_4",
                onClick = { onDigit("4") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "5",
                role = KeyRole.NUMBER,
                testTag = "key_5",
                onClick = { onDigit("5") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "6",
                role = KeyRole.NUMBER,
                testTag = "key_6",
                onClick = { onDigit("6") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "−",
                role = KeyRole.OPERATOR,
                testTag = "key_minus",
                onClick = { onOperator("−") },
                cornerRadius = corner,
                fontSizeSp = opSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }

        // Row 4: 1, 2, 3, +
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            CalculatorKey(
                label = "1",
                role = KeyRole.NUMBER,
                testTag = "key_1",
                onClick = { onDigit("1") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "2",
                role = KeyRole.NUMBER,
                testTag = "key_2",
                onClick = { onDigit("2") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "3",
                role = KeyRole.NUMBER,
                testTag = "key_3",
                onClick = { onDigit("3") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "+",
                role = KeyRole.OPERATOR,
                testTag = "key_plus",
                onClick = { onOperator("+") },
                cornerRadius = corner,
                fontSizeSp = opSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }

        // Row 5: 0, ., ⌫, =
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            CalculatorKey(
                label = "0",
                role = KeyRole.NUMBER,
                testTag = "key_0",
                onClick = { onDigit("0") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = ".",
                role = KeyRole.NUMBER,
                testTag = "key_decimal",
                onClick = onDecimal,
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "⌫",
                role = KeyRole.UTILITY,
                testTag = "key_backspace",
                icon = Icons.AutoMirrored.Outlined.Backspace,
                contentDescription = stringResource(R.string.cd_backspace),
                onClick = onBackspace,
                cornerRadius = corner,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "=",
                role = KeyRole.EQUALS,
                testTag = "key_equals",
                onClick = onEquals,
                cornerRadius = corner,
                fontSizeSp = opSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
fun ScientificKeypad(
    isInverseMode: Boolean,
    onToggleInverse: () -> Unit,
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onPower: () -> Unit,
    onSquare: () -> Unit,
    onFactorial: () -> Unit,
    onOpenParen: () -> Unit,
    onCloseParen: () -> Unit,
    onToggleSign: () -> Unit,
    verticalLayout: Boolean = false,
    compactKeys: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val gap = if (compactKeys) 6.dp else 8.dp
    val corner = 14.dp
    val fontSize = if (compactKeys) 13 else 14

    if (verticalLayout) {
        // 3 columns x 5 rows for side-by-side layout on Landscape / Tablet
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(gap)) {
                CalculatorKey(
                    label = stringResource(R.string.label_inv),
                    role = if (isInverseMode) KeyRole.SCIENTIFIC_ACTIVE else KeyRole.SCIENTIFIC,
                    testTag = "key_inv",
                    onClick = onToggleInverse,
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = if (isInverseMode) "sin⁻¹" else "sin",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_sin",
                    onClick = { onFunction(if (isInverseMode) "sin⁻¹(" else "sin(") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = if (isInverseMode) "cos⁻¹" else "cos",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_cos",
                    onClick = { onFunction(if (isInverseMode) "cos⁻¹(" else "cos(") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(gap)) {
                CalculatorKey(
                    label = if (isInverseMode) "tan⁻¹" else "tan",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_tan",
                    onClick = { onFunction(if (isInverseMode) "tan⁻¹(" else "tan(") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = if (isInverseMode) "eˣ" else "ln",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_ln",
                    onClick = { onFunction(if (isInverseMode) "exp(" else "ln(") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = if (isInverseMode) "10ˣ" else "log",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_log",
                    onClick = { onFunction(if (isInverseMode) "10^" else "log(") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(gap)) {
                CalculatorKey(
                    label = if (isInverseMode) "x²" else "√",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_sqrt",
                    onClick = { if (isInverseMode) onSquare() else onFunction("√(") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = "xʸ",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_power",
                    onClick = onPower,
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = "x!",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_factorial",
                    onClick = onFactorial,
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(gap)) {
                CalculatorKey(
                    label = "π",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_pi",
                    onClick = { onConstant("π") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize + 1,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = "e",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_e",
                    onClick = { onConstant("e") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize + 1,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = "±",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_sign",
                    onClick = onToggleSign,
                    cornerRadius = corner,
                    fontSizeSp = fontSize + 1,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(gap)) {
                CalculatorKey(
                    label = "(",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_open_paren",
                    onClick = onOpenParen,
                    cornerRadius = corner,
                    fontSizeSp = fontSize + 1,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = ")",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_close_paren",
                    onClick = onCloseParen,
                    cornerRadius = corner,
                    fontSizeSp = fontSize + 1,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = "1/x",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_reciprocal",
                    onClick = { onFunction("1÷") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
    } else {
        // 5 columns x 3 rows for Portrait expandable drawer
        val rowHeight = 48.dp
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(rowHeight),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                CalculatorKey(
                    label = stringResource(R.string.label_inv),
                    role = if (isInverseMode) KeyRole.SCIENTIFIC_ACTIVE else KeyRole.SCIENTIFIC,
                    testTag = "key_inv",
                    onClick = onToggleInverse,
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = if (isInverseMode) "sin⁻¹" else "sin",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_sin",
                    onClick = { onFunction(if (isInverseMode) "sin⁻¹(" else "sin(") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = if (isInverseMode) "cos⁻¹" else "cos",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_cos",
                    onClick = { onFunction(if (isInverseMode) "cos⁻¹(" else "cos(") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = if (isInverseMode) "tan⁻¹" else "tan",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_tan",
                    onClick = { onFunction(if (isInverseMode) "tan⁻¹(" else "tan(") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = "±",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_sign",
                    onClick = onToggleSign,
                    cornerRadius = corner,
                    fontSizeSp = fontSize + 2,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(rowHeight),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                CalculatorKey(
                    label = if (isInverseMode) "x²" else "√",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_sqrt",
                    onClick = { if (isInverseMode) onSquare() else onFunction("√(") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = if (isInverseMode) "eˣ" else "ln",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_ln",
                    onClick = { onFunction(if (isInverseMode) "exp(" else "ln(") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = if (isInverseMode) "10ˣ" else "log",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_log",
                    onClick = { onFunction(if (isInverseMode) "10^" else "log(") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = "xʸ",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_power",
                    onClick = onPower,
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = "x!",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_factorial",
                    onClick = onFactorial,
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(rowHeight),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                CalculatorKey(
                    label = "π",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_pi",
                    onClick = { onConstant("π") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize + 1,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = "e",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_e",
                    onClick = { onConstant("e") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize + 1,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = "(",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_open_paren",
                    onClick = onOpenParen,
                    cornerRadius = corner,
                    fontSizeSp = fontSize + 1,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = ")",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_close_paren",
                    onClick = onCloseParen,
                    cornerRadius = corner,
                    fontSizeSp = fontSize + 1,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorKey(
                    label = "1/x",
                    role = KeyRole.SCIENTIFIC,
                    testTag = "key_reciprocal",
                    onClick = { onFunction("1÷") },
                    cornerRadius = corner,
                    fontSizeSp = fontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
fun HistoryPanelContent(
    history: List<HistoryEntry>,
    showCloseButton: Boolean,
    onClose: () -> Unit,
    onClearHistory: () -> Unit,
    onSelectEntry: (HistoryEntry, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.history_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (history.isNotEmpty()) {
                    TextButton(
                        onClick = onClearHistory,
                        modifier = Modifier.testTag("clear_history_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_clear_history),
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = stringResource(R.string.action_clear))
                    }
                }
                if (showCloseButton) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_history_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_close_history),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(56.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.history_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.history_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(history, key = { it.id }) { entry ->
                    Card(
                        onClick = { onSelectEntry(entry, false) },
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_item_${entry.id}"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = entry.expression,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .clickable { onSelectEntry(entry, true) }
                                    .padding(vertical = 2.dp),
                            )
                            Text(
                                text = "= ${entry.formattedResult}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
