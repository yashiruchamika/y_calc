package com.example.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    @Test
    fun `basic arithmetic respects operator precedence`() {
        val result = CalculatorEngine.evaluate("2+3×4−6÷2")
        assertTrue(result is EvalResult.Success)
        assertEquals("11", (result as EvalResult.Success).plainValue)
    }

    @Test
    fun `floating point addition avoids IEEE 754 drift`() {
        val result = CalculatorEngine.evaluate("0.1+0.2")
        assertTrue(result is EvalResult.Success)
        assertEquals("0.3", (result as EvalResult.Success).plainValue)
    }

    @Test
    fun `parentheses and implicit multiplication work accurately`() {
        val result = CalculatorEngine.evaluate("2(3+4)(5−2)")
        assertTrue(result is EvalResult.Success)
        assertEquals("42", (result as EvalResult.Success).plainValue)
    }

    @Test
    fun `contextual percentage works in addition and multiplication`() {
        val addPct = CalculatorEngine.evaluate("200+15%") as EvalResult.Success
        assertEquals("230", addPct.plainValue)

        val subPct = CalculatorEngine.evaluate("200−15%") as EvalResult.Success
        assertEquals("170", subPct.plainValue)

        val mulPct = CalculatorEngine.evaluate("200×15%") as EvalResult.Success
        assertEquals("30", mulPct.plainValue)

        val standalonePct = CalculatorEngine.evaluate("50%") as EvalResult.Success
        assertEquals("0.5", standalonePct.plainValue)
    }

    @Test
    fun `trigonometric functions respect DEG and RAD modes`() {
        val sinDeg = CalculatorEngine.evaluate("sin(30)", AngleMode.DEG) as EvalResult.Success
        assertEquals("0.5", sinDeg.plainValue)

        val cosDeg = CalculatorEngine.evaluate("cos(90)", AngleMode.DEG) as EvalResult.Success
        assertEquals("0", cosDeg.plainValue)

        val sinRad = CalculatorEngine.evaluate("sin(π÷2)", AngleMode.RAD) as EvalResult.Success
        assertEquals("1", sinRad.plainValue)

        val asinDeg = CalculatorEngine.evaluate("sin⁻¹(0.5)", AngleMode.DEG) as EvalResult.Success
        assertEquals("30", asinDeg.plainValue)
    }

    @Test
    fun `logarithms powers roots and factorials evaluate accurately`() {
        assertEquals("2", (CalculatorEngine.evaluate("log(100)") as EvalResult.Success).plainValue)
        assertEquals("1", (CalculatorEngine.evaluate("ln(e)") as EvalResult.Success).plainValue)
        assertEquals("8", (CalculatorEngine.evaluate("2^3") as EvalResult.Success).plainValue)
        assertEquals("5", (CalculatorEngine.evaluate("√(25)") as EvalResult.Success).plainValue)
        assertEquals("120", (CalculatorEngine.evaluate("5!") as EvalResult.Success).plainValue)
    }

    @Test
    fun `divide by zero and domain errors return typed errors`() {
        val divZero = CalculatorEngine.evaluate("10÷0")
        assertEquals(EvalResult.Error(EvalError.DIVIDE_BY_ZERO), divZero)

        val sqrtNeg = CalculatorEngine.evaluate("√(−4)")
        assertEquals(EvalResult.Error(EvalError.DOMAIN), sqrtNeg)

        val lnZero = CalculatorEngine.evaluate("ln(0)")
        assertEquals(EvalResult.Error(EvalError.DOMAIN), lnZero)
    }

    @Test
    fun `live preview ignores trailing operator and auto closes parens`() {
        val preview = CalculatorEngine.evaluatePreview("125×(4+3.5") as EvalResult.Success
        assertEquals("937.5", preview.plainValue)

        val trailingOp = CalculatorEngine.evaluatePreview("50+")
        assertEquals(EvalResult.Empty, trailingOp)
    }
}
