package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CurrencyCatalog
import com.example.data.CurrencyRepository
import com.example.domain.CalculatorEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface CurrencyRatesState {
    data object Loading : CurrencyRatesState
    data class Success(
        val rates: Map<String, Double>,
        val updatedLabel: String,
    ) : CurrencyRatesState

    data class Error(val message: String) : CurrencyRatesState
}

data class CurrencyConverterUiState(
    val fromCode: String = "USD",
    val toCode: String = "EUR",
    val inputText: String = "1",
    val isDefaultSeed: Boolean = true,
    val convertedFormatted: String = "",
    val convertedPlain: String = "",
    val unitRateLabel: String = "",
    val ratesState: CurrencyRatesState = CurrencyRatesState.Loading,
    val availableCodes: List<String> = CurrencyCatalog.knownCurrencies.keys.toList(),
)

class CurrencyConverterViewModel(
    private val repository: CurrencyRepository = CurrencyRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(CurrencyConverterUiState())
    val uiState: StateFlow<CurrencyConverterUiState> = _uiState.asStateFlow()

    init {
        loadRates(forceRefresh = false)
    }

    fun loadRates(forceRefresh: Boolean = false) {
        val base = _uiState.value.fromCode
        _uiState.update { it.copy(ratesState = CurrencyRatesState.Loading) }

        viewModelScope.launch {
            val result = repository.getRates(baseCode = base, forceRefresh = forceRefresh)
            result.fold(
                onSuccess = { snapshot ->
                    val sortedCodes = buildSortedCurrencyList(snapshot.rates.keys)
                    _uiState.update { state ->
                        recalculate(
                            state.copy(
                                ratesState = CurrencyRatesState.Success(
                                    rates = snapshot.rates,
                                    updatedLabel = snapshot.updatedLabel,
                                ),
                                availableCodes = sortedCodes,
                            )
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { state ->
                        state.copy(
                            ratesState = CurrencyRatesState.Error(
                                err.localizedMessage ?: "Network unavailable"
                            ),
                            convertedFormatted = "",
                            convertedPlain = "",
                            unitRateLabel = "",
                        )
                    }
                },
            )
        }
    }

    fun onSelectFromCurrency(code: String) {
        val upper = code.uppercase()
        val current = _uiState.value
        if (upper == current.fromCode) return
        val nextTo = if (upper == current.toCode) current.fromCode else current.toCode
        _uiState.update { it.copy(fromCode = upper, toCode = nextTo) }
        loadRates(forceRefresh = false)
    }

    fun onSelectToCurrency(code: String) {
        val upper = code.uppercase()
        _uiState.update { state ->
            if (upper == state.fromCode) {
                state
            } else {
                recalculate(state.copy(toCode = upper))
            }
        }
    }

    fun onSwapCurrencies() {
        val state = _uiState.value
        _uiState.update {
            it.copy(fromCode = state.toCode, toCode = state.fromCode)
        }
        loadRates(forceRefresh = false)
    }

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val next = if (state.isDefaultSeed || state.inputText == "0") {
                if (digit == "00") "0" else digit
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
            recalculate(state.copy(inputText = "$base.", isDefaultSeed = false))
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            val next = if (state.isDefaultSeed || state.inputText.length <= 1) {
                "0"
            } else {
                state.inputText.dropLast(1).ifEmpty { "0" }
            }
            recalculate(state.copy(inputText = next, isDefaultSeed = false))
        }
    }

    fun onClear() {
        _uiState.update { state ->
            recalculate(state.copy(inputText = "0", isDefaultSeed = false))
        }
    }

    private fun recalculate(state: CurrencyConverterUiState): CurrencyConverterUiState {
        val loaded = state.ratesState as? CurrencyRatesState.Success ?: return state
        val rate = loaded.rates[state.toCode] ?: return state.copy(
            convertedFormatted = "—",
            convertedPlain = "",
            unitRateLabel = "",
        )
        val amount = state.inputText.toDoubleOrNull() ?: 0.0
        val converted = amount * rate
        val plain = formatCurrencyPlain(converted)
        val formatted = CalculatorEngine.formatDisplay(plain)
        val unitRatePlain = formatRatePlain(rate)
        return state.copy(
            convertedFormatted = formatted,
            convertedPlain = plain,
            unitRateLabel = "1 ${state.fromCode} = $unitRatePlain ${state.toCode}",
        )
    }

    private fun formatCurrencyPlain(value: Double): String {
        if (value == 0.0) return "0"
        val plain = CalculatorEngine.formatPlain(value)
        // Round to max 4 decimals if large or 6 decimals if tiny
        return if (plain.contains('.') && !plain.contains('E')) {
            val parts = plain.split('.')
            val maxFrac = if (parts[0].length > 2) 2 else if (parts[0] == "0") 6 else 4
            val trimmedFrac = parts[1].take(maxFrac).trimEnd('0')
            if (trimmedFrac.isEmpty()) parts[0] else "${parts[0]}.$trimmedFrac"
        } else {
            plain
        }
    }

    private fun formatRatePlain(rate: Double): String {
        val plain = CalculatorEngine.formatPlain(rate)
        return if (plain.contains('.') && !plain.contains('E')) {
            val parts = plain.split('.')
            val trimmedFrac = parts[1].take(4).trimEnd('0')
            if (trimmedFrac.isEmpty()) parts[0] else "${parts[0]}.$trimmedFrac"
        } else {
            plain
        }
    }

    private fun buildSortedCurrencyList(apiCodes: Set<String>): List<String> {
        val popular = CurrencyCatalog.popularOrder.filter { it in apiCodes }
        val rest = (apiCodes - popular.toSet()).sorted()
        return popular + rest
    }
}
