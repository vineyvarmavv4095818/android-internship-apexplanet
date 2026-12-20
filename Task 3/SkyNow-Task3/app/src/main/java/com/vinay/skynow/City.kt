package com.vinay.skynow

import java.io.Serializable

/**
 * Weather of one city "right now". Temperatures are always stored in Celsius;
 * they are converted to Fahrenheit only when shown on screen (see formatTemp).
 *
 * Serializable lets us pass the whole object from the list to the Detail screen.
 */
data class City(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val tempC: Double,
    val feelsLikeC: Double,
    val humidity: Int,
    val windKmh: Double,
    val weatherCode: Int,
    val isDay: Boolean
) : Serializable {

    /** Human readable text such as "Partly cloudy". */
    val condition: String
        get() = WeatherCodes.label(weatherCode, isDay)
}
