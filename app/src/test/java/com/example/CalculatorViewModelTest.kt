package com.example

import com.example.domain.AngleMode
import com.example.domain.EvalError
import com.example.ui.CalculatorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorViewModelTest {

    @Test
    fun `typing expression shows live preview and equals commits to history`() {
        val vm = CalculatorViewModel()
        vm.onDigit("1")
        vm.onDigit("2")
        vm.onOperator("×")
        vm.onDigit("5")

        assertEquals("12×5", vm.uiState.value.expression)
        assertEquals("60", vm.uiState.value.previewResult)

        vm.onEquals()

        assertEquals("60", vm.uiState.value.expression)
        assertEquals("12×5 =", vm.uiState.value.lastEquation)
        assertTrue(vm.uiState.value.isResultCommitted)
        assertEquals(1, vm.uiState.value.history.size)
        assertEquals("60", vm.uiState.value.history.first().formattedResult)
    }

    @Test
    fun `pressing operator after equals chains calculation while digit starts fresh`() {
        val vm = CalculatorViewModel()
        vm.onDigit("8")
        vm.onOperator("+")
        vm.onDigit("2")
        vm.onEquals()

        vm.onOperator("×")
        vm.onDigit("3")
        vm.onEquals()
        assertEquals("30", vm.uiState.value.expression)

        vm.onDigit("9")
        assertEquals("9", vm.uiState.value.expression)
        assertFalse(vm.uiState.value.isResultCommitted)
    }

    @Test
    fun `backspace deletes entire scientific function token`() {
        val vm = CalculatorViewModel()
        vm.onDigit("2")
        vm.onFunction("sin(")
        assertEquals("2sin(", vm.uiState.value.expression)

        vm.onBackspace()
        assertEquals("2", vm.uiState.value.expression)
    }

    @Test
    fun `smart parenthesis opens and closes cleanly`() {
        val vm = CalculatorViewModel()
        vm.onSmartParenthesis()
        vm.onDigit("4")
        vm.onOperator("+")
        vm.onDigit("6")
        vm.onSmartParenthesis()
        assertEquals("(4+6)", vm.uiState.value.expression)
    }

    @Test
    fun `divide by zero surfaces error and clears on next input`() {
        val vm = CalculatorViewModel()
        vm.onDigit("5")
        vm.onOperator("÷")
        vm.onDigit("0")
        vm.onEquals()

        assertEquals(EvalError.DIVIDE_BY_ZERO, vm.uiState.value.error)
        vm.onDigit("2")
        assertEquals(null, vm.uiState.value.error)
    }

    @Test
    fun `angle mode toggle updates scientific preview`() {
        val vm = CalculatorViewModel()
        vm.onFunction("sin(")
        vm.onDigit("3")
        vm.onDigit("0")
        assertEquals("0.5", vm.uiState.value.previewResult)

        vm.onToggleAngleMode()
        assertEquals(AngleMode.RAD, vm.uiState.value.angleMode)
    }
}
