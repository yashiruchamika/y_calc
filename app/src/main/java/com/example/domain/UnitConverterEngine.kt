package com.example.domain

enum class UnitCategory(
    val displayName: String,
    val supportsNegative: Boolean = false,
) {
    LENGTH("Length"),
    MASS("Weight"),
    TEMPERATURE("Temp", supportsNegative = true),
    AREA("Area"),
    VOLUME("Volume"),
    SPEED("Speed"),
    TIME("Time"),
    DATA("Data"),
    ENERGY("Energy"),
    POWER("Power"),
    TORQUE("Torque"),
    RPM("RPM"),
    PRESSURE("Pressure"),
}

data class MeasureUnit(
    val id: String,
    val name: String,
    val symbol: String,
    val category: UnitCategory,
    val toBase: (Double) -> Double,
    val fromBase: (Double) -> Double,
)

data class UnitConversionOutput(
    val rawValue: Double,
    val plainValue: String,
    val formattedValue: String,
)

object UnitConverterEngine {

    private fun linear(
        id: String,
        name: String,
        symbol: String,
        category: UnitCategory,
        factorToBase: Double,
    ): MeasureUnit = MeasureUnit(
        id = id,
        name = name,
        symbol = symbol,
        category = category,
        toBase = { it * factorToBase },
        fromBase = { it / factorToBase },
    )

    val allUnits: List<MeasureUnit> = listOf(
        // Length (base: meter)
        linear("mm", "Millimeter", "mm", UnitCategory.LENGTH, 0.001),
        linear("cm", "Centimeter", "cm", UnitCategory.LENGTH, 0.01),
        linear("m", "Meter", "m", UnitCategory.LENGTH, 1.0),
        linear("km", "Kilometer", "km", UnitCategory.LENGTH, 1000.0),
        linear("in", "Inch", "in", UnitCategory.LENGTH, 0.0254),
        linear("ft", "Foot", "ft", UnitCategory.LENGTH, 0.3048),
        linear("yd", "Yard", "yd", UnitCategory.LENGTH, 0.9144),
        linear("mi", "Mile", "mi", UnitCategory.LENGTH, 1609.344),
        linear("nmi", "Nautical Mile", "nmi", UnitCategory.LENGTH, 1852.0),

        // Mass / Weight (base: kilogram)
        linear("mg", "Milligram", "mg", UnitCategory.MASS, 1e-6),
        linear("g", "Gram", "g", UnitCategory.MASS, 0.001),
        linear("kg", "Kilogram", "kg", UnitCategory.MASS, 1.0),
        linear("t", "Metric Ton", "t", UnitCategory.MASS, 1000.0),
        linear("oz", "Ounce", "oz", UnitCategory.MASS, 0.028349523125),
        linear("lb", "Pound", "lb", UnitCategory.MASS, 0.45359237),
        linear("st", "Stone", "st", UnitCategory.MASS, 6.35029318),

        // Temperature (base: Celsius)
        MeasureUnit(
            id = "c",
            name = "Celsius",
            symbol = "°C",
            category = UnitCategory.TEMPERATURE,
            toBase = { it },
            fromBase = { it },
        ),
        MeasureUnit(
            id = "f",
            name = "Fahrenheit",
            symbol = "°F",
            category = UnitCategory.TEMPERATURE,
            toBase = { (it - 32.0) * 5.0 / 9.0 },
            fromBase = { it * 9.0 / 5.0 + 32.0 },
        ),
        MeasureUnit(
            id = "k",
            name = "Kelvin",
            symbol = "K",
            category = UnitCategory.TEMPERATURE,
            toBase = { it - 273.15 },
            fromBase = { it + 273.15 },
        ),

        // Area (base: square meter)
        linear("mm2", "Sq. Millimeter", "mm²", UnitCategory.AREA, 1e-6),
        linear("cm2", "Sq. Centimeter", "cm²", UnitCategory.AREA, 1e-4),
        linear("m2", "Sq. Meter", "m²", UnitCategory.AREA, 1.0),
        linear("ha", "Hectare", "ha", UnitCategory.AREA, 10000.0),
        linear("km2", "Sq. Kilometer", "km²", UnitCategory.AREA, 1_000_000.0),
        linear("in2", "Sq. Inch", "in²", UnitCategory.AREA, 0.00064516),
        linear("ft2", "Sq. Foot", "ft²", UnitCategory.AREA, 0.09290304),
        linear("ac", "Acre", "ac", UnitCategory.AREA, 4046.8564224),
        linear("mi2", "Sq. Mile", "mi²", UnitCategory.AREA, 2_589_988.110336),

        // Volume (base: liter)
        linear("ml", "Milliliter", "mL", UnitCategory.VOLUME, 0.001),
        linear("l", "Liter", "L", UnitCategory.VOLUME, 1.0),
        linear("m3", "Cubic Meter", "m³", UnitCategory.VOLUME, 1000.0),
        linear("tsp", "Teaspoon (US)", "tsp", UnitCategory.VOLUME, 0.00492892159375),
        linear("tbsp", "Tablespoon (US)", "tbsp", UnitCategory.VOLUME, 0.01478676478125),
        linear("floz", "Fluid Ounce (US)", "fl oz", UnitCategory.VOLUME, 0.0295735295625),
        linear("cup", "Cup (US)", "cup", UnitCategory.VOLUME, 0.2365882365),
        linear("pt", "Pint (US)", "pt", UnitCategory.VOLUME, 0.473176473),
        linear("qt", "Quart (US)", "qt", UnitCategory.VOLUME, 0.946352946),
        linear("gal", "Gallon (US)", "gal", UnitCategory.VOLUME, 3.785411784),

        // Speed (base: meters per second)
        linear("mps", "Meters / second", "m/s", UnitCategory.SPEED, 1.0),
        linear("kmh", "Kilometers / hour", "km/h", UnitCategory.SPEED, 1.0 / 3.6),
        linear("mph", "Miles / hour", "mph", UnitCategory.SPEED, 0.44704),
        linear("kn", "Knot", "kn", UnitCategory.SPEED, 1852.0 / 3600.0),
        linear("fps", "Feet / second", "ft/s", UnitCategory.SPEED, 0.3048),

        // Time (base: second)
        linear("ms", "Millisecond", "ms", UnitCategory.TIME, 0.001),
        linear("s", "Second", "s", UnitCategory.TIME, 1.0),
        linear("min", "Minute", "min", UnitCategory.TIME, 60.0),
        linear("h", "Hour", "h", UnitCategory.TIME, 3600.0),
        linear("d", "Day", "d", UnitCategory.TIME, 86400.0),
        linear("wk", "Week", "wk", UnitCategory.TIME, 604800.0),
        linear("yr", "Year (365d)", "yr", UnitCategory.TIME, 31_536_000.0),

        // Digital Storage (base: byte)
        linear("bit", "Bit", "b", UnitCategory.DATA, 0.125),
        linear("byte", "Byte", "B", UnitCategory.DATA, 1.0),
        linear("kb", "Kilobyte (10³)", "KB", UnitCategory.DATA, 1_000.0),
        linear("mb", "Megabyte (10⁶)", "MB", UnitCategory.DATA, 1_000_000.0),
        linear("gb", "Gigabyte (10⁹)", "GB", UnitCategory.DATA, 1_000_000_000.0),
        linear("tb", "Terabyte (10¹²)", "TB", UnitCategory.DATA, 1_000_000_000_000.0),
        linear("kib", "Kibibyte (2¹⁰)", "KiB", UnitCategory.DATA, 1024.0),
        linear("mib", "Mebibyte (2²⁰)", "MiB", UnitCategory.DATA, 1_048_576.0),
        linear("gib", "Gibibyte (2³⁰)", "GiB", UnitCategory.DATA, 1_073_741_824.0),

        // Energy (base: joule)
        linear("j", "Joule", "J", UnitCategory.ENERGY, 1.0),
        linear("kj", "Kilojoule", "kJ", UnitCategory.ENERGY, 1000.0),
        linear("cal", "Calorie", "cal", UnitCategory.ENERGY, 4.184),
        linear("kcal", "Kilocalorie", "kcal", UnitCategory.ENERGY, 4184.0),
        linear("wh", "Watt-hour", "Wh", UnitCategory.ENERGY, 3600.0),
        linear("kwh", "Kilowatt-hour", "kWh", UnitCategory.ENERGY, 3_600_000.0),
        linear("btu", "BTU", "BTU", UnitCategory.ENERGY, 1055.05585262),
        linear("hph", "Horsepower-hour", "hp·h", UnitCategory.ENERGY, 2_684_519.5376961727),

        // Power (base: watt)
        linear("w", "Watt", "W", UnitCategory.POWER, 1.0),
        linear("kw", "Kilowatt", "kW", UnitCategory.POWER, 1000.0),
        linear("mw", "Megawatt", "MW", UnitCategory.POWER, 1_000_000.0),
        linear("hp", "Horsepower", "hp", UnitCategory.POWER, 745.6998715822702),
        linear("ps", "Metric Horsepower", "PS", UnitCategory.POWER, 735.49875),
        linear("btuh", "BTU / hour", "BTU/h", UnitCategory.POWER, 1055.05585262 / 3600.0),

        // Torque (base: newton-meter)
        linear("nm", "Newton-meter", "N·m", UnitCategory.TORQUE, 1.0),
        linear("knm", "Kilonewton-meter", "kN·m", UnitCategory.TORQUE, 1000.0),
        linear("lbft", "Pound-foot", "lb·ft", UnitCategory.TORQUE, 1.3558179483314004),
        linear("lbin", "Pound-inch", "lb·in", UnitCategory.TORQUE, 0.1129848290276167),
        linear("kgfm", "Kilogram-force meter", "kgf·m", UnitCategory.TORQUE, 9.80665),

        // Rotational Speed / RPM (base: rpm)
        linear("rpm", "Revolutions / min", "rpm", UnitCategory.RPM, 1.0),
        linear("rps", "Revolutions / sec", "rps", UnitCategory.RPM, 60.0),
        linear("rads", "Radians / sec", "rad/s", UnitCategory.RPM, 30.0 / kotlin.math.PI),
        linear("degs", "Degrees / sec", "°/s", UnitCategory.RPM, 1.0 / 6.0),

        // Pressure (base: pascal)
        linear("pa", "Pascal", "Pa", UnitCategory.PRESSURE, 1.0),
        linear("kpa", "Kilopascal", "kPa", UnitCategory.PRESSURE, 1000.0),
        linear("bar", "Bar", "bar", UnitCategory.PRESSURE, 100_000.0),
        linear("psi", "PSI", "psi", UnitCategory.PRESSURE, 6894.757293168),
        linear("atm", "Atmosphere", "atm", UnitCategory.PRESSURE, 101_325.0),
    )

    fun unitsFor(category: UnitCategory): List<MeasureUnit> =
        allUnits.filter { it.category == category }

    fun defaultPair(category: UnitCategory): Pair<MeasureUnit, MeasureUnit> {
        val units = unitsFor(category)
        return when (category) {
            UnitCategory.LENGTH -> units.first { it.id == "m" } to units.first { it.id == "ft" }
            UnitCategory.MASS -> units.first { it.id == "kg" } to units.first { it.id == "lb" }
            UnitCategory.TEMPERATURE -> units.first { it.id == "c" } to units.first { it.id == "f" }
            UnitCategory.AREA -> units.first { it.id == "m2" } to units.first { it.id == "ft2" }
            UnitCategory.VOLUME -> units.first { it.id == "l" } to units.first { it.id == "gal" }
            UnitCategory.SPEED -> units.first { it.id == "kmh" } to units.first { it.id == "mph" }
            UnitCategory.TIME -> units.first { it.id == "h" } to units.first { it.id == "min" }
            UnitCategory.DATA -> units.first { it.id == "gb" } to units.first { it.id == "mb" }
            UnitCategory.ENERGY -> units.first { it.id == "kcal" } to units.first { it.id == "kj" }
            UnitCategory.POWER -> units.first { it.id == "hp" } to units.first { it.id == "kw" }
            UnitCategory.TORQUE -> units.first { it.id == "nm" } to units.first { it.id == "lbft" }
            UnitCategory.RPM -> units.first { it.id == "rpm" } to units.first { it.id == "rads" }
            UnitCategory.PRESSURE -> units.first { it.id == "bar" } to units.first { it.id == "psi" }
        }
    }

    fun convert(value: Double, from: MeasureUnit, to: MeasureUnit): UnitConversionOutput {
        if (value.isNaN() || value.isInfinite()) {
            return UnitConversionOutput(0.0, "0", "0")
        }
        val result = if (from.id == to.id) {
            value
        } else {
            val baseValue = from.toBase(value)
            to.fromBase(baseValue)
        }
        val plain = CalculatorEngine.formatPlain(result)
        val formatted = CalculatorEngine.formatDisplay(plain)
        return UnitConversionOutput(
            rawValue = result,
            plainValue = plain,
            formattedValue = formatted,
        )
    }
}

object EnginePowerSolver {
    private const val TWO_PI_OVER_60 = (2.0 * kotlin.math.PI) / 60.0

    fun solvePowerWatts(torqueNm: Double, rpm: Double): Double {
        return torqueNm * rpm * TWO_PI_OVER_60
    }

    fun solveTorqueNm(powerWatts: Double, rpm: Double): Double? {
        if (rpm == 0.0) return null
        return powerWatts / (rpm * TWO_PI_OVER_60)
    }

    fun solveRpm(powerWatts: Double, torqueNm: Double): Double? {
        if (torqueNm == 0.0) return null
        return powerWatts / (torqueNm * TWO_PI_OVER_60)
    }
}
