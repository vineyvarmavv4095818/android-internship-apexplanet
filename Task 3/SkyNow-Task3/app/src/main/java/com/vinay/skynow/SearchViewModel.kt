package com.vinay.skynow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vinay.skynow.data.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Search tab logic: waits until the user stops typing (debounce), finds the
 * matching places, then loads the weather for each of them.
 */
class SearchViewModel : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<City>>>(UiState.Idle)
    val state: StateFlow<UiState<List<City>>> = _state.asStateFlow()

    /** Last text typed by the user (used to restore the box after a tab switch). */
    var query: String = ""
        private set

    private var searchJob: Job? = null

    /** Called on every key press. Searches 0.5 s after the user stops typing. */
    fun onQueryChanged(text: String) {
        query = text
        searchJob?.cancel()          // a newer key press cancels the older search
        val term = text.trim()
        if (term.length < MIN_CHARS) {
            _state.value = UiState.Idle
            return
        }
        searchJob = viewModelScope.launch {
            delay(DEBOUNCE_MS)
            runSearch(term)
        }
    }

    /** Called when the user presses the search key on the keyboard (no waiting). */
    fun searchNow() {
        val term = query.trim()
        if (term.length < MIN_CHARS) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch { runSearch(term) }
    }

    fun retry() = searchNow()

    private suspend fun runSearch(term: String) {
        _state.value = UiState.Loading
        _state.value = try {
            val places = WeatherRepository.searchPlaces(term)
            if (places.isEmpty()) {
                UiState.Success(emptyList<City>())
            } else {
                UiState.Success(WeatherRepository.getCities(places).cities)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(e)
        }
    }

    private companion object {
        const val MIN_CHARS = 2
        const val DEBOUNCE_MS = 500L
    }
}
