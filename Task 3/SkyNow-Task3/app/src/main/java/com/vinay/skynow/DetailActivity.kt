package com.vinay.skynow

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.button.MaterialButton
import com.vinay.skynow.data.DayForecast
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {

    private lateinit var viewModel: DetailViewModel
    private lateinit var city: City
    private var useCelsius = true

    private lateinit var forecastContainer: LinearLayout
    private lateinit var forecastProgress: View
    private lateinit var tvForecastError: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupEdgeToEdge(darkNavigationBar = true)
        setContentView(R.layout.activity_detail)

        findViewById<View>(R.id.detailContent).applySystemBarInsets(top = true, bottom = true)

        val receivedCity = IntentCompat.getSerializableExtra(intent, EXTRA_CITY, City::class.java)
        if (receivedCity == null) {
            finish()
            return
        }
        city = receivedCity
        useCelsius = UnitPrefs.isCelsius(this)

        // ---- Current weather (already known, no network needed) ----
        val style = WeatherStyles.forCode(city.weatherCode, city.isDay)
        findViewById<View>(R.id.detailRoot).setBackgroundResource(style.gradient)
        findViewById<ImageView>(R.id.imgDetailIcon).setImageResource(style.icon)

        findViewById<TextView>(R.id.tvDetailCity).text = city.name
        findViewById<TextView>(R.id.tvDetailRegion).apply {
            text = city.region
            isVisible = city.region.isNotBlank()
        }
        findViewById<TextView>(R.id.tvDetailTemp).text = formatTemp(city.tempC, useCelsius)
        findViewById<TextView>(R.id.tvDetailCondition).text = city.condition
        findViewById<TextView>(R.id.tvFeelsLike).text = formatTemp(city.feelsLikeC, useCelsius)
        findViewById<TextView>(R.id.tvHumidity).text = getString(R.string.humidity_value, city.humidity)
        findViewById<TextView>(R.id.tvWind).text =
            getString(R.string.wind_value, city.windKmh.roundToInt())

        findViewById<MaterialButton>(R.id.btnBack).setOnClickListener { finish() }

        // ---- 5-day forecast (needs the network) ----
        forecastContainer = findViewById(R.id.forecastContainer)
        forecastProgress = findViewById(R.id.forecastProgress)
        tvForecastError = findViewById(R.id.tvForecastError)

        viewModel = ViewModelProvider(this)[DetailViewModel::class.java]
        tvForecastError.setOnClickListener { viewModel.load(city) }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.forecast.collect { renderForecast(it) }
            }
        }
        viewModel.loadIfNeeded(city)
    }

    private fun renderForecast(state: UiState<List<DayForecast>>) {
        forecastProgress.isVisible = state is UiState.Loading
        tvForecastError.isVisible = state is UiState.Error
        forecastContainer.isVisible = state is UiState.Success

        when (state) {
            is UiState.Success -> showDays(state.data)
            is UiState.Error ->
                tvForecastError.text = getString(
                    R.string.forecast_error,
                    state.cause.toUserMessage(this)
                )
            else -> Unit
        }
    }

    private fun showDays(days: List<DayForecast>) {
        forecastContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)

        days.forEachIndexed { index, day ->
            val row = inflater.inflate(R.layout.item_forecast, forecastContainer, false)
            val style = WeatherStyles.forCode(day.weatherCode, isDay = true)

            row.findViewById<TextView>(R.id.tvDay).text = dayLabel(day.date, index)
            row.findViewById<ImageView>(R.id.imgForecast).setImageResource(style.icon)
            row.findViewById<TextView>(R.id.tvRange).text = getString(
                R.string.temp_range,
                formatTempShort(day.maxC, useCelsius),
                formatTempShort(day.minC, useCelsius)
            )
            forecastContainer.addView(row)
        }
    }

    /** "2026-12-21" -> "Monday" (the first row is called "Today"). */
    private fun dayLabel(date: String, index: Int): String {
        if (index == 0) return getString(R.string.today)
        return try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)
            if (parsed == null) date else SimpleDateFormat("EEEE", Locale.getDefault()).format(parsed)
        } catch (e: Exception) {
            date
        }
    }

    companion object {
        private const val EXTRA_CITY = "city"

        fun newIntent(context: Context, city: City): Intent =
            Intent(context, DetailActivity::class.java).putExtra(EXTRA_CITY, city)
    }
}
