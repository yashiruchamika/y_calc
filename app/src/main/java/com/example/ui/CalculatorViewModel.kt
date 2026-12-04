package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.domain.AngleMode
import com.example.domain.CalculatorEngine
import com.example.domain.EvalError
import com.example.domain.EvalResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class HistoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val expression: String,
    val formattedResult: String,
    val plainResult: String,
)

data class CalculatorUiState(
    val expression: String = "",
    val lastEquation: String = "",
    val previewResult: String = "",
    val error: EvalError? = null,
    val isResultCommitted: Boolean = false,
    val angleMode: AngleMode = AngleMode.DEG,
    val isInverseMode: Boolean = false,
    val isScientificExpanded: Boolean = false,
    val isHistoryOpen: Boolean = false,
    val darkThemeOverride: Boolean? = null,
    val history: List<HistoryEntry> = emptyList(),
)

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private val binaryOperators = setOf('+', '−', '×', '÷', '^')
    private val functionTokens = listOf(
        "sin⁻¹(",
        "cos⁻¹(",
        "tan⁻¹(",
        "sin(",
        "cos(",
        "tan(",
        "log(",
        "ln(",
        "exp(",
        "√(",
    )

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val base = if (state.isResultCommitted) "" else state.expression
            val nextExpr = appendDigitSafely(base, digit)
            recalculatePreview(
                state.copy(
                    expression = nextExpr,
                    lastEquation = if (state.isResultCommitted) "" else state.lastEquation,
                    isResultCommitted = false,
                    error = null,
                )
            )
        }
    }

    fun onDecimal() {
        _uiState.update { state ->
            val base = if (state.isResultCommitted) "" else state.expression
            val currentSegment = extractTrailingNumberSegment(base)
            if (currentSegment.contains('.')) {
                return@update state
            }
            val lastChar = base.lastOrNull()
            val addition = if (base.isEmpty() || lastChar in binaryOperators || lastChar == '(') {
                "0."
            } else if (lastChar == ')' || lastChar == '%' || lastChar == '!' || lastChar == 'π' || lastChar == 'e') {
                "×0."
            } else {
                "."
            }
            recalculatePreview(
                state.copy(
                    expression = base + addition,
                    lastEquation = if (state.isResultCommitted) "" else state.lastEquation,
                    isResultCommitted = false,
                    error = null,
                )
            )
        }
    }

    fun onConstant(symbol: String) {
        _uiState.update { state ->
            val base = if (state.isResultCommitted) "" else state.expression
            recalculatePreview(
                state.copy(
                    expression = base + symbol,
                    lastEquation = if (state.isResultCommitted) "" else state.lastEquation,
                    isResultCommitted = false,
                    error = null,
                )
            )
        }
    }

    fun onOperator(operator: String) {
        _uiState.update { state ->
            val base = state.expression
            if (base.isEmpty()) {
                if (operator == "−") {
                    return@update recalculatePreview(
                        state.copy(
                            expression = "−",
                            lastEquation = "",
                            isResultCommitted = false,
                            error = null,
                        )
                    )
                }
                return@update state
            }

            val lastChar = base.last()
            val nextExpr = when {
                base == "−" && operator != "−" -> return@update state
                lastChar == '(' -> {
                    if (operator == "−") "$base−" else return@update state
                }
                lastChar in binaryOperators -> {
                    // Replace trailing binary operator, keeping unary minus after '(' intact
                    if (base.length >= 2 && base[base.length - 2] == '(' && lastChar == '−') {
                        return@update state
                    }
                    base.dropLast(1) + operator
                }
                else -> base + operator
            }

            recalculatePreview(
                state.copy(
                    expression = nextExpr,
                    lastEquation = "",
                    isResultCommitted = false,
                    error = null,
                )
            )
        }
    }

    fun onPercent() {
        _uiState.update { state ->
            val base = state.expression
            if (base.isEmpty()) return@update state
            val last = base.last()
            if (last in binaryOperators || last == '(' || last == '.') return@update state

            recalculatePreview(
                state.copy(
                    expression = "$base%",
                    lastEquation = "",
                    isResultCommitted = false,
                    error = null,
                )
            )
        }
    }

    fun onFactorial() {
        _uiState.update { state ->
            val base = state.expression
            if (base.isEmpty()) return@update state
            val last = base.last()
            if (last in binaryOperators || last == '(' || last == '.') return@update state

            recalculatePreview(
                state.copy(
                    expression = "$base!",
                    lastEquation = "",
                    isResultCommitted = false,
                    error = null,
                )
            )
        }
    }

    fun onSquare() {
        _uiState.update { state ->
            val base = state.expression
            if (base.isEmpty()) return@update state
            val last = base.last()
            if (last in binaryOperators || last == '(' || last == '.') return@update state

            recalculatePreview(
                state.copy(
                    expression = "$base^2",
                    lastEquation = "",
                    isResultCommitted = false,
                    error = null,
                )
            )
        }
    }

    fun onFunction(functionCall: String) {
        _uiState.update { state ->
            val base = if (state.isResultCommitted) "" else state.expression
            recalculatePreview(
                state.copy(
                    expression = base + functionCall,
                    lastEquation = if (state.isResultCommitted) "" else state.lastEquation,
                    isResultCommitted = false,
                    error = null,
                )
            )
        }
    }

    fun onOpenParen() {
        _uiState.update { state ->
            val base = if (state.isResultCommitted) "" else state.expression
            recalculatePreview(
                state.copy(
                    expression = "$base(",
                    lastEquation = if (state.isResultCommitted) "" else state.lastEquation,
                    isResultCommitted = false,
                    error = null,
                )
            )
        }
    }

    fun onCloseParen() {
        _uiState.update { state ->
            val base = state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            if (openCount <= closeCount) return@update state
            val last = base.lastOrNull() ?: return@update state
            if (last in binaryOperators || last == '(') return@update state

            recalculatePreview(
                state.copy(
                    expression = "$base)",
                    isResultCommitted = false,
                    error = null,
                )
            )
        }
    }

    fun onSmartParenthesis() {
        _uiState.update { state ->
            val base = if (state.isResultCommitted) "" else state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            val last = base.lastOrNull()

            val shouldClose = openCount > closeCount &&
                last != null &&
                last !in binaryOperators &&
                last != '('

            val nextChar = if (shouldClose) ")" else "("
            recalculatePreview(
                state.copy(
                    expression = base + nextChar,
                    lastEquation = if (state.isResultCommitted) "" else state.lastEquation,
                    isResultCommitted = false,
                    error = null,
                )
            )
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) {
                return@update recalculatePreview(
                    state.copy(expression = "−", isResultCommitted = false, error = null)
                )
            }
            if (expr == "−") {
                return@update recalculatePreview(
                    state.copy(expression = "", isResultCommitted = false, error = null)
                )
            }

            // If wrapped in leading unary minus on a single number (e.g. "-42" or "−42")
            if ((expr.startsWith("-") || expr.startsWith("−")) &&
                expr.drop(1).all { it.isDigit() || it == '.' }
            ) {
                return@update recalculatePreview(
                    state.copy(expression = expr.drop(1), isResultCommitted = false, error = null)
                )
            }

            // If single positive number (e.g. "42")
            if (expr.all { it.isDigit() || it == '.' }) {
                return@update recalculatePreview(
                    state.copy(expression = "−$expr", isResultCommitted = false, error = null)
                )
            }

            // Check if ending with "(−number" or "(−number)"
            val wrappedRegex = Regex("""\(−(\d+(?:\.\d+)?)\)$""")
            val wrappedMatch = wrappedRegex.find(expr)
            if (wrappedMatch != null) {
                val unwrapped = expr.removeRange(wrappedMatch.range) + wrappedMatch.groupValues[1]
                return@update recalculatePreview(
                    state.copy(expression = unwrapped, isResultCommitted = false, error = null)
                )
            }

            // Check if ending with trailing number after operator or '('
            val trailingNumRegex = Regex("""(\d+(?:\.\d+)?)$""")
            val numMatch = trailingNumRegex.find(expr)
            if (numMatch != null) {
                val prefix = expr.substring(0, numMatch.range.first)
                val num = numMatch.groupValues[1]
                val nextExpr = "$prefix(−$num)"
                return@update recalculatePreview(
                    state.copy(expression = nextExpr, isResultCommitted = false, error = null)
                )
            }

            state
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            if (state.expression.isEmpty()) return@update state
            if (state.isResultCommitted) {
                return@update recalculatePreview(
                    state.copy(
                        expression = "",
                        lastEquation = "",
                        isResultCommitted = false,
                        error = null,
                    )
                )
            }

            val expr = state.expression
            val matchedFn = functionTokens.firstOrNull { expr.endsWith(it) }
            val nextExpr = if (matchedFn != null) {
                expr.dropLast(matchedFn.length)
            } else {
                expr.dropLast(1)
            }

            recalculatePreview(
                state.copy(
                    expression = nextExpr,
                    error = null,
                )
            )
        }
    }

    fun onClear() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                lastEquation = "",
                previewResult = "",
                error = null,
                isResultCommitted = false,
            )
        }
    }

    fun onEquals() {
        _uiState.update { state ->
            val raw = state.expression.trim()
            if (raw.isEmpty()) return@update state

            val sanitized = raw.trimEnd { it in binaryOperators }
            if (sanitized.isEmpty()) return@update state

            val openCount = sanitized.count { it == '(' }
            val closeCount = sanitized.count { it == ')' }
            val closedExpr = if (openCount > closeCount) {
                sanitized + ")".repeat(openCount - closeCount)
            } else {
                sanitized
            }

            when (val eval = CalculatorEngine.evaluate(closedExpr, state.angleMode)) {
                is EvalResult.Empty -> state
                is EvalResult.Error -> state.copy(
                    error = eval.error,
                    previewResult = "",
                )
                is EvalResult.Success -> {
                    val shouldRecordHistory = closedExpr != eval.plainValue &&
                        closedExpr != eval.displayFormatted
                    val updatedHistory = if (shouldRecordHistory) {
                        val entry = HistoryEntry(
                            expression = closedExpr,
                            formattedResult = eval.displayFormatted,
                            plainResult = eval.plainValue,
                        )
                        (listOf(entry) + state.history).take(50)
                    } else {
                        state.history
                    }

                    state.copy(
                        expression = eval.plainValue,
                        lastEquation = "$closedExpr =",
                        previewResult = "",
                        error = null,
                        isResultCommitted = true,
                        history = updatedHistory,
                    )
                }
            }
        }
    }

    fun onToggleAngleMode() {
        _uiState.update { state ->
            val nextMode = if (state.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
            recalculatePreview(state.copy(angleMode = nextMode, error = null))
        }
    }

    fun onToggleInverseMode() {
        _uiState.update { it.copy(isInverseMode = !it.isInverseMode) }
    }

    fun onToggleScientific() {
        _uiState.update { it.copy(isScientificExpanded = !it.isScientificExpanded) }
    }

    fun onSetHistoryOpen(open: Boolean) {
        _uiState.update { it.copy(isHistoryOpen = open) }
    }

    fun onClearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun onUseHistoryEntry(entry: HistoryEntry, useExpression: Boolean = false) {
        _uiState.update { state ->
            val valueToInsert = if (useExpression) entry.expression else entry.plainResult
            val nextExpr = if (state.isResultCommitted || state.expression.isEmpty()) {
                valueToInsert
            } else {
                val last = state.expression.last()
                if (last in binaryOperators || last == '(') {
                    state.expression + valueToInsert
                } else {
                    valueToInsert
                }
            }
            recalculatePreview(
                state.copy(
                    expression = nextExpr,
                    lastEquation = "",
                    isResultCommitted = false,
                    isHistoryOpen = false,
                    error = null,
                )
            )
        }
    }

    fun onToggleTheme(currentlyDark: Boolean) {
        _uiState.update { it.copy(darkThemeOverride = !currentlyDark) }
    }

    private fun recalculatePreview(state: CalculatorUiState): CalculatorUiState {
        val preview = when (val result = CalculatorEngine.evaluatePreview(state.expression, state.angleMode)) {
            is EvalResult.Success -> {
                if (result.plainValue == state.expression || result.displayFormatted == state.expression) {
                    ""
                } else {
                    result.displayFormatted
                }
            }
            else -> ""
        }
        return state.copy(previewResult = preview)
    }

    private fun appendDigitSafely(base: String, digit: String): String {
        val segment = extractTrailingNumberSegment(base)
        if (segment == "0" && digit == "0") return base
        if (segment == "0" && digit != "0") return base.dropLast(1) + digit
        return base + digit
    }

    private fun extractTrailingNumberSegment(expr: String): String {
        var i = expr.length - 1
        while (i >= 0 && (expr[i].isDigit() || expr[i] == '.')) {
            i--
        }
        return expr.substring(i + 1)
    }
}
