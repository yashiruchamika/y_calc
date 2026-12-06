package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.EngineLayout
import com.example.domain.FiringOrderEngine
import com.example.domain.FiringOrderResult
import com.example.domain.StrokeCycle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FiringOrderUiState(
    val layout: EngineLayout = EngineLayout.V_TYPE,
    val cylinderCount: Int = 8,
    val strokeCycle: StrokeCycle = StrokeCycle.FOUR_STROKE,
    val selectedVariantId: String? = null,
    val result: FiringOrderResult = FiringOrderEngine.calculate(
        layout = EngineLayout.V_TYPE,
        cylinderCount = 8,
        strokeCycle = StrokeCycle.FOUR_STROKE,
    ),
    val activeStepIndex: Int = 0,
    val isPlaying: Boolean = false,
)

class FiringOrderViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FiringOrderUiState())
    val uiState: StateFlow<FiringOrderUiState> = _uiState.asStateFlow()

    private var playJob: Job? = null

    fun onSelectLayout(layout: EngineLayout) {
        stopPlayback()
        _uiState.update { state ->
            val nextCount = FiringOrderEngine.closestSupportedCount(layout, state.cylinderCount)
            val result = FiringOrderEngine.calculate(
                layout = layout,
                cylinderCount = nextCount,
                strokeCycle = state.strokeCycle,
            )
            state.copy(
                layout = layout,
                cylinderCount = nextCount,
                selectedVariantId = result.selectedVariant.id,
                result = result,
                activeStepIndex = 0,
            )
        }
    }

    fun onSelectCylinderCount(count: Int) {
        stopPlayback()
        _uiState.update { state ->
            val result = FiringOrderEngine.calculate(
                layout = state.layout,
                cylinderCount = count,
                strokeCycle = state.strokeCycle,
            )
            state.copy(
                cylinderCount = result.cylinderCount,
                selectedVariantId = result.selectedVariant.id,
                result = result,
                activeStepIndex = 0,
            )
        }
    }

    fun onSelectStrokeCycle(cycle: StrokeCycle) {
        stopPlayback()
        _uiState.update { state ->
            val result = FiringOrderEngine.calculate(
                layout = state.layout,
                cylinderCount = state.cylinderCount,
                strokeCycle = cycle,
            )
            state.copy(
                strokeCycle = cycle,
                selectedVariantId = result.selectedVariant.id,
                result = result,
                activeStepIndex = 0,
            )
        }
    }

    fun onSelectVariant(variantId: String) {
        stopPlayback()
        _uiState.update { state ->
            val result = FiringOrderEngine.calculate(
                layout = state.layout,
                cylinderCount = state.cylinderCount,
                strokeCycle = state.strokeCycle,
                variantId = variantId,
            )
            state.copy(
                selectedVariantId = result.selectedVariant.id,
                result = result,
                activeStepIndex = 0,
            )
        }
    }

    fun onSelectStep(index: Int) {
        stopPlayback()
        _uiState.update { state ->
            val bounded = index.coerceIn(0, (state.result.steps.size - 1).coerceAtLeast(0))
            state.copy(activeStepIndex = bounded)
        }
    }

    fun onStepNext() {
        stopPlayback()
        _uiState.update { state ->
            val total = state.result.steps.size.coerceAtLeast(1)
            state.copy(activeStepIndex = (state.activeStepIndex + 1) % total)
        }
    }

    fun onTogglePlay() {
        if (_uiState.value.isPlaying) {
            stopPlayback()
        } else {
            startPlayback()
        }
    }

    private fun startPlayback() {
        playJob?.cancel()
        _uiState.update { it.copy(isPlaying = true) }
        playJob = viewModelScope.launch {
            while (true) {
                delay(650L)
                _uiState.update { state ->
                    val total = state.result.steps.size.coerceAtLeast(1)
                    state.copy(activeStepIndex = (state.activeStepIndex + 1) % total)
                }
            }
        }
    }

    private fun stopPlayback() {
        playJob?.cancel()
        playJob = null
        _uiState.update { it.copy(isPlaying = false) }
    }

    override fun onCleared() {
        super.onCleared()
        playJob?.cancel()
    }
}
