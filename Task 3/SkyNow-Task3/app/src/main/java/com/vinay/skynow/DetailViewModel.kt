package com.vinay.skynow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vinay.skynow.data.DayForecast
import com.vinay.skynow.data.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Loads the 5-day forecast for the city opened on the Detail screen. */
class DetailViewModel : ViewModel() {

    private val _forecast = MutableStateFlow<UiState<List<DayForecast>>>(UiState.Idle)
    val forecast: StateFlow<UiState<List<DayForecast>>> = _forecast.asStateFlow()

    fun loadIfNeeded(city: City) {
        if (_forecast.value is UiState.Idle) load(city)
    }

    fun load(city: City) {
        if (_forecast.value is UiState.Loading) return
        _forecast.value = UiState.Loading
        viewModelScope.launch {
            _forecast.value = try {
                UiState.Success(WeatherRepository.getDailyForecast(city))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e)
            }
        }
    }
}
