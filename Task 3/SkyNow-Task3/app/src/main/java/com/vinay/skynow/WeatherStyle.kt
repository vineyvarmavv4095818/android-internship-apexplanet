package com.vinay.skynow

import androidx.annotation.DrawableRes

/** Gradient + icon used to visualise a weather condition. */
data class WeatherStyle(
    @DrawableRes val gradient: Int,
    @DrawableRes val icon: Int
)

object WeatherStyles {
    fun forCode(code: Int, isDay: Boolean): WeatherStyle =
        when (WeatherCodes.kind(code, isDay)) {
            WeatherKind.SUNNY -> WeatherStyle(R.drawable.bg_weather_sunny, R.drawable.ic_weather_sunny)
            WeatherKind.CLOUDY -> WeatherStyle(R.drawable.bg_weather_cloudy, R.drawable.ic_weather_cloudy)
            WeatherKind.HAZY -> WeatherStyle(R.drawable.bg_weather_hazy, R.drawable.ic_weather_hazy)
            WeatherKind.HUMID -> WeatherStyle(R.drawable.bg_weather_humid, R.drawable.ic_weather_humid)
            WeatherKind.CLEAR -> WeatherStyle(R.drawable.bg_weather_clear, R.drawable.ic_weather_clear)
        }
}
