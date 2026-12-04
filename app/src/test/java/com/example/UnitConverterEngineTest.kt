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
}
