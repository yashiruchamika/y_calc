package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun ConverterNumericKeypad(
    supportsNegative: Boolean,
    hasCopyableResult: Boolean,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSwap: () -> Unit,
    onCopy: () -> Unit,
    compactKeys: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val gap = if (compactKeys) 8.dp else 10.dp
    val corner = if (compactKeys) 22.dp else 32.dp
    val numSize = if (compactKeys) 20 else 24

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        // Row 1: 7, 8, 9, Backspace
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            CalculatorKey(
                label = "7",
                role = KeyRole.NUMBER,
                testTag = "conv_key_7",
                onClick = { onDigit("7") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "8",
                role = KeyRole.NUMBER,
                testTag = "conv_key_8",
                onClick = { onDigit("8") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "9",
                role = KeyRole.NUMBER,
                testTag = "conv_key_9",
                onClick = { onDigit("9") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "⌫",
                role = KeyRole.UTILITY,
                testTag = "conv_key_backspace",
                icon = Icons.AutoMirrored.Outlined.Backspace,
                contentDescription = stringResource(R.string.cd_backspace),
                onClick = onBackspace,
                cornerRadius = corner,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }

        // Row 2: 4, 5, 6, AC
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            CalculatorKey(
                label = "4",
                role = KeyRole.NUMBER,
                testTag = "conv_key_4",
                onClick = { onDigit("4") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "5",
                role = KeyRole.NUMBER,
                testTag = "conv_key_5",
                onClick = { onDigit("5") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "6",
                role = KeyRole.NUMBER,
                testTag = "conv_key_6",
                onClick = { onDigit("6") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "AC",
                role = KeyRole.CLEAR,
                testTag = "conv_key_ac",
                onClick = onClear,
                cornerRadius = corner,
                fontSizeSp = if (compactKeys) 16 else 18,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }

        // Row 3: 1, 2, 3, Swap
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            CalculatorKey(
                label = "1",
                role = KeyRole.NUMBER,
                testTag = "conv_key_1",
                onClick = { onDigit("1") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "2",
                role = KeyRole.NUMBER,
                testTag = "conv_key_2",
                onClick = { onDigit("2") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "3",
                role = KeyRole.NUMBER,
                testTag = "conv_key_3",
                onClick = { onDigit("3") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "⇄",
                role = KeyRole.OPERATOR,
                testTag = "conv_key_swap",
                icon = Icons.Outlined.SwapVert,
                contentDescription = stringResource(R.string.cd_swap_units),
                onClick = onSwap,
                cornerRadius = corner,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }

        // Row 4: (+/- or 00), 0, ., Copy
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            if (supportsNegative) {
                CalculatorKey(
                    label = "±",
                    role = KeyRole.UTILITY,
                    testTag = "conv_key_sign",
                    onClick = onToggleSign,
                    cornerRadius = corner,
                    fontSizeSp = numSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            } else {
                CalculatorKey(
                    label = "00",
                    role = KeyRole.NUMBER,
                    testTag = "conv_key_00",
                    onClick = { onDigit("00") },
                    cornerRadius = corner,
                    fontSizeSp = numSize - 2,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
            CalculatorKey(
                label = "0",
                role = KeyRole.NUMBER,
                testTag = "conv_key_0",
                onClick = { onDigit("0") },
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = ".",
                role = KeyRole.NUMBER,
                testTag = "conv_key_decimal",
                onClick = onDecimal,
                cornerRadius = corner,
                fontSizeSp = numSize,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            CalculatorKey(
                label = "Copy",
                role = if (hasCopyableResult) KeyRole.EQUALS else KeyRole.UTILITY,
                testTag = "conv_key_copy",
                icon = Icons.Outlined.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_result),
                onClick = { if (hasCopyableResult) onCopy() },
                cornerRadius = corner,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}
