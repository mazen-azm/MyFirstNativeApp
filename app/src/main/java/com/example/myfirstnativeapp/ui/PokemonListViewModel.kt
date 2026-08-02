package com.example.myfirstnativeapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstnativeapp.data.PokemonRepository
import com.example.myfirstnativeapp.data.asDataError
import com.example.myfirstnativeapp.model.Pokemon
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Loads the first page of Pokémon and exposes it as state.
 *
 * Flutter: `ViewModel` + `StateFlow` ≈ `ChangeNotifier`, or Riverpod's
 * `StateNotifier`. Two things it gives you that you would otherwise arrange
 * yourself:
 *
 * 1. It **survives configuration change**. Rotating the phone destroys the
 *    Activity and rebuilds it, but the same ViewModel instance is handed back — so
 *    rotation does not refetch. In Week 1 `rememberSaveable` solved this for a
 *    search string; it would not have solved it for a network call.
 * 2. `viewModelScope` cancels every coroutine it launched when the ViewModel is
 *    cleared. A screen closed mid-request cannot leak it.
 */
class PokemonListViewModel(
    private val repository: PokemonRepository = PokemonRepository(),
) : ViewModel() {

    // The mutable one stays private; callers get the read-only view. This is the
    // whole reason for the pair: a screen can observe state but cannot set it.
    private val _state = MutableStateFlow<UiState<List<Pokemon>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Pokemon>>> = _state.asStateFlow()

    init {
        load()
    }

    /** Also the retry entry point — retrying is reloading. */
    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = repository.getPokemonPage()
                .fold(
                    onSuccess = { UiState.Success(it) },
                    onFailure = { UiState.Error(it.asDataError()) },
                )
        }
    }
}

/** The same, for one Pokémon. The detail screen resolves an id — see AppNavigation. */
class PokemonDetailViewModel(
    private val pokemonId: Int,
    private val repository: PokemonRepository = PokemonRepository(),
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<Pokemon>>(UiState.Loading)
    val state: StateFlow<UiState<Pokemon>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = repository.getPokemon(pokemonId)
                .fold(
                    onSuccess = { UiState.Success(it) },
                    onFailure = { UiState.Error(it.asDataError()) },
                )
        }
    }
}
