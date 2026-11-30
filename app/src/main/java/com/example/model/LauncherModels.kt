package com.example.model

import androidx.annotation.StringRes
import com.example.R
import java.util.Locale

enum class AppLanguage(
    val code: String,
    val nativeLabel: String
) {
    SYSTEM("system", "System"),
    ENGLISH("en", "English"),
    VIETNAMESE("vi", "Tiếng Việt"),
    JAPANESE("ja", "日本語"),
    KOREAN("ko", "한국어"),
    CHINESE("zh-CN", "简体中文"),
    FRENCH("fr", "Français"),
    SPANISH("es", "Español");

    fun toLocale(systemLocale: Locale = Locale.getDefault()): Locale = when (this) {
        SYSTEM -> systemLocale
        ENGLISH -> Locale.ENGLISH
        VIETNAMESE -> Locale("vi")
        JAPANESE -> Locale.JAPANESE
        KOREAN -> Locale.KOREAN
        CHINESE -> Locale.SIMPLIFIED_CHINESE
        FRENCH -> Locale.FRENCH
        SPANISH -> Locale("es")
    }
}

enum class BackdropMode(@StringRes val labelRes: Int) {
    AURORA(R.string.backdrop_aurora),
    OBSIDIAN(R.string.backdrop_obsidian),
    MIDNIGHT_GOLD(R.string.backdrop_dusk),
    SYSTEM_WALLPAPER(R.string.backdrop_wallpaper)
}

enum class AccentTheme(@StringRes val labelRes: Int) {
    CYAN(R.string.accent_cyan),
    DYNAMIC(R.string.accent_dynamic),
    EMERALD(R.string.accent_emerald),
    AMBER(R.string.accent_amber),
    VIOLET(R.string.accent_violet)
}

enum class IconShapeMode(@StringRes val labelRes: Int) {
    SQUIRCLE(R.string.shape_squircle),
    CIRCLE(R.string.shape_circle),
    ROUNDED(R.string.shape_rounded)
}

enum class IconSizeMode(@StringRes val labelRes: Int, val homeSizeDp: Int) {
    COMPACT(R.string.size_compact, 46),
    STANDARD(R.string.size_standard, 54),
    LARGE(R.string.size_large, 62)
}

enum class SwipeDownAction(@StringRes val labelRes: Int) {
    SEARCH(R.string.gesture_search),
    NOTIFICATIONS(R.string.gesture_notifications),
    NONE(R.string.gesture_none)
}

enum class DoubleTapAction(@StringRes val labelRes: Int) {
    DRAWER(R.string.gesture_drawer),
    SEARCH(R.string.gesture_search),
    FLASHLIGHT(R.string.gesture_flashlight),
    SETTINGS(R.string.gesture_settings),
    NONE(R.string.gesture_none)
}

enum class AppCategory {
    GAMES,
    SOCIAL,
    MEDIA,
    TOOLS,
    OTHER
}

enum class DrawerFilter(@StringRes val labelRes: Int) {
    ALL(R.string.tab_all_apps),
    PINNED(R.string.tab_pinned_apps),
    RECENT(R.string.tab_recent_apps),
    GAMES(R.string.cat_games),
    SOCIAL(R.string.cat_social),
    MEDIA(R.string.cat_media),
    TOOLS(R.string.cat_tools)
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
    val customLabel: String? = null,
    val category: AppCategory = AppCategory.OTHER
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
    val language: AppLanguage = AppLanguage.SYSTEM,
    val backdropMode: BackdropMode = BackdropMode.AURORA,
    val accentTheme: AccentTheme = AccentTheme.CYAN,
    val iconShape: IconShapeMode = IconShapeMode.SQUIRCLE,
    val iconSize: IconSizeMode = IconSizeMode.STANDARD,
    val gridColumns: Int = 4,
    val drawerAsList: Boolean = false,
    val use24HourClock: Boolean = false,
    val showHomeLabels: Boolean = true,
    val showSearchBar: Boolean = true,
    val showBatteryChip: Boolean = true,
    val showGreeting: Boolean = true,
    val swipeDownAction: SwipeDownAction = SwipeDownAction.SEARCH,
    val doubleTapAction: DoubleTapAction = DoubleTapAction.DRAWER,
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
                formatNumber(result)
            }
        } catch (_: Exception) {
            null
        }
    }

    internal fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0 && kotlin.math.abs(value) < 1e12) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.4f", value)
                .trimEnd('0')
                .trimEnd('.')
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

/**
 * Deterministic instant unit converter for search queries like "10 km to mi", "30 c to f", "5 kg in lb".
 */
object UnitConverter {
    private val pattern = Regex(
        """^\s*(-?\d+(?:\.\d+)?)\s*([a-zA-Z]+)(?:\s+(?:to|in|->|=)\s+([a-zA-Z]+))?\s*$"""
    )

    fun evaluate(rawInput: String): String? {
        val match = pattern.matchEntire(rawInput) ?: return null
        val value = match.groupValues[1].toDoubleOrNull() ?: return null
        val from = normalizeUnit(match.groupValues[2].lowercase(Locale.US)) ?: return null
        val explicitTo = match.groupValues[3].takeIf { it.isNotEmpty() }?.let {
            normalizeUnit(it.lowercase(Locale.US))
        }
        if (match.groupValues[3].isNotEmpty() && explicitTo == null) return null

        val target = explicitTo ?: defaultPair(from)
        if (from == target) return null

        val converted = convert(value, from, target) ?: return null
        return "${MathEvaluator.formatNumber(value)} $from = ${MathEvaluator.formatNumber(converted)} $target"
    }

    private fun normalizeUnit(u: String): String? = when (u) {
        "km", "kilometer", "kilometers" -> "km"
        "mi", "mile", "miles" -> "mi"
        "m", "meter", "meters" -> "m"
        "ft", "foot", "feet" -> "ft"
        "cm", "centimeter", "centimeters" -> "cm"
        "in", "inch", "inches" -> "in"
        "kg", "kilogram", "kilograms" -> "kg"
        "lb", "lbs", "pound", "pounds" -> "lb"
        "g", "gram", "grams" -> "g"
        "oz", "ounce", "ounces" -> "oz"
        "c", "celsius" -> "°C"
        "f", "fahrenheit" -> "°F"
        "gb", "gigabyte", "gigabytes" -> "GB"
        "mb", "megabyte", "megabytes" -> "MB"
        "l", "liter", "liters" -> "L"
        "gal", "gallon", "gallons" -> "gal"
        else -> null
    }

    private fun defaultPair(from: String): String = when (from) {
        "km" -> "mi"
        "mi" -> "km"
        "m" -> "ft"
        "ft" -> "m"
        "cm" -> "in"
        "in" -> "cm"
        "kg" -> "lb"
        "lb" -> "kg"
        "g" -> "oz"
        "oz" -> "g"
        "°C" -> "°F"
        "°F" -> "°C"
        "GB" -> "MB"
        "MB" -> "GB"
        "L" -> "gal"
        "gal" -> "L"
        else -> from
    }

    private fun convert(v: Double, from: String, to: String): Double? = when (from to to) {
        "km" to "mi" -> v * 0.621371
        "mi" to "km" -> v / 0.621371
        "m" to "ft" -> v * 3.28084
        "ft" to "m" -> v / 3.28084
        "cm" to "in" -> v / 2.54
        "in" to "cm" -> v * 2.54
        "kg" to "lb" -> v * 2.20462
        "lb" to "kg" -> v / 2.20462
        "g" to "oz" -> v / 28.3495
        "oz" to "g" -> v * 28.3495
        "°C" to "°F" -> (v * 9.0 / 5.0) + 32.0
        "°F" to "°C" -> (v - 32.0) * 5.0 / 9.0
        "GB" to "MB" -> v * 1024.0
        "MB" to "GB" -> v / 1024.0
        "L" to "gal" -> v * 0.264172
        "gal" to "L" -> v / 0.264172
        else -> null
    }
}
