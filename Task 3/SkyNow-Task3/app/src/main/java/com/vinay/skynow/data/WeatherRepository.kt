package com.vinay.skynow.data

import com.vinay.skynow.City
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/** A place we can ask the weather for (a name plus coordinates). */
data class Place(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double
)

/** One row of the multi-day forecast. */
data class DayForecast(
    val date: String,          // "2026-12-21"
    val weatherCode: Int,
    val maxC: Double,
    val minC: Double
)

/** Result of loading several cities at once. */
data class CitiesResult(
    val cities: List<City>,
    val failed: Int            // how many cities could not be loaded
)

/**
 * The only class that talks to the API. Screens (via ViewModels) call this and
 * never touch Retrofit directly, so the network code lives in one place.
 *
 * Every function here can throw (no internet, timeout, bad response...).
 * The ViewModels catch those errors and turn them into a friendly message.
 */
object WeatherRepository {

    /** Cities shown on the Home screen. */
    val defaultPlaces = listOf(
        Place("Bhilwara", "Rajasthan, India", 25.3407, 74.6313),
        Place("Jaipur", "Rajasthan, India", 26.9124, 75.7873),
        Place("Delhi", "Delhi, India", 28.6139, 77.2090),
        Place("Mumbai", "Maharashtra, India", 19.0760, 72.8777),
        Place("Udaipur", "Rajasthan, India", 24.5854, 73.7125)
    )

    /** "Jaipur" -> list of matching places (max 5). Empty list = nothing found. */
    suspend fun searchPlaces(query: String): List<Place> {
        val response = ApiClient.geocoding.searchCity(query)
        return response.results.orEmpty().mapNotNull { dto ->
            val name = dto.name
            val lat = dto.latitude
            val lon = dto.longitude
            if (name == null || lat == null || lon == null) {
                null
            } else {
                Place(
                    name = name,
                    region = listOfNotNull(dto.admin1, dto.country).joinToString(", "),
                    latitude = lat,
                    longitude = lon
                )
            }
        }
    }

    /** Current weather for one place. */
    suspend fun getCity(place: Place): City {
        val dto = ApiClient.forecast.getForecast(place.latitude, place.longitude)
        val current = dto.current ?: throw IOException("Weather data missing in response")
        val temperature = current.temperature ?: throw IOException("Temperature missing in response")

        return City(
            name = place.name,
            region = place.region,
            latitude = place.latitude,
            longitude = place.longitude,
            tempC = temperature,
            feelsLikeC = current.apparentTemperature ?: temperature,
            humidity = current.humidity ?: 0,
            windKmh = current.windSpeed ?: 0.0,
            weatherCode = current.weatherCode ?: 0,
            isDay = (current.isDay ?: 1) == 1
        )
    }

    /**
     * Current weather for many places, fetched in parallel (one request per
     * city). If only some cities fail we still return the others; if every
     * single one fails we throw, so the screen can show an error + Retry.
     */
    suspend fun getCities(places: List<Place>): CitiesResult = coroutineScope {
        val results = places
            .map { place -> async { attempt { getCity(place) } } }
            .awaitAll()

        val loaded = results.mapNotNull { it.getOrNull() }
        if (loaded.isEmpty() && results.isNotEmpty()) {
            throw results.first().exceptionOrNull() ?: IOException("Could not load weather")
        }
        CitiesResult(cities = loaded, failed = results.size - loaded.size)
    }

    /** Next 5 days (including today) for the Detail screen. */
    suspend fun getDailyForecast(city: City): List<DayForecast> {
        val dto = ApiClient.forecast.getForecast(
            latitude = city.latitude,
            longitude = city.longitude,
            current = null,
            daily = DAILY_FIELDS,
            forecastDays = 5
        )
        val daily = dto.daily ?: throw IOException("Forecast missing in response")
        val dates = daily.time.orEmpty()

        return dates.mapIndexedNotNull { i, date ->
            val max = daily.maxTemp?.getOrNull(i)
            val min = daily.minTemp?.getOrNull(i)
            if (max == null || min == null) {
                null
            } else {
                DayForecast(
                    date = date,
                    weatherCode = daily.weatherCode?.getOrNull(i) ?: 0,
                    maxC = max,
                    minC = min
                )
            }
        }
    }

    /** Runs [block] and wraps success/failure, but never swallows coroutine cancellation. */
    private suspend fun <T> attempt(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}
