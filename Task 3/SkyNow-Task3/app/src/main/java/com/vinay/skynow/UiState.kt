package com.vinay.skynow

/**
 * Every screen that loads data from the internet is always in exactly one of
 * these four states. The screen simply draws whichever state it is given:
 *
 *  Idle     -> nothing requested yet
 *  Loading  -> show the spinner
 *  Success  -> show the data
 *  Error    -> show the error message + Retry button
 */
sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
    data class Error(val cause: Throwable) : UiState<Nothing>
}
