package com.example.myfirstnativeapp.ui

import com.example.myfirstnativeapp.data.DataError

/**
 * What a screen can be showing, as one type.
 *
 * The tempting alternative is three fields — `isLoading`, `data`, `error` — and it
 * is wrong, because it permits `isLoading = true` **and** `error != null` at the
 * same time, a state no screen can render coherently. A sealed interface makes
 * that combination unrepresentable, and `when` forces every screen to handle every
 * case the compiler knows about.
 *
 * Flutter: ≈ Riverpod's `AsyncValue`, or a `freezed` union. The same pattern you
 * already reach for, with the compiler enforcing exhaustiveness.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>

    data class Success<T>(val data: T) : UiState<T>

    data class Error(val error: DataError) : UiState<Nothing>
}
