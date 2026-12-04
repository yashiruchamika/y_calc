package com.example.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleMode {
    DEG,
    RAD,
}

enum class EvalError {
    DIVIDE_BY_ZERO,
    SYNTAX,
    DOMAIN,
    OVERFLOW,
}

sealed interface EvalResult {
    data object Empty : EvalResult
    data class Success(
        val rawValue: Double,
        val displayFormatted: String,
        val plainValue: String,
    ) : EvalResult

    data class Error(val error: EvalError) : EvalResult
}

object CalculatorEngine {

    private val roundingContext = MathContext(12, RoundingMode.HALF_UP)

    fun evaluate(expression: String, angleMode: AngleMode = AngleMode.DEG): EvalResult {
        val cleaned = expression.trim()
        if (cleaned.isEmpty()) return EvalResult.Empty

        return try {
            val tokens = tokenize(cleaned)
            if (tokens.isEmpty()) return EvalResult.Empty

            val parser = Parser(tokens, angleMode)
            val result = parser.parseExpression()
            if (parser.hasRemaining()) {
                return EvalResult.Error(EvalError.SYNTAX)
            }
            if (result.isNaN()) {
                return EvalResult.Error(EvalError.DOMAIN)
            }
            if (result.isInfinite()) {
                return EvalResult.Error(EvalError.OVERFLOW)
            }

            val normalized = normalizeZero(result)
            val plain = formatPlain(normalized)
            val display = formatDisplay(plain)
            EvalResult.Success(
                rawValue = normalized,
                displayFormatted = display,
                plainValue = plain,
            )
        } catch (e: DivideByZeroException) {
            EvalResult.Error(EvalError.DIVIDE_BY_ZERO)
        } catch (e: DomainException) {
            EvalResult.Error(EvalError.DOMAIN)
        } catch (e: OverflowException) {
            EvalResult.Error(EvalError.OVERFLOW)
        } catch (e: SyntaxException) {
            EvalResult.Error(EvalError.SYNTAX)
        }
    }

    /**
     * Evaluates an incomplete expression gracefully for live preview by ignoring trailing
     * operators and auto-closing open parentheses.
     */
    fun evaluatePreview(expression: String, angleMode: AngleMode = AngleMode.DEG): EvalResult {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) return EvalResult.Empty

        // Strip trailing binary operators so typing "5 +" keeps preview quiet rather than flashing Syntax Error
        val sanitized = trimmed.trimEnd { it in setOf('+', '−', '-', '×', '*', '÷', '/', '^', '(') }
        if (sanitized.isEmpty()) return EvalResult.Empty

        // Only show live preview when expression actually contains an operator, function, constant, or percent
        val hasOperation = sanitized.any {
            it in setOf('+', '−', '-', '×', '*', '÷', '/', '^', '%', '!', 'π', 'e', '(', '√')
        } || Regex("[a-zA-Z]").containsMatchIn(sanitized.replace("E", ""))
        if (!hasOperation) return EvalResult.Empty

        val openCount = sanitized.count { it == '(' }
        val closeCount = sanitized.count { it == ')' }
        val autoClosed = if (openCount > closeCount) {
            sanitized + ")".repeat(openCount - closeCount)
        } else {
            sanitized
        }

        return evaluate(autoClosed, angleMode)
    }

    fun formatPlain(value: Double): String {
        val clean = normalizeZero(value)
        if (clean == 0.0) return "0"

        val absVal = abs(clean)
        if (absVal >= 1e12 || absVal < 1e-9) {
            val bd = BigDecimal.valueOf(clean).round(MathContext(9, RoundingMode.HALF_UP)).stripTrailingZeros()
            return bd.toString()
        }

        val bd = BigDecimal.valueOf(clean)
            .round(roundingContext)
            .stripTrailingZeros()
        val plain = bd.toPlainString()
        return if (plain == "-0") "0" else plain
    }

    fun formatDisplay(plainValue: String): String {
        if (plainValue.contains('E') || plainValue.contains('e')) {
            return plainValue
        }
        val parts = plainValue.split('.')
        val integerPart = parts[0]
        val sign = if (integerPart.startsWith("-")) "-" else ""
        val digits = integerPart.removePrefix("-")

        val symbols = DecimalFormatSymbols(Locale.US)
        val groupedInt = if (digits.length > 3) {
            val formatter = DecimalFormat("#,###", symbols)
            formatter.format(digits.toBigInteger())
        } else {
            digits
        }

        return if (parts.size == 2) {
            "$sign$groupedInt.${parts[1]}"
        } else {
            "$sign$groupedInt"
        }
    }

    private fun normalizeZero(value: Double): Double {
        return if (abs(value) < 1e-14) 0.0 else value
    }

    private class DivideByZeroException : RuntimeException()
    private class DomainException : RuntimeException()
    private class OverflowException : RuntimeException()
    private class SyntaxException : RuntimeException()

    private sealed interface Token {
        data class Number(val value: Double) : Token
        data class Constant(val value: Double) : Token
        data class Function(val name: String) : Token
        data class Operator(val symbol: Char) : Token
        data object LeftParen : Token
        data object RightParen : Token
        data object Percent : Token
        data object Factorial : Token
    }

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        val n = input.length

        while (i < n) {
            val ch = input[i]
            when {
                ch.isWhitespace() || ch == ',' -> {
                    i++
                }
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var hasDot = ch == '.'
                    i++
                    while (i < n) {
                        val c = input[i]
                        if (c.isDigit()) {
                            i++
                        } else if (c == '.' && !hasDot) {
                            hasDot = true
                            i++
                        } else if ((c == 'E' || c == 'e') && i + 1 < n &&
                            (input[i + 1].isDigit() || input[i + 1] == '+' || input[i + 1] == '-')
                        ) {
                            i++
                            if (input[i] == '+' || input[i] == '-') i++
                        } else {
                            break
                        }
                    }
                    val numStr = input.substring(start, i)
                    val parsed = numStr.toDoubleOrNull() ?: throw SyntaxException()
                    maybeInsertImplicitMultiply(tokens)
                    tokens.add(Token.Number(parsed))
                }
                ch == 'π' -> {
                    maybeInsertImplicitMultiply(tokens)
                    tokens.add(Token.Constant(PI))
                    i++
                }
                ch == 'e' -> {
                    maybeInsertImplicitMultiply(tokens)
                    tokens.add(Token.Constant(Math.E))
                    i++
                }
                ch == '√' -> {
                    maybeInsertImplicitMultiply(tokens)
                    tokens.add(Token.Function("sqrt"))
                    i++
                }
                ch.isLetter() -> {
                    val start = i
                    while (i < n && (input[i].isLetter() || input[i].isDigit() || input[i] == '⁻' || input[i] == '¹')) {
                        i++
                    }
                    val ident = input.substring(start, i)
                    maybeInsertImplicitMultiply(tokens)
                    when (ident) {
                        "sin", "cos", "tan", "asin", "acos", "atan",
                        "sin⁻¹", "cos⁻¹", "tan⁻¹", "ln", "log", "sqrt", "exp" -> {
                            tokens.add(Token.Function(ident))
                        }
                        else -> throw SyntaxException()
                    }
                }
                ch == '(' -> {
                    maybeInsertImplicitMultiply(tokens)
                    tokens.add(Token.LeftParen)
                    i++
                }
                ch == ')' -> {
                    tokens.add(Token.RightParen)
                    i++
                }
                ch == '%' -> {
                    tokens.add(Token.Percent)
                    i++
                }
                ch == '!' -> {
                    tokens.add(Token.Factorial)
                    i++
                }
                ch in setOf('+', '−', '-', '×', '*', '÷', '/', '^') -> {
                    val normalizedOp = when (ch) {
                        '−' -> '-'
                        '×' -> '*'
                        '÷' -> '/'
                        else -> ch
                    }
                    tokens.add(Token.Operator(normalizedOp))
                    i++
                }
                else -> throw SyntaxException()
            }
        }
        return tokens
    }

    private fun maybeInsertImplicitMultiply(tokens: MutableList<Token>) {
        val last = tokens.lastOrNull() ?: return
        if (last is Token.Number ||
            last is Token.Constant ||
            last is Token.RightParen ||
            last is Token.Percent ||
            last is Token.Factorial
        ) {
            tokens.add(Token.Operator('*'))
        }
    }

    private data class TermValue(val value: Double, val isSimplePercent: Boolean = false)

    private class Parser(
        private val tokens: List<Token>,
        private val angleMode: AngleMode,
    ) {
        private var pos = 0

        fun hasRemaining(): Boolean = pos < tokens.size

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double = parseAddSub()

        private fun parseAddSub(): Double {
            var left = parseMulDiv()
            while (true) {
                val tok = peek()
                if (tok is Token.Operator && (tok.symbol == '+' || tok.symbol == '-')) {
                    consume()
                    val right = parseMulDivWithPercentInfo()
                    left = if (right.isSimplePercent) {
                        // Contextual percentage: e.g. 200 + 10% = 220, 200 - 15% = 170
                        val delta = left.value * right.value
                        val newVal = if (tok.symbol == '+') left.value + delta else left.value - delta
                        TermValue(newVal, isSimplePercent = false)
                    } else {
                        val newVal = if (tok.symbol == '+') left.value + right.value else left.value - right.value
                        TermValue(newVal, isSimplePercent = false)
                    }
                } else {
                    break
                }
            }
            return left.value
        }

        private fun parseMulDiv(): TermValue = parseMulDivWithPercentInfo()

        private fun parseMulDivWithPercentInfo(): TermValue {
            var left = parsePowerWithPercentInfo()
            while (true) {
                val tok = peek()
                if (tok is Token.Operator && (tok.symbol == '*' || tok.symbol == '/')) {
                    consume()
                    val right = parsePowerWithPercentInfo()
                    val newVal = if (tok.symbol == '*') {
                        left.value * right.value
                    } else {
                        if (right.value == 0.0) throw DivideByZeroException()
                        left.value / right.value
                    }
                    left = TermValue(newVal, isSimplePercent = false)
                } else {
                    break
                }
            }
            return left
        }

        private fun parsePowerWithPercentInfo(): TermValue {
            val base = parseUnaryWithPercentInfo()
            val tok = peek()
            return if (tok is Token.Operator && tok.symbol == '^') {
                consume()
                val exponent = parsePowerWithPercentInfo()
                val res = base.value.pow(exponent.value)
                if (res.isNaN()) throw DomainException()
                if (res.isInfinite()) throw OverflowException()
                TermValue(res, isSimplePercent = false)
            } else {
                base
            }
        }

        private fun parseUnaryWithPercentInfo(): TermValue {
            val tok = peek()
            if (tok is Token.Operator && (tok.symbol == '+' || tok.symbol == '-')) {
                consume()
                val inner = parseUnaryWithPercentInfo()
                val signed = if (tok.symbol == '-') -inner.value else inner.value
                return TermValue(signed, isSimplePercent = inner.isSimplePercent)
            }
            return parsePostfix()
        }

        private fun parsePostfix(): TermValue {
            var value = parsePrimary()
            var isPercent = false
            while (true) {
                when (peek()) {
                    Token.Percent -> {
                        consume()
                        value /= 100.0
                        isPercent = true
                    }
                    Token.Factorial -> {
                        consume()
                        value = factorial(value)
                        isPercent = false
                    }
                    else -> break
                }
            }
            return TermValue(value, isSimplePercent = isPercent)
        }

        private fun parsePrimary(): Double {
            val tok = peek() ?: throw SyntaxException()
            return when (tok) {
                is Token.Number -> {
                    consume()
                    tok.value
                }
                is Token.Constant -> {
                    consume()
                    tok.value
                }
                is Token.LeftParen -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() != Token.RightParen) throw SyntaxException()
                    consume()
                    inner
                }
                is Token.Function -> {
                    consume()
                    val arg = if (peek() == Token.LeftParen) {
                        consume()
                        val inner = parseExpression()
                        if (peek() != Token.RightParen) throw SyntaxException()
                        consume()
                        inner
                    } else {
                        // Allow e.g. √9 without explicit parens
                        parseUnaryWithPercentInfo().value
                    }
                    applyFunction(tok.name, arg)
                }
                else -> throw SyntaxException()
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            return when (name) {
                "sin" -> {
                    val rad = toRadiansIfNeeded(arg)
                    cleanTrig(sin(rad))
                }
                "cos" -> {
                    val rad = toRadiansIfNeeded(arg)
                    cleanTrig(cos(rad))
                }
                "tan" -> {
                    val rad = toRadiansIfNeeded(arg)
                    if (abs(cos(rad)) < 1e-12) throw DomainException()
                    cleanTrig(tan(rad))
                }
                "asin", "sin⁻¹" -> {
                    if (arg < -1.0 || arg > 1.0) throw DomainException()
                    fromRadiansIfNeeded(asin(arg))
                }
                "acos", "cos⁻¹" -> {
                    if (arg < -1.0 || arg > 1.0) throw DomainException()
                    fromRadiansIfNeeded(acos(arg))
                }
                "atan", "tan⁻¹" -> {
                    fromRadiansIfNeeded(atan(arg))
                }
                "ln" -> {
                    if (arg <= 0.0) throw DomainException()
                    ln(arg)
                }
                "log" -> {
                    if (arg <= 0.0) throw DomainException()
                    log10(arg)
                }
                "sqrt" -> {
                    if (arg < 0.0) throw DomainException()
                    sqrt(arg)
                }
                "exp" -> {
                    val res = exp(arg)
                    if (res.isInfinite()) throw OverflowException()
                    res
                }
                else -> throw SyntaxException()
            }
        }

        private fun toRadiansIfNeeded(value: Double): Double {
            return if (angleMode == AngleMode.DEG) Math.toRadians(value) else value
        }

        private fun fromRadiansIfNeeded(radians: Double): Double {
            return if (angleMode == AngleMode.DEG) Math.toDegrees(radians) else radians
        }

        private fun cleanTrig(value: Double): Double {
            return if (abs(value) < 1e-12) 0.0 else value
        }

        private fun factorial(n: Double): Double {
            if (n < 0.0 || n != kotlin.math.floor(n)) throw DomainException()
            if (n > 170.0) throw OverflowException()
            var acc = 1.0
            for (k in 2..n.toInt()) {
                acc *= k.toDouble()
            }
            if (acc.isInfinite()) throw OverflowException()
            return acc
        }
    }
}
