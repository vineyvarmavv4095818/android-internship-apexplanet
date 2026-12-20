package com.vinay.skynow

import android.content.Context
import kotlin.math.roundToInt

/** Remembers whether the user wants °C or °F (the switch in Settings). */
object UnitPrefs {
    private const val FILE = "skynow_prefs"
    private const val KEY_CELSIUS = "use_celsius"

    fun isCelsius(context: Context): Boolean =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getBoolean(KEY_CELSIUS, true)

    fun setCelsius(context: Context, useCelsius: Boolean) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_CELSIUS, useCelsius)
            .apply()
    }
}

/** 31.6 -> "32°C" (or "89°F" when the user picked Fahrenheit). */
fun formatTemp(celsius: Double, useCelsius: Boolean): String {
    val value = if (useCelsius) celsius else celsius * 9.0 / 5.0 + 32.0
    return "${value.roundToInt()}°${if (useCelsius) "C" else "F"}"
}

/** Same as formatTemp but without the unit letter, e.g. "32°". Used for min/max ranges. */
fun formatTempShort(celsius: Double, useCelsius: Boolean): String {
    val value = if (useCelsius) celsius else celsius * 9.0 / 5.0 + 32.0
    return "${value.roundToInt()}°"
}
