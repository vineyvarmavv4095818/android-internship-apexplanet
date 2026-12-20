package com.vinay.skynow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vinay.skynow.data.CitiesResult
import com.vinay.skynow.data.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Holds the Home screen data. A ViewModel survives screen rotation, so the
 * weather is not downloaded again every time the phone is rotated.
 */
class HomeViewModel : ViewModel() {

    private val _state = MutableStateFlow<UiState<CitiesResult>>(UiState.Idle)
    val state: StateFlow<UiState<CitiesResult>> = _state.asStateFlow()

    private var lastLoadedAt = 0L

    /** Called whenever Home appears: loads the first time, or refreshes if data is old. */
    fun loadIfNeeded() {
        val current = _state.value
        val isStale = System.currentTimeMillis() - lastLoadedAt > STALE_AFTER_MS
        if (current is UiState.Idle || current is UiState.Error || (current is UiState.Success && isStale)) {
            load()
        }
    }

    fun load() {
        if (_state.value is UiState.Loading) return
        val previous = _state.value
        // Keep showing old data while refreshing quietly in the background.
        if (previous !is UiState.Success) _state.value = UiState.Loading

        viewModelScope.launch {
            try {
                val result = WeatherRepository.getCities(WeatherRepository.defaultPlaces)
                lastLoadedAt = System.currentTimeMillis()
                _state.value = UiState.Success(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // A failed background refresh should not wipe data we already have.
                _state.value = if (previous is UiState.Success) previous else UiState.Error(e)
            }
        }
    }

    private companion object {
        const val STALE_AFTER_MS = 10 * 60 * 1000L   // 10 minutes
    }
}
