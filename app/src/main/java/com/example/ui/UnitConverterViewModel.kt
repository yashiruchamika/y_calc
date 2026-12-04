package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.domain.CalculatorEngine
import com.example.domain.MeasureUnit
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class UnitConverterUiState(
    val category: UnitCategory = UnitCategory.LENGTH,
    val fromUnit: MeasureUnit = UnitConverterEngine.defaultPair(UnitCategory.LENGTH).first,
    val toUnit: MeasureUnit = UnitConverterEngine.defaultPair(UnitCategory.LENGTH).second,
    val inputText: String = "1",
    val isDefaultSeed: Boolean = true,
    val outputFormatted: String = "",
    val outputPlain: String = "",
) {
    val availableUnits: List<MeasureUnit>
        get() = UnitConverterEngine.unitsFor(category)
}

class UnitConverterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(recalculate(UnitConverterUiState()))
    val uiState: StateFlow<UnitConverterUiState> = _uiState.asStateFlow()

    fun onSelectCategory(category: UnitCategory) {
        _uiState.update { state ->
            val (from, to) = UnitConverterEngine.defaultPair(category)
            val cleanedInput = if (!category.supportsNegative && state.inputText.startsWith("-")) {
                state.inputText.removePrefix("-").ifEmpty { "0" }
            } else {
                state.inputText
            }
            recalculate(
                state.copy(
                    category = category,
                    fromUnit = from,
                    toUnit = to,
                    inputText = cleanedInput,
                )
            )
        }
    }

    fun onSelectFromUnit(unit: MeasureUnit) {
        _uiState.update { state ->
            if (unit.id == state.toUnit.id) {
                recalculate(state.copy(fromUnit = unit, toUnit = state.fromUnit))
            } else {
                recalculate(state.copy(fromUnit = unit))
            }
        }
    }

    fun onSelectToUnit(unit: MeasureUnit) {
        _uiState.update { state ->
            if (unit.id == state.fromUnit.id) {
                recalculate(state.copy(toUnit = unit, fromUnit = state.toUnit))
            } else {
                recalculate(state.copy(toUnit = unit))
            }
        }
    }

    fun onSwapUnits() {
        _uiState.update { state ->
            recalculate(state.copy(fromUnit = state.toUnit, toUnit = state.fromUnit))
        }
    }

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val next = if (state.isDefaultSeed || state.inputText == "0") {
                if (digit == "00") "0" else digit
            } else if (state.inputText == "-0") {
                if (digit == "00") "-0" else "-$digit"
            } else {
                if (state.inputText.length >= 15) return@update state
                state.inputText + digit
            }
            recalculate(state.copy(inputText = next, isDefaultSeed = false))
        }
    }

    fun onDecimal() {
        _uiState.update { state ->
            val base = if (state.isDefaultSeed) "0" else state.inputText
            if (base.contains('.')) return@update state
            val next = if (base == "-") "-0." else "$base."
            recalculate(state.copy(inputText = next, isDefaultSeed = false))
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            if (!state.category.supportsNegative) return@update state
            val next = if (state.inputText.startsWith("-")) {
                state.inputText.removePrefix("-").ifEmpty { "0" }
            } else if (state.inputText == "0") {
                "-0"
            } else {
                "-${state.inputText}"
            }
            recalculate(state.copy(inputText = next, isDefaultSeed = false))
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            val next = if (state.isDefaultSeed || state.inputText.length <= 1 || state.inputText == "-0") {
                "0"
            } else {
                val dropped = state.inputText.dropLast(1)
                if (dropped == "-" || dropped.isEmpty()) "0" else dropped
            }
            recalculate(state.copy(inputText = next, isDefaultSeed = false))
        }
    }

    fun onClear() {
        _uiState.update { state ->
            recalculate(state.copy(inputText = "0", isDefaultSeed = false))
        }
    }

    private fun recalculate(state: UnitConverterUiState): UnitConverterUiState {
        val parsed = state.inputText.toDoubleOrNull() ?: 0.0
        val out = UnitConverterEngine.convert(parsed, state.fromUnit, state.toUnit)
        return state.copy(
            outputFormatted = out.formattedValue,
            outputPlain = out.plainValue,
        )
    }

    fun formattedInput(): String {
        val raw = _uiState.value.inputText
        if (raw.endsWith(".")) {
            val whole = raw.dropLast(1)
            return "${CalculatorEngine.formatDisplay(whole)}."
        }
        return if (raw.contains('.')) {
            val parts = raw.split('.')
            "${CalculatorEngine.formatDisplay(parts[0])}.${parts[1]}"
        } else {
            CalculatorEngine.formatDisplay(raw)
        }
    }
}
