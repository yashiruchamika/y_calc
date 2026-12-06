package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.domain.CalculatorEngine
import com.example.domain.EnginePowerSolver
import com.example.domain.MeasureUnit
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class EngineVariable(val label: String) {
    POWER("Power"),
    TORQUE("Torque"),
    RPM("RPM"),
}

data class EngineCalculatorState(
    val solveFor: EngineVariable = EngineVariable.POWER,
    val activeInput: EngineVariable = EngineVariable.TORQUE,
    val powerUnit: MeasureUnit = UnitConverterEngine.unitsFor(UnitCategory.POWER).first { it.id == "hp" },
    val torqueUnit: MeasureUnit = UnitConverterEngine.unitsFor(UnitCategory.TORQUE).first { it.id == "lbft" },
    val rpmUnit: MeasureUnit = UnitConverterEngine.unitsFor(UnitCategory.RPM).first { it.id == "rpm" },
    val powerInput: String = "300",
    val torqueInput: String = "300",
    val rpmInput: String = "5252",
    val isSeedPower: Boolean = true,
    val isSeedTorque: Boolean = true,
    val isSeedRpm: Boolean = true,
    val solvedFormatted: String = "",
    val solvedPlain: String = "",
)

data class UnitConverterUiState(
    val category: UnitCategory = UnitCategory.LENGTH,
    val isEngineMode: Boolean = false,
    val fromUnit: MeasureUnit = UnitConverterEngine.defaultPair(UnitCategory.LENGTH).first,
    val toUnit: MeasureUnit = UnitConverterEngine.defaultPair(UnitCategory.LENGTH).second,
    val inputText: String = "1",
    val isDefaultSeed: Boolean = true,
    val outputFormatted: String = "",
    val outputPlain: String = "",
    val engineState: EngineCalculatorState = EngineCalculatorState(),
) {
    val availableUnits: List<MeasureUnit>
        get() = UnitConverterEngine.unitsFor(category)
}

class UnitConverterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        recalculate(recalculateEngine(UnitConverterUiState()))
    )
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
                    isEngineMode = false,
                    fromUnit = from,
                    toUnit = to,
                    inputText = cleanedInput,
                )
            )
        }
    }

    fun onSelectEngineMode() {
        _uiState.update { state ->
            recalculateEngine(state.copy(isEngineMode = true))
        }
    }

    fun onSelectEngineSolveFor(target: EngineVariable) {
        _uiState.update { state ->
            val e = state.engineState
            val nextActive = if (e.activeInput == target) {
                EngineVariable.entries.first { it != target }
            } else {
                e.activeInput
            }
            recalculateEngine(
                state.copy(
                    engineState = e.copy(
                        solveFor = target,
                        activeInput = nextActive,
                    )
                )
            )
        }
    }

    fun onSelectEngineInput(field: EngineVariable) {
        _uiState.update { state ->
            val e = state.engineState
            if (field == e.solveFor) return@update state
            state.copy(engineState = e.copy(activeInput = field))
        }
    }

    fun onCycleEnginePowerUnit() {
        _uiState.update { state ->
            val options = listOf("hp", "kw", "ps", "w")
            val powerUnits = UnitConverterEngine.unitsFor(UnitCategory.POWER)
            val idx = options.indexOf(state.engineState.powerUnit.id)
            val nextId = options[(idx + 1) % options.size]
            val nextUnit = powerUnits.first { it.id == nextId }
            recalculateEngine(
                state.copy(engineState = state.engineState.copy(powerUnit = nextUnit))
            )
        }
    }

    fun onCycleEngineTorqueUnit() {
        _uiState.update { state ->
            val options = listOf("lbft", "nm", "kgfm")
            val torqueUnits = UnitConverterEngine.unitsFor(UnitCategory.TORQUE)
            val idx = options.indexOf(state.engineState.torqueUnit.id)
            val nextId = options[(idx + 1) % options.size]
            val nextUnit = torqueUnits.first { it.id == nextId }
            recalculateEngine(
                state.copy(engineState = state.engineState.copy(torqueUnit = nextUnit))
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
            if (state.isEngineMode) {
                val e = state.engineState
                val otherInput = EngineVariable.entries.first { it != e.solveFor && it != e.activeInput }
                state.copy(engineState = e.copy(activeInput = otherInput))
            } else {
                recalculate(state.copy(fromUnit = state.toUnit, toUnit = state.fromUnit))
            }
        }
    }

    fun onDigit(digit: String) {
        _uiState.update { state ->
            if (state.isEngineMode) {
                return@update updateEngineActiveText(state) { current, isSeed ->
                    if (isSeed || current == "0") {
                        if (digit == "00") "0" else digit
                    } else if (current.length >= 12) {
                        current
                    } else {
                        current + digit
                    }
                }
            }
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
            if (state.isEngineMode) {
                return@update updateEngineActiveText(state) { current, isSeed ->
                    val base = if (isSeed) "0" else current
                    if (base.contains('.')) base else "$base."
                }
            }
            val base = if (state.isDefaultSeed) "0" else state.inputText
            if (base.contains('.')) return@update state
            val next = if (base == "-") "-0." else "$base."
            recalculate(state.copy(inputText = next, isDefaultSeed = false))
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            if (state.isEngineMode || !state.category.supportsNegative) return@update state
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
            if (state.isEngineMode) {
                return@update updateEngineActiveText(state) { current, isSeed ->
                    if (isSeed || current.length <= 1) "0" else current.dropLast(1).ifEmpty { "0" }
                }
            }
            val next = if (state.isDefaultSeed || state.inputText.length <= 1 || state.inputText == "-0") {
                "0"
            } else {
                val dropped = state.inputText.dropLast(1)
                if (dropped == "-" || dropped.isEmpty()) "0" else dropped
            }
            recalculate(state.copy(inputText = next, isDefaultSeed = false))
        }
    }

    fun onEngineSwapInputs() {
        _uiState.update { state ->
            val e = state.engineState
            val otherInput = EngineVariable.entries.first { it != e.solveFor && it != e.activeInput }
            state.copy(engineState = e.copy(activeInput = otherInput))
        }
    }

    fun onEngineDigit(digit: String) {
        _uiState.update { state ->
            updateEngineActiveText(state) { current, isSeed ->
                if (isSeed || current == "0") {
                    if (digit == "00") "0" else digit
                } else if (current.length >= 12) {
                    current
                } else {
                    current + digit
                }
            }
        }
    }

    fun onEngineDecimal() {
        _uiState.update { state ->
            updateEngineActiveText(state) { current, isSeed ->
                val base = if (isSeed) "0" else current
                if (base.contains('.')) base else "$base."
            }
        }
    }

    fun onEngineBackspace() {
        _uiState.update { state ->
            updateEngineActiveText(state) { current, isSeed ->
                if (isSeed || current.length <= 1) "0" else current.dropLast(1).ifEmpty { "0" }
            }
        }
    }

    fun onEngineClear() {
        _uiState.update { state ->
            updateEngineActiveText(state) { _, _ -> "0" }
        }
    }

    fun onClear() {
        _uiState.update { state ->
            if (state.isEngineMode) {
                return@update updateEngineActiveText(state) { _, _ -> "0" }
            }
            recalculate(state.copy(inputText = "0", isDefaultSeed = false))
        }
    }

    private inline fun updateEngineActiveText(
        state: UnitConverterUiState,
        transform: (current: String, isSeed: Boolean) -> String,
    ): UnitConverterUiState {
        val e = state.engineState
        val updated = when (e.activeInput) {
            EngineVariable.POWER -> e.copy(
                powerInput = transform(e.powerInput, e.isSeedPower),
                isSeedPower = false,
            )
            EngineVariable.TORQUE -> e.copy(
                torqueInput = transform(e.torqueInput, e.isSeedTorque),
                isSeedTorque = false,
            )
            EngineVariable.RPM -> e.copy(
                rpmInput = transform(e.rpmInput, e.isSeedRpm),
                isSeedRpm = false,
            )
        }
        return recalculateEngine(state.copy(engineState = updated))
    }

    private fun recalculate(state: UnitConverterUiState): UnitConverterUiState {
        val parsed = state.inputText.toDoubleOrNull() ?: 0.0
        val out = UnitConverterEngine.convert(parsed, state.fromUnit, state.toUnit)
        return state.copy(
            outputFormatted = out.formattedValue,
            outputPlain = out.plainValue,
        )
    }

    private fun recalculateEngine(state: UnitConverterUiState): UnitConverterUiState {
        val e = state.engineState
        val powerVal = e.powerInput.toDoubleOrNull() ?: 0.0
        val torqueVal = e.torqueInput.toDoubleOrNull() ?: 0.0
        val rpmVal = e.rpmInput.toDoubleOrNull() ?: 0.0

        val solved: Double? = when (e.solveFor) {
            EngineVariable.POWER -> {
                val torqueNm = e.torqueUnit.toBase(torqueVal)
                val rpm = e.rpmUnit.toBase(rpmVal)
                val watts = EnginePowerSolver.solvePowerWatts(torqueNm, rpm)
                e.powerUnit.fromBase(watts)
            }
            EngineVariable.TORQUE -> {
                val watts = e.powerUnit.toBase(powerVal)
                val rpm = e.rpmUnit.toBase(rpmVal)
                EnginePowerSolver.solveTorqueNm(watts, rpm)?.let { e.torqueUnit.fromBase(it) }
            }
            EngineVariable.RPM -> {
                val watts = e.powerUnit.toBase(powerVal)
                val torqueNm = e.torqueUnit.toBase(torqueVal)
                EnginePowerSolver.solveRpm(watts, torqueNm)?.let { e.rpmUnit.fromBase(it) }
            }
        }

        val plain = solved?.let { formatEnginePlain(it) } ?: ""
        val formatted = if (plain.isEmpty()) "—" else CalculatorEngine.formatDisplay(plain)

        return state.copy(
            engineState = e.copy(
                solvedFormatted = formatted,
                solvedPlain = plain,
            )
        )
    }

    private fun formatEnginePlain(value: Double): String {
        val plain = CalculatorEngine.formatPlain(value)
        return if (plain.contains('.') && !plain.contains('E')) {
            val parts = plain.split('.')
            val frac = parts[1].take(2).trimEnd('0')
            if (frac.isEmpty()) parts[0] else "${parts[0]}.$frac"
        } else {
            plain
        }
    }

    fun formattedInput(): String {
        return formatRawInput(_uiState.value.inputText)
    }

    fun formatRawInput(raw: String): String {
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
