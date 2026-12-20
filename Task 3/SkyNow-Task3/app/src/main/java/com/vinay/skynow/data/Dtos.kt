package com.vinay.skynow.data

import com.google.gson.annotations.SerializedName

/*
 * DTO = Data Transfer Object.
 * These classes mirror the JSON that the Open-Meteo API sends back. Gson turns
 * the JSON text into these objects automatically. Every field is nullable
 * because we never want the app to crash if the server leaves a value out.
 */

// ---- Geocoding API: "Jaipur" -> latitude / longitude -----------------------

data class GeocodingDto(
    val results: List<PlaceDto>?
)

data class PlaceDto(
    val name: String?,
    val latitude: Double?,
    val longitude: Double?,
    val country: String?,
    val admin1: String?
)

// ---- Forecast API: latitude / longitude -> weather -------------------------

data class ForecastDto(
    val current: CurrentDto?,
    val daily: DailyDto?
)

data class CurrentDto(
    @SerializedName("temperature_2m") val temperature: Double?,
    @SerializedName("apparent_temperature") val apparentTemperature: Double?,
    @SerializedName("relative_humidity_2m") val humidity: Int?,
    @SerializedName("wind_speed_10m") val windSpeed: Double?,
    @SerializedName("weather_code") val weatherCode: Int?,
    @SerializedName("is_day") val isDay: Int?
)

data class DailyDto(
    val time: List<String>?,
    @SerializedName("weather_code") val weatherCode: List<Int?>?,
    @SerializedName("temperature_2m_max") val maxTemp: List<Double?>?,
    @SerializedName("temperature_2m_min") val minTemp: List<Double?>?
)
