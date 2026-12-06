package com.example

import com.example.domain.EngineLayout
import com.example.domain.FiringOrderEngine
import com.example.domain.StrokeCycle
import com.example.ui.FiringOrderViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FiringOrderEngineTest {

    @Test
    fun `inline and v-type four-stroke firing orders and intervals match standard specs`() {
        val i4 = FiringOrderEngine.calculate(EngineLayout.INLINE, 4)
        assertEquals("I4", i4.engineCode)
        assertEquals(listOf(1, 3, 4, 2), i4.selectedVariant.order)
        assertEquals("180°", i4.firingIntervalSummary)
        assertEquals(listOf(0.0, 180.0, 360.0, 540.0), i4.steps.map { it.crankAngleDegrees })

        val i6 = FiringOrderEngine.calculate(EngineLayout.INLINE, 6)
        assertEquals("I6", i6.engineCode)
        assertEquals(listOf(1, 5, 3, 6, 2, 4), i6.selectedVariant.order)
        assertEquals("120°", i6.firingIntervalSummary)

        val v8Ls = FiringOrderEngine.calculate(EngineLayout.V_TYPE, 8, StrokeCycle.FOUR_STROKE, "v8_ls")
        assertEquals("V8", v8Ls.engineCode)
        assertEquals(listOf(1, 8, 7, 2, 6, 5, 4, 3), v8Ls.selectedVariant.order)
        assertEquals("90°", v8Ls.firingIntervalSummary)
        assertEquals(listOf(1, 3, 5, 7), v8Ls.leftBankCylinders)
        assertEquals(listOf(2, 4, 6, 8), v8Ls.rightBankCylinders)

        val v8Ford = FiringOrderEngine.calculate(EngineLayout.V_TYPE, 8, StrokeCycle.FOUR_STROKE, "v8_ford")
        assertEquals(listOf(1, 5, 4, 2, 6, 3, 7, 8), v8Ford.selectedVariant.order)
    }

    @Test
    fun `radial engines fire odd cylinders then even cylinders with 720 divided by N spacing`() {
        val r5 = FiringOrderEngine.calculate(EngineLayout.RADIAL, 5)
        assertEquals("R5", r5.engineCode)
        assertEquals(listOf(1, 3, 5, 2, 4), r5.selectedVariant.order)
        assertEquals("144°", r5.firingIntervalSummary)

        val r7 = FiringOrderEngine.calculate(EngineLayout.RADIAL, 7)
        assertEquals("R7", r7.engineCode)
        assertEquals(listOf(1, 3, 5, 7, 2, 4, 6), r7.selectedVariant.order)
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7), r7.leftBankCylinders)

        val r9 = FiringOrderEngine.calculate(EngineLayout.RADIAL, 9)
        assertEquals("R9", r9.engineCode)
        assertEquals(listOf(1, 3, 5, 7, 9, 2, 4, 6, 8), r9.selectedVariant.order)
        assertEquals("80°", r9.firingIntervalSummary)
    }

    @Test
    fun `uneven firing intervals and two-stroke cycle calculate accurate crank angles`() {
        val v2 = FiringOrderEngine.calculate(EngineLayout.V_TYPE, 2, StrokeCycle.FOUR_STROKE, "v2_45")
        assertEquals("315° / 405°", v2.firingIntervalSummary)
        assertEquals(listOf(0.0, 315.0), v2.steps.map { it.crankAngleDegrees })

        val i3TwoStroke = FiringOrderEngine.calculate(EngineLayout.INLINE, 3, StrokeCycle.TWO_STROKE)
        assertEquals("120°", i3TwoStroke.firingIntervalSummary)
        assertEquals(listOf(0.0, 120.0, 240.0), i3TwoStroke.steps.map { it.crankAngleDegrees })
    }

    @Test
    fun `switching to layout with fewer cylinders snaps to closest supported count`() {
        val closestForRadial = FiringOrderEngine.closestSupportedCount(EngineLayout.RADIAL, 8)
        assertTrue(closestForRadial in EngineLayout.RADIAL.supportedCylinders)

        val closestForBoxer = FiringOrderEngine.closestSupportedCount(EngineLayout.BOXER, 8)
        assertEquals(6, closestForBoxer)

        val closestForW = FiringOrderEngine.closestSupportedCount(EngineLayout.W_TYPE, 4)
        assertEquals(8, closestForW)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `FiringOrderViewModel updates layout, steps, and playback cleanly`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            val vm = FiringOrderViewModel()
            assertEquals("V8", vm.uiState.value.result.engineCode)
            assertEquals(0, vm.uiState.value.activeStepIndex)

            vm.onStepNext()
            assertEquals(1, vm.uiState.value.activeStepIndex)

            vm.onTogglePlay()
            assertTrue(vm.uiState.value.isPlaying)
            advanceTimeBy(700L)
            assertEquals(2, vm.uiState.value.activeStepIndex)

            vm.onSelectLayout(EngineLayout.BOXER)
            assertFalse(vm.uiState.value.isPlaying)
            assertEquals("F6", vm.uiState.value.result.engineCode)
            assertEquals(0, vm.uiState.value.activeStepIndex)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
