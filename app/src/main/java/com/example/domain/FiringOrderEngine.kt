package com.example.domain

import kotlin.math.roundToInt

enum class EngineLayout(
    val displayName: String,
    val shortName: String,
    val supportedCylinders: List<Int>,
) {
    INLINE("Inline", "I", listOf(1, 2, 3, 4, 5, 6, 8)),
    V_TYPE("V-Type", "V", listOf(2, 4, 6, 8, 10, 12)),
    BOXER("Boxer / Flat", "F", listOf(2, 4, 6)),
    W_TYPE("W-Type", "W", listOf(8, 12, 16)),
    RADIAL("Radial", "R", listOf(3, 5, 7, 9)),
}

enum class StrokeCycle(val totalDegrees: Int) {
    FOUR_STROKE(720),
    TWO_STROKE(360),
}

data class FiringStep(
    val stepIndex: Int,
    val cylinderNumber: Int,
    val crankAngleDegrees: Double,
)

data class FiringOrderVariant(
    val id: String,
    val name: String,
    val order: List<Int>,
    val crankDescription: String,
    val firingIntervalsFourStroke: List<Double>? = null,
)

data class FiringOrderResult(
    val layout: EngineLayout,
    val cylinderCount: Int,
    val strokeCycle: StrokeCycle,
    val engineCode: String,
    val variants: List<FiringOrderVariant>,
    val selectedVariant: FiringOrderVariant,
    val firingIntervalSummary: String,
    val steps: List<FiringStep>,
    val leftBankCylinders: List<Int>,
    val rightBankCylinders: List<Int>,
)

object FiringOrderEngine {

    fun closestSupportedCount(layout: EngineLayout, desired: Int): Int {
        if (desired in layout.supportedCylinders) return desired
        return layout.supportedCylinders.minByOrNull { kotlin.math.abs(it - desired) }
            ?: layout.supportedCylinders.first()
    }

    fun calculate(
        layout: EngineLayout,
        cylinderCount: Int,
        strokeCycle: StrokeCycle = StrokeCycle.FOUR_STROKE,
        variantId: String? = null,
    ): FiringOrderResult {
        val count = closestSupportedCount(layout, cylinderCount)
        val variants = variantsFor(layout, count, strokeCycle)
        val selected = variants.firstOrNull { it.id == variantId } ?: variants.first()

        val steps = buildSteps(selected, count, strokeCycle)
        val intervalSummary = buildIntervalSummary(selected, count, strokeCycle)
        val (leftBank, rightBank) = splitBanks(layout, count)

        return FiringOrderResult(
            layout = layout,
            cylinderCount = count,
            strokeCycle = strokeCycle,
            engineCode = "${layout.shortName}$count",
            variants = variants,
            selectedVariant = selected,
            firingIntervalSummary = intervalSummary,
            steps = steps,
            leftBankCylinders = leftBank,
            rightBankCylinders = rightBank,
        )
    }

    private fun variantsFor(
        layout: EngineLayout,
        count: Int,
        strokeCycle: StrokeCycle,
    ): List<FiringOrderVariant> {
        if (strokeCycle == StrokeCycle.TWO_STROKE) {
            return listOf(twoStrokeVariant(layout, count))
        }
        return when (layout) {
            EngineLayout.INLINE -> when (count) {
                1 -> listOf(
                    FiringOrderVariant("i1", "Single Cylinder", listOf(1), "360° crank • 1 power stroke / 2 revs"),
                )
                2 -> listOf(
                    FiringOrderVariant("i2_360", "360° Even-Fire", listOf(1, 2), "360° parallel crank • Even 360° interval"),
                    FiringOrderVariant(
                        "i2_270",
                        "270° Cross-Plane",
                        listOf(1, 2),
                        "270° crank • V-Twin feel (270° / 450°)",
                        listOf(270.0, 450.0),
                    ),
                )
                3 -> listOf(
                    FiringOrderVariant("i3_123", "Standard (1-2-3)", listOf(1, 2, 3), "120° crankpins • Even 240° interval"),
                    FiringOrderVariant("i3_132", "Reverse (1-3-2)", listOf(1, 3, 2), "120° crankpins • Even 240° interval"),
                )
                4 -> listOf(
                    FiringOrderVariant("i4_1342", "Standard (1-3-4-2)", listOf(1, 3, 4, 2), "180° flat-plane crank • Even 180° interval"),
                    FiringOrderVariant("i4_1243", "Alternate (1-2-4-3)", listOf(1, 2, 4, 3), "180° flat-plane crank • Classic UK/Ford"),
                )
                5 -> listOf(
                    FiringOrderVariant("i5", "Standard (1-2-4-5-3)", listOf(1, 2, 4, 5, 3), "72° crankpins • Even 144° interval"),
                )
                6 -> listOf(
                    FiringOrderVariant("i6_153624", "Standard (1-5-3-6-2-4)", listOf(1, 5, 3, 6, 2, 4), "120° crank • Naturally balanced 120° interval"),
                    FiringOrderVariant("i6_142635", "Alternate (1-4-2-6-3-5)", listOf(1, 4, 2, 6, 3, 5), "120° crank • Heavy-duty / marine I6"),
                )
                8 -> listOf(
                    FiringOrderVariant("i8_16258374", "Standard (1-6-2-5-8-3-7-4)", listOf(1, 6, 2, 5, 8, 3, 7, 4), "90° split-plane crank • Even 90° interval"),
                    FiringOrderVariant("i8_14738526", "Alternate (1-4-7-3-8-5-2-6)", listOf(1, 4, 7, 3, 8, 5, 2, 6), "90° split-plane crank • Even 90° interval"),
                )
                else -> listOf(FiringOrderVariant("i_gen", "Sequential", (1..count).toList(), "Even firing"))
            }

            EngineLayout.V_TYPE -> when (count) {
                2 -> listOf(
                    FiringOrderVariant("v2_90", "90° V-Twin", listOf(1, 2), "Shared crankpin • 270° / 450° interval", listOf(270.0, 450.0)),
                    FiringOrderVariant("v2_45", "45° V-Twin", listOf(1, 2), "Shared crankpin • 315° / 405° interval", listOf(315.0, 405.0)),
                )
                4 -> listOf(
                    FiringOrderVariant("v4_90", "90° V4 (1-3-2-4)", listOf(1, 3, 2, 4), "90° V-angle • Even 180° interval"),
                    FiringOrderVariant("v4_cross", "Cross-Plane V4 (1-3-4-2)", listOf(1, 3, 4, 2), "180° offset crank • Irregular pulse"),
                )
                6 -> listOf(
                    FiringOrderVariant("v6_123456", "Modern V6 (1-2-3-4-5-6)", listOf(1, 2, 3, 4, 5, 6), "60° V6 split-pin • Even 120° interval"),
                    FiringOrderVariant("v6_165432", "GM 3800 (1-6-5-4-3-2)", listOf(1, 6, 5, 4, 3, 2), "90° V6 split-pin • Even 120° interval"),
                    FiringOrderVariant("v6_142536", "Ford V6 (1-4-2-5-3-6)", listOf(1, 4, 2, 5, 3, 6), "60° V6 • Bank-alternating 120° interval"),
                )
                8 -> listOf(
                    FiringOrderVariant("v8_ls", "GM LS / Modern", listOf(1, 8, 7, 2, 6, 5, 4, 3), "90° cross-plane crank • Even 90° interval"),
                    FiringOrderVariant("v8_sbc", "Classic SBC / Hemi", listOf(1, 8, 4, 3, 6, 5, 7, 2), "90° cross-plane crank • Even 90° interval"),
                    FiringOrderVariant("v8_ford", "Ford Windsor / Coyote", listOf(1, 5, 4, 2, 6, 3, 7, 8), "90° cross-plane crank • Even 90° interval"),
                    FiringOrderVariant("v8_flat", "Flat-Plane V8", listOf(1, 5, 3, 7, 4, 8, 2, 6), "180° flat-plane crank • Dual-I4 harmonic"),
                )
                10 -> listOf(
                    FiringOrderVariant("v10_eu", "Audi / Lamborghini", listOf(1, 6, 5, 10, 2, 7, 3, 8, 4, 9), "90° split-pin crank • Even 72° interval"),
                    FiringOrderVariant("v10_viper", "Dodge Viper", listOf(1, 10, 9, 4, 3, 6, 5, 8, 7, 2), "90° split-pin crank • 54° / 90° alternating"),
                )
                12 -> listOf(
                    FiringOrderVariant("v12_std", "Standard V12", listOf(1, 7, 5, 11, 3, 9, 6, 12, 2, 8, 4, 10), "60° V12 • Dual balanced I6 banks (60°)"),
                    FiringOrderVariant("v12_eu", "European V12", listOf(1, 12, 5, 8, 3, 10, 6, 7, 2, 11, 4, 9), "60° V12 • Opposed bank firing (60°)"),
                )
                else -> listOf(FiringOrderVariant("v_gen", "Standard", (1..count).toList(), "Even firing"))
            }

            EngineLayout.BOXER -> when (count) {
                2 -> listOf(
                    FiringOrderVariant("b2", "Flat-2 (1-2)", listOf(1, 2), "180° opposed crank • Even 360° interval"),
                )
                4 -> listOf(
                    FiringOrderVariant("b4", "Flat-4 (1-3-2-4)", listOf(1, 3, 2, 4), "180° boxer crank • Even 180° interval"),
                )
                6 -> listOf(
                    FiringOrderVariant("b6", "Flat-6 (1-6-2-4-3-5)", listOf(1, 6, 2, 4, 3, 5), "180° boxer crank • Even 120° interval"),
                )
                else -> listOf(FiringOrderVariant("b_gen", "Boxer", (1..count).toList(), "Opposed crank"))
            }

            EngineLayout.W_TYPE -> when (count) {
                8 -> listOf(
                    FiringOrderVariant("w8", "VW W8", listOf(1, 5, 2, 6, 4, 8, 3, 7), "180° flat-plane W8 • Even 90° interval"),
                )
                12 -> listOf(
                    FiringOrderVariant("w12", "VW / Bentley W12", listOf(1, 12, 5, 8, 3, 10, 6, 7, 2, 11, 4, 9), "60° staggered VR6 banks • 60° interval"),
                )
                16 -> listOf(
                    FiringOrderVariant("w16", "Bugatti W16", listOf(1, 14, 9, 4, 7, 12, 15, 6, 13, 8, 3, 16, 11, 2, 5, 10), "45° staggered VR8 banks • 45° interval"),
                )
                else -> listOf(FiringOrderVariant("w_gen", "W-Engine", (1..count).toList(), "Staggered W-crank"))
            }

            EngineLayout.RADIAL -> {
                // Algorithmic 4-stroke odd-cylinder radial firing: all odd cylinders then all even cylinders
                val odds = (1..count step 2).toList()
                val evens = (2..count step 2).toList()
                val order = odds + evens
                val interval = 720.0 / count
                val formattedInterval = formatAngle(interval)
                listOf(
                    FiringOrderVariant(
                        id = "r$count",
                        name = "$count-Cyl Radial",
                        order = order,
                        crankDescription = "Single shared crankpin • Every-other cylinder ($formattedInterval interval)",
                    )
                )
            }
        }
    }

    private fun twoStrokeVariant(layout: EngineLayout, count: Int): FiringOrderVariant {
        val order = when (layout) {
            EngineLayout.INLINE -> when (count) {
                1 -> listOf(1)
                2 -> listOf(1, 2)
                3 -> listOf(1, 2, 3)
                4 -> listOf(1, 3, 2, 4)
                6 -> listOf(1, 5, 3, 6, 2, 4)
                else -> (1..count).toList()
            }
            EngineLayout.RADIAL -> (1..count).toList()
            else -> {
                val left = (1..count step 2).toList()
                val right = (2..count step 2).toList()
                left.zip(right).flatMap { listOf(it.first, it.second) }
            }
        }
        val interval = formatAngle(360.0 / count)
        return FiringOrderVariant(
            id = "2s_${layout.shortName}$count",
            name = "2-Stroke ($interval)",
            order = order,
            crankDescription = "1 power stroke every revolution • $interval firing interval",
        )
    }

    private fun buildSteps(
        variant: FiringOrderVariant,
        count: Int,
        strokeCycle: StrokeCycle,
    ): List<FiringStep> {
        val customIntervals = if (strokeCycle == StrokeCycle.FOUR_STROKE) {
            variant.firingIntervalsFourStroke
        } else {
            null
        }
        val uniformStep = strokeCycle.totalDegrees.toDouble() / count.toDouble()
        var currentAngle = 0.0
        return variant.order.mapIndexed { index, cyl ->
            val step = FiringStep(
                stepIndex = index,
                cylinderNumber = cyl,
                crankAngleDegrees = currentAngle,
            )
            currentAngle += customIntervals?.getOrNull(index) ?: uniformStep
            step
        }
    }

    private fun buildIntervalSummary(
        variant: FiringOrderVariant,
        count: Int,
        strokeCycle: StrokeCycle,
    ): String {
        val custom = if (strokeCycle == StrokeCycle.FOUR_STROKE) variant.firingIntervalsFourStroke else null
        return if (custom != null && custom.isNotEmpty()) {
            custom.joinToString(" / ") { formatAngle(it) }
        } else {
            formatAngle(strokeCycle.totalDegrees.toDouble() / count.toDouble())
        }
    }

    private fun splitBanks(layout: EngineLayout, count: Int): Pair<List<Int>, List<Int>> {
        return when (layout) {
            EngineLayout.INLINE -> (1..count).toList() to emptyList()
            EngineLayout.RADIAL -> (1..count).toList() to emptyList()
            EngineLayout.V_TYPE,
            EngineLayout.BOXER,
            EngineLayout.W_TYPE -> {
                val oddBank = (1..count step 2).toList()
                val evenBank = (2..count step 2).toList()
                oddBank to evenBank
            }
        }
    }

    fun formatAngle(angle: Double): String {
        val rounded = (angle * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) {
            "${rounded.toInt()}°"
        } else {
            "$rounded°"
        }
    }
}
