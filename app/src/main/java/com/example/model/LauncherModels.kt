package com.example.model

enum class BackdropMode(val title: String, val subtitle: String) {
    AURORA("ML Aurora", "Signature deep cosmic silk"),
    OBSIDIAN("Obsidian Glass", "Pure dark gradient focus"),
    MIDNIGHT_GOLD("Midnight Dusk", "Warm slate atmospheric"),
    SYSTEM_WALLPAPER("Phone Wallpaper", "Shows your device wallpaper")
}

enum class AccentTheme(val title: String) {
    CYAN("Electric Cyan"),
    DYNAMIC("Material You"),
    EMERALD("Studio Mint"),
    AMBER("Solar Amber"),
    VIOLET("Nebula Violet")
}

enum class IconShapeMode(val title: String) {
    SQUIRCLE("Squircle"),
    CIRCLE("Circle"),
    ROUNDED("Rounded")
}

enum class DrawerFilter(val title: String) {
    ALL("All"),
    PINNED("Pinned"),
    RECENT("Recent")
}

enum class LauncherOverlay {
    HOME,
    DRAWER,
    SEARCH,
    SETTINGS
}

data class AppItem(
    val packageName: String,
    val activityName: String,
    val label: String,
    val customLabel: String? = null
) {
    val componentKey: String get() = "$packageName/$activityName"
    val displayName: String get() = customLabel?.takeIf { it.isNotBlank() } ?: label
    val indexChar: Char
        get() {
            val first = displayName.trim().firstOrNull()?.uppercaseChar() ?: '#'
            return if (first in 'A'..'Z') first else '#'
        }
}

data class AppFolder(
    val id: String,
    val name: String,
    val appKeys: List<String>
)

data class LauncherSettings(
    val backdropMode: BackdropMode = BackdropMode.AURORA,
    val accentTheme: AccentTheme = AccentTheme.CYAN,
    val iconShape: IconShapeMode = IconShapeMode.SQUIRCLE,
    val gridColumns: Int = 4,
    val drawerAsList: Boolean = false,
    val use24HourClock: Boolean = false,
    val showHomeLabels: Boolean = true,
    val showSearchBar: Boolean = true,
    val showBatteryChip: Boolean = true,
    val darkTheme: Boolean = true
)

data class DeviceTelemetry(
    val ramUsedMb: Long = 0L,
    val ramTotalMb: Long = 1L,
    val storageUsedGb: Float = 0f,
    val storageTotalGb: Float = 1f,
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isTorchAvailable: Boolean = false,
    val isTorchOn: Boolean = false
)

/**
 * Evaluates simple math expressions typed into the launcher search bar
 * (supports +, -, *, /, %, parentheses, and decimals).
 */
object MathEvaluator {
    fun evaluate(rawInput: String): String? {
        val expr = rawInput.replace(" ", "").replace("×", "*").replace("÷", "/")
        if (expr.isEmpty()) return null
        if (!expr.any { it in charArrayOf('+', '-', '*', '/', '%') }) return null
        if (expr.any { it !in "0123456789.+-*/%()" }) return null

        return try {
            val parser = Parser(expr)
            val result = parser.parseExpression()
            if (parser.pos != expr.length || result.isNaN() || result.isInfinite()) {
                null
            } else {
                if (result % 1.0 == 0.0 && kotlin.math.abs(result) < 1e12) {
                    result.toLong().toString()
                } else {
                    String.format(java.util.Locale.US, "%.4f", result)
                        .trimEnd('0')
                        .trimEnd('.')
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private class Parser(private val s: String) {
        var pos = 0

        fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; x += parseTerm() }
                    '-' -> { pos++; x -= parseTerm() }
                    else -> return x
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> { pos++; x *= parseFactor() }
                    '/' -> {
                        pos++
                        val d = parseFactor()
                        if (d == 0.0) throw ArithmeticException("Division by zero")
                        x /= d
                    }
                    '%' -> {
                        pos++
                        val d = parseFactor()
                        if (d == 0.0) throw ArithmeticException("Modulo by zero")
                        x %= d
                    }
                    else -> return x
                }
            }
            return x
        }

        private fun parseFactor(): Double {
            if (pos < s.length && s[pos] == '+') {
                pos++
                return parseFactor()
            }
            if (pos < s.length && s[pos] == '-') {
                pos++
                return -parseFactor()
            }
            if (pos < s.length && s[pos] == '(') {
                pos++
                val x = parseExpression()
                if (pos >= s.length || s[pos] != ')') throw IllegalArgumentException("Missing )")
                pos++
                return x
            }
            val start = pos
            var hasDot = false
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) {
                if (s[pos] == '.') {
                    if (hasDot) throw IllegalArgumentException("Multiple dots")
                    hasDot = true
                }
                pos++
            }
            if (start == pos) throw IllegalArgumentException("Unexpected token")
            return s.substring(start, pos).toDouble()
        }
    }
}
