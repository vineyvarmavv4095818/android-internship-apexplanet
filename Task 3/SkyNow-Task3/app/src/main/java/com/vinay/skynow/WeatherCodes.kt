package com.vinay.skynow

/** The look we use for a weather condition (picks the gradient + icon). */
enum class WeatherKind { SUNNY, CLEAR, CLOUDY, HAZY, HUMID }

/**
 * Open-Meteo describes the weather with a number called the WMO weather code
 * (0 = clear sky, 61 = rain, 95 = thunderstorm ...). This file translates that
 * number into a label and into one of our five visual styles.
 */
object WeatherCodes {

    fun label(code: Int, isDay: Boolean): String = when (code) {
        0 -> if (isDay) "Sunny" else "Clear"
        1 -> if (isDay) "Mostly sunny" else "Mostly clear"
        2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Drizzle"
        56, 57 -> "Freezing drizzle"
        61 -> "Light rain"
        63 -> "Rain"
        65 -> "Heavy rain"
        66, 67 -> "Freezing rain"
        71 -> "Light snow"
        73 -> "Snow"
        75 -> "Heavy snow"
        77 -> "Snow grains"
        80 -> "Light showers"
        81 -> "Showers"
        82 -> "Heavy showers"
        85, 86 -> "Snow showers"
        95 -> "Thunderstorm"
        96, 99 -> "Thunderstorm with hail"
        else -> "Unknown"
    }

    fun kind(code: Int, isDay: Boolean): WeatherKind = when (code) {
        0, 1 -> if (isDay) WeatherKind.SUNNY else WeatherKind.CLEAR
        2, 3 -> WeatherKind.CLOUDY
        45, 48 -> WeatherKind.HAZY
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherKind.HUMID
        71, 73, 75, 77, 85, 86, 95, 96, 99 -> WeatherKind.CLOUDY
        else -> WeatherKind.CLEAR
    }
}
