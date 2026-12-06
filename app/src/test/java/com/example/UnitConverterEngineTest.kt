package com.example

import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class UnitConverterEngineTest {

    @Test
    fun `length conversion converts meters to feet and kilometers accurately`() {
        val meters = UnitConverterEngine.unitsFor(UnitCategory.LENGTH).first { it.id == "m" }
        val km = UnitConverterEngine.unitsFor(UnitCategory.LENGTH).first { it.id == "km" }
        val inches = UnitConverterEngine.unitsFor(UnitCategory.LENGTH).first { it.id == "in" }

        assertEquals("1.5", UnitConverterEngine.convert(1500.0, meters, km).plainValue)
        assertEquals("100", UnitConverterEngine.convert(2.54, meters, inches).plainValue)
    }

    @Test
    fun `temperature conversion handles negative and affine values accurately`() {
        val c = UnitConverterEngine.unitsFor(UnitCategory.TEMPERATURE).first { it.id == "c" }
        val f = UnitConverterEngine.unitsFor(UnitCategory.TEMPERATURE).first { it.id == "f" }
        val k = UnitConverterEngine.unitsFor(UnitCategory.TEMPERATURE).first { it.id == "k" }

        assertEquals("32", UnitConverterEngine.convert(0.0, c, f).plainValue)
        assertEquals("-40", UnitConverterEngine.convert(-40.0, c, f).plainValue)
        assertEquals("273.15", UnitConverterEngine.convert(0.0, c, k).plainValue)
        assertEquals("100", UnitConverterEngine.convert(212.0, f, c).plainValue)
    }

    @Test
    fun `data conversion converts gigabytes to megabytes and gibibytes`() {
        val gb = UnitConverterEngine.unitsFor(UnitCategory.DATA).first { it.id == "gb" }
        val mb = UnitConverterEngine.unitsFor(UnitCategory.DATA).first { it.id == "mb" }
        val gib = UnitConverterEngine.unitsFor(UnitCategory.DATA).first { it.id == "gib" }

        assertEquals("1000", UnitConverterEngine.convert(1.0, gb, mb).plainValue)
        assertEquals("1.073741824", UnitConverterEngine.convert(1.0, gib, gb).plainValue)
    }

    @Test
    fun `power and energy conversions handle horsepower accurately`() {
        val hp = UnitConverterEngine.unitsFor(UnitCategory.POWER).first { it.id == "hp" }
        val w = UnitConverterEngine.unitsFor(UnitCategory.POWER).first { it.id == "w" }
        val kw = UnitConverterEngine.unitsFor(UnitCategory.POWER).first { it.id == "kw" }

        assertEquals("745.699871582", UnitConverterEngine.convert(1.0, hp, w).plainValue)
        assertEquals("0.745699871582", UnitConverterEngine.convert(1.0, hp, kw).plainValue)

        val hph = UnitConverterEngine.unitsFor(UnitCategory.ENERGY).first { it.id == "hph" }
        val kwh = UnitConverterEngine.unitsFor(UnitCategory.ENERGY).first { it.id == "kwh" }
        assertEquals("0.745699871582", UnitConverterEngine.convert(1.0, hph, kwh).plainValue)
    }

    @Test
    fun `torque and rpm conversions and engine power solver are accurate`() {
        val nm = UnitConverterEngine.unitsFor(UnitCategory.TORQUE).first { it.id == "nm" }
        val lbft = UnitConverterEngine.unitsFor(UnitCategory.TORQUE).first { it.id == "lbft" }
        assertEquals("135.581794833", UnitConverterEngine.convert(100.0, lbft, nm).plainValue)

        val rpm = UnitConverterEngine.unitsFor(UnitCategory.RPM).first { it.id == "rpm" }
        val rps = UnitConverterEngine.unitsFor(UnitCategory.RPM).first { it.id == "rps" }
        assertEquals("60", UnitConverterEngine.convert(1.0, rps, rpm).plainValue)

        val hp = UnitConverterEngine.unitsFor(UnitCategory.POWER).first { it.id == "hp" }
        val torqueNm = lbft.toBase(300.0)
        val watts = com.example.domain.EnginePowerSolver.solvePowerWatts(torqueNm, 5252.0)
        val solvedHp = hp.fromBase(watts)
        org.junit.Assert.assertEquals(300.0, solvedHp, 0.02)

        val solvedTorqueNm = com.example.domain.EnginePowerSolver.solveTorqueNm(watts, 5252.0)!!
        org.junit.Assert.assertEquals(300.0, lbft.fromBase(solvedTorqueNm), 0.01)

        val solvedRpm = com.example.domain.EnginePowerSolver.solveRpm(watts, torqueNm)!!
        org.junit.Assert.assertEquals(5252.0, solvedRpm, 0.01)
    }
}
