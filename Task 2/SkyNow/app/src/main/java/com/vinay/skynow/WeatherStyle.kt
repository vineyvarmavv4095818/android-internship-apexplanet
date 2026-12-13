package com.vinay.skynow

import androidx.annotation.DrawableRes

/** Gradient + icon used to visualise a weather condition. */
data class WeatherStyle(
    @DrawableRes val gradient: Int,
    @DrawableRes val icon: Int
)

object WeatherStyles {
    fun forCondition(condition: String?): WeatherStyle =
        when (condition?.trim()?.lowercase()) {
            "sunny" -> WeatherStyle(R.drawable.bg_weather_sunny, R.drawable.ic_weather_sunny)
            "cloudy" -> WeatherStyle(R.drawable.bg_weather_cloudy, R.drawable.ic_weather_cloudy)
            "hazy" -> WeatherStyle(R.drawable.bg_weather_hazy, R.drawable.ic_weather_hazy)
            "humid" -> WeatherStyle(R.drawable.bg_weather_humid, R.drawable.ic_weather_humid)
            "clear" -> WeatherStyle(R.drawable.bg_weather_clear, R.drawable.ic_weather_clear)
            else -> WeatherStyle(R.drawable.bg_weather_clear, R.drawable.ic_weather_cloudy)
        }
}
